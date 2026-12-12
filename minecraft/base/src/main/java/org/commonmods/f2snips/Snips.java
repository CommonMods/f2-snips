package org.commonmods.f2snips;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.commonmods.f2snips.Preferences.Mode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class Snips {
    private static final Logger LOG = LoggerFactory.getLogger("F2 Snips");
    private static final Path GAME = Minecraft.getInstance().gameDirectory.toPath();
    private static final Path SETTINGS = GAME.resolve("config/f2_snips.properties");
    static final Screenshots FILES = new Screenshots(GAME);
    private static volatile Preferences preferences = Preferences.read(SETTINGS);
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(0, 1, 15, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(6), task -> {
                Thread thread = new Thread(task, "F2 Snips");
                thread.setDaemon(true);
                return thread;
            });

    private Snips() {}

    public static boolean shortcut(int key, int action, int modifiers) {
        if (!GalleryShortcut.matches(preferences.galleryKey(), key, action, modifiers)) return false;
        if (Client.screen() != null) return false;
        Client.open(new Gallery());
        return true;
    }

    static Component shortcutLabel() {
        int key = preferences.galleryKey();
        if (key >= 'A' && key <= 'Z') return Component.literal("Ctrl + Shift + " + (char) key);
        return Component.literal("F2 Snips");
    }

    static Component label(String id) {
        return Component.translatable("f2_snips." + id);
    }

    static Preferences preferences() {
        return preferences;
    }

    static boolean configure(Preferences next) {
        try {
            next.write(SETTINGS);
            preferences = next;
            return true;
        } catch (IOException | SecurityException e) {
            LOG.warn("Could not save F2 Snips settings", e);
            return false;
        }
    }

    public static Consumer<Component> afterSave(Consumer<Component> callback) {
        Preferences atCapture = preferences;
        return message -> {
            callback.accept(message);
            if (message.getContents() instanceof TranslatableContents text
                    && "screenshot.success".equals(text.getKey()) && text.getArgs().length > 0
                    && text.getArgs()[0] instanceof Component filename) {
                run(() -> {
                    String name = filename.getString();
                    BufferedImage image = FILES.read(FILES.resolve(name));
                    Mode mode = atCapture.mode();
                    if (mode == Mode.AUTO && preferences.mode() == Mode.AUTO) {
                        try {
                            ClipboardImage.copy(image);
                            notify("copied", Edits.fit(image, 44, 26));
                        } catch (IOException | RuntimeException | LinkageError e) {
                            LOG.warn("Screenshot saved but clipboard is unavailable", e);
                            notify("copy_failed", null);
                        }
                    } else if (mode == Mode.MASK || preferences.mode() == Mode.MASK) {
                        // Even the thumbnail must not show the unmasked screenshot.
                        notify("review", null);
                    } else {
                        notify("review", Edits.fit(image, 44, 26));
                    }
                }, () -> notify("load_failed", null));
            }
        };
    }

    static void notify(String message, BufferedImage preview) {
        Minecraft.getInstance().execute(() -> Client.notify(new PreviewToast(label(message), preview)));
    }

    @FunctionalInterface
    interface Job {
        void execute() throws IOException;
    }

    static void run(Job task, Runnable failed) {
        try {
            WORKER.execute(() -> {
                try {
                    task.execute();
                } catch (IOException | RuntimeException | LinkageError e) {
                    LOG.warn("Screenshot operation failed", e);
                    Minecraft.getInstance().execute(failed);
                }
            });
        } catch (RejectedExecutionException e) {
            Minecraft.getInstance().execute(failed);
        }
    }

    static void openFolder() {
        run(() -> {
            Files.createDirectories(FILES.folder());
            Client.openFolder(FILES.folder());
        }, () -> notify("open_failed", null));
    }
}
