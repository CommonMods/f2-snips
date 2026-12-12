package org.commonmods.f2snips;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.commonmods.f2snips.Edits.Mark;
import org.commonmods.f2snips.Edits.Tool;
import org.commonmods.f2snips.Preferences.Mode;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.commonmods.f2snips.Snips.label;

final class Gallery extends ScreenAdapter {
    private final List<Mark> marks = new ArrayList<>();
    private final Rectangle area = new Rectangle();
    private List<Path> files = List.of();
    private int index;
    private int request;
    private boolean started;
    private boolean exporting;
    private Tool tool = Snips.preferences().mode() == Mode.MASK ? Tool.COVER : Tool.CROP;
    private Mark drag;
    private Texture texture;
    private BufferedImage original;
    private Component status;
    private Button newer, older, toolButton, undo, mode, copy, save;

    @Override protected void init() {
        int span = Math.min(width - 16, 480);
        int left = (width - span) / 2;
        int col = span / 4;
        int top = height - 49;
        newer = button(left, 6, 24, Component.literal("<"), () -> load(index - 1));
        older = button(left + span - 24, 6, 24, Component.literal(">"), () -> load(index + 1));
        toolButton = button(left, top, col - 2, toolLabel(), this::cycleTool);
        undo = button(left + col, top, col - 2, label("undo"), this::undo);
        mode = button(left + col * 2, top, span - col * 2, modeLabel(), this::cycleMode);
        button(left, top + 23, col - 2, label("folder"), Snips::openFolder);
        save = button(left + col, top + 23, col - 2, label("save"), () -> export(false));
        copy = button(left + col * 2, top + 23, col - 2, label("copy"), () -> export(true));
        button(left + col * 3, top + 23, span - col * 3, Component.translatable("gui.done"), this::onClose);
        updateButtons();
        if (!started) {
            started = true;
            status = label("loading");
            Snips.run(() -> {
                List<Path> recent = Snips.FILES.recent();
                Minecraft.getInstance().execute(() -> {
                    if (Client.screen() != this) return;
                    files = recent;
                    if (files.isEmpty()) status = label("empty");
                    else load(0);
                });
            }, () -> status = label("load_failed"));
        }
    }

    private Button button(int x, int y, int width, Component label, Runnable action) {
        return addRenderableWidget(Button.builder(label, button -> action.run()).bounds(x, y, width, 20).build());
    }

    private Component modeLabel() {
        return label("mode." + Snips.preferences().mode().name().toLowerCase(Locale.ROOT));
    }

    private Component toolLabel() {
        return label("tool." + tool.name().toLowerCase(Locale.ROOT));
    }

    private void updateButtons() {
        boolean ready = original != null && !exporting;
        newer.active = index > 0 && !exporting;
        older.active = index + 1 < files.size() && !exporting;
        toolButton.active = ready;
        toolButton.setMessage(toolLabel());
        undo.active = ready && !marks.isEmpty();
        mode.setMessage(modeLabel());
        mode.active = !exporting;
        boolean output = ready && (Snips.preferences().mode() != Mode.MASK || Edits.hasCover(marks));
        copy.active = output;
        save.active = output;
    }

    private void load(int next) {
        index = next;
        int ticket = ++request;
        release();
        marks.clear();
        if (Snips.preferences().mode() == Mode.MASK) marks.addAll(Snips.preferences().covers());
        status = label("loading");
        updateButtons();
        Path selected = files.get(index);
        Snips.run(() -> {
            BufferedImage full = Snips.FILES.read(selected);
            BufferedImage preview = Edits.fit(full, 1440, 900);
            Minecraft.getInstance().execute(() -> {
                if (request != ticket || Client.screen() != this) return;
                original = full;
                texture = new Texture(preview);
                status = null;
                updateButtons();
            });
        }, () -> {
            if (request == ticket) status = label("load_failed");
        });
    }

    private void cycleTool() {
        tool = Tool.values()[(tool.ordinal() + 1) % Tool.values().length];
        status = null;
        updateButtons();
    }

