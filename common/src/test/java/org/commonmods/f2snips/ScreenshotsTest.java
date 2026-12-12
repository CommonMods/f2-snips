package org.commonmods.f2snips;

import org.commonmods.f2snips.Edits.Mark;
import org.commonmods.f2snips.Edits.Tool;
import org.commonmods.f2snips.Preferences.Mode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScreenshotsTest {
    @TempDir Path root;

    @Test
    void savingCopiesNeverReplacesPreviousFiles() throws Exception {
        var screenshots = new Screenshots(root);
        assertTrue(screenshots.recent().isEmpty());
        var source = new BufferedImage(40, 20, BufferedImage.TYPE_INT_RGB);
        var first = screenshots.saveCopy(source);
        var second = screenshots.saveCopy(source);
        assertNotEquals(first, second);
        Files.writeString(screenshots.folder().resolve("notes.txt"), "private");
        assertEquals(2, screenshots.recent().size());
        assertEquals(40, screenshots.read(second).getWidth());
        assertThrows(IOException.class, () -> screenshots.resolve("../" + first.getFileName()));
        assertThrows(IOException.class, () -> screenshots.resolve(first.toString()));
        assertThrows(IOException.class, () -> screenshots.resolve("notes.txt"));
    }

    @Test
    void malformedPngDoesNotReplaceSource() throws Exception {
        var screenshots = new Screenshots(root);
        Files.createDirectories(screenshots.folder());
        Path broken = Files.writeString(screenshots.folder().resolve("bad.png"), "broken");
        assertThrows(IOException.class, () -> screenshots.read(broken));
        assertEquals("broken", Files.readString(broken));
    }

    @Test
    void onlyCoversAreSavedAndInvalidConfigFallsBackToReview() throws Exception {
        Path file = root.resolve("config/f2_snips.properties");
        assertEquals(Mode.AUTO, Preferences.read(file).mode());
        Mark cover = new Mark(Tool.COVER, 0, 0.7, 0.35, 1);
        new Preferences(Mode.MASK, List.of(cover, new Mark(Tool.CROP, 0, 0, 1, 1)), 0).write(file);
        assertEquals(new Preferences(Mode.MASK, List.of(cover), 0), Preferences.read(file));
        Files.writeString(file, "mode=MASK\ncover.0=invalid");
        assertEquals(Mode.REVIEW, Preferences.read(file).mode());
    }
}
