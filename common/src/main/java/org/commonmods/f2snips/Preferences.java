package org.commonmods.f2snips;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.commonmods.f2snips.Edits.Mark;
import org.commonmods.f2snips.Edits.Tool;

public record Preferences(Mode mode, List<Mark> covers, int galleryKey) {
    public enum Mode { AUTO, REVIEW, MASK }

    public Preferences {
        covers = covers.stream().filter(m -> m.tool() == Tool.COVER && m.hasSize()).limit(32).toList();
    }

    public static Preferences read(Path file) {
        if (Files.notExists(file)) return new Preferences(Mode.AUTO, List.of(), 71);
        try (InputStream in = Files.newInputStream(file)) {
            Properties values = new Properties();
            values.load(in);
            Mode mode = Mode.valueOf(values.getProperty("mode", "REVIEW"));
            int key = Integer.parseInt(values.getProperty("galleryKey", "71"));
            List<Mark> covers = new ArrayList<>();
            for (int i = 0; i < 32; i++) {
                String value = values.getProperty("cover." + i);
                if (value == null) break;
                String[] bounds = value.split(",");
                if (bounds.length != 4) throw new IllegalArgumentException("Invalid cover");
                covers.add(new Mark(Tool.COVER, Double.parseDouble(bounds[0]), Double.parseDouble(bounds[1]),
                        Double.parseDouble(bounds[2]), Double.parseDouble(bounds[3])));
            }
            return new Preferences(mode, covers, key);
        } catch (IOException | IllegalArgumentException e) {
            // An unreadable privacy preference must never enable automatic copying.
            return new Preferences(Mode.REVIEW, List.of(), 71);
        }
    }

    public void write(Path file) throws IOException {
        Properties values = new Properties();
        values.setProperty("mode", mode.name());
        values.setProperty("galleryKey", Integer.toString(galleryKey));
        for (int i = 0; i < covers.size(); i++) {
            Mark m = covers.get(i);
            values.setProperty("cover." + i, m.x1() + "," + m.y1() + "," + m.x2() + "," + m.y2());
        }
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "f2-snips-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                values.store(out, "F2 Snips – galleryKey is a GLFW key code. Set to 0 to disable the shortcut.");
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