    private void cycleMode() {
        Preferences previous = Snips.preferences();
        Mode next = Mode.values()[(previous.mode().ordinal() + 1) % Mode.values().length];
        if (!Snips.configure(new Preferences(next, previous.covers(), previous.galleryKey()))) {
            status = label("settings_failed");
            return;
        }
        if (next == Mode.MASK) {
            tool = Tool.COVER;
            if (!Edits.hasCover(marks)) marks.addAll(previous.covers());
        }
        status = null;
        updateButtons();
    }

    private void undo() {
        if (!marks.isEmpty()) marks.remove(marks.size() - 1);
        status = null;
        updateButtons();
    }

    private void export(boolean toClipboard) {
        Preferences settings = Snips.preferences();
        boolean mask = settings.mode() == Mode.MASK;
        if (mask && !Edits.hasCover(marks)) return;
        if (mask && !Snips.configure(new Preferences(Mode.MASK, marks, settings.galleryKey()))) {
            status = label("settings_failed");
            return;
        }
        exporting = true;
        updateButtons();
        status = label("working");
        List<Mark> snapshot = List.copyOf(marks);
        BufferedImage source = original;
        Snips.run(() -> {
            BufferedImage result = Edits.export(source, snapshot, mask);
            if (toClipboard) ClipboardImage.copy(result);
            else Snips.FILES.saveCopy(result);
            Minecraft.getInstance().execute(() -> finished(toClipboard ? "copied" : "saved"));
        }, () -> finished(toClipboard ? "copy_failed" : "save_failed"));
    }

    private void finished(String message) {
        if (Client.screen() != this) {
            Snips.notify(message, null);
            return;
        }
        status = label(message);
        exporting = false;
        updateButtons();
    }

    @Override boolean start(double x, double y) {
        if (texture == null || exporting || !area.contains(x, y)) return false;
        if (marks.size() >= 32) {
            status = label("limit");
            return true;
        }
        double u = (x - area.x) / area.width, v = (y - area.y) / area.height;
        drag = new Mark(tool, u, v, u, v);
        status = null;
        return true;
    }

    @Override boolean move(double x, double y, boolean finish) {
        if (drag == null) return false;
        double u = Math.max(0, Math.min(1, (x - area.x) / area.width));
        double v = Math.max(0, Math.min(1, (y - area.y) / area.height));
        drag = new Mark(drag.tool(), drag.x1(), drag.y1(), u, v);
        if (finish) {
            if (drag.hasSize()) marks.add(drag);
            drag = null;
            updateButtons();
        }
        return true;
    }

    @Override void paint(Canvas canvas) {
        Component title = files.isEmpty() ? getTitle() : Component.literal("F2 Snips   " + (index + 1) + " / " + files.size());
        canvas.center(title, width / 2, 12, 0xffffffff);
        if (texture == null) {
            if (status != null) canvas.center(status, width / 2, height / 2 - 8, 0xffffffff);
            return;
        }
        int availableHeight = Math.max(1, height - 98);
        double scale = Math.min((double) (width - 16) / texture.width, (double) availableHeight / texture.height);
        int w = Math.max(1, (int) Math.round(texture.width * scale));
        int h = Math.max(1, (int) Math.round(texture.height * scale));
        area.setBounds((width - w) / 2, 30 + (availableHeight - h) / 2, w, h);
        canvas.image(texture, area.x, area.y, w, h);
        Markup.draw(canvas, area, marks, drag);
        Component hint = status;
        if (hint == null) {
            hint = Snips.preferences().mode() == Mode.MASK && !Edits.hasCover(marks)
                    ? label("cover_first") : label("drag." + tool.name().toLowerCase(Locale.ROOT));
        }
        canvas.center(hint, width / 2, height - 63, 0xffeeeeee);
    }

    private void release() {
        if (texture != null) texture.close();
        texture = null;
        original = null;
        drag = null;
    }

    @Override public void removed() {
        request++;
        release();
        super.removed();
    }

    @Override public boolean isPauseScreen() {
        return false;
    }
}
