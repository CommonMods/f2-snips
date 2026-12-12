package org.commonmods.f2snips;

import org.commonmods.f2snips.Edits.Mark;
import org.commonmods.f2snips.Edits.Tool;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EditsTest {
    @Test
    void marksInEitherDirectionCoverEveryPartiallySelectedPixel() {
        Mark mark = new Mark(Tool.COVER, 0.81, 0.46, 0.12, 0.17);
        assertEquals(new Rectangle(1, 1, 8, 4), mark.bounds(10, 10));
        assertEquals(new Rectangle(12, 17, 69, 29), mark.bounds(100, 100));
    }

    @Test
    void exportCropsAfterDrawingAndDoesNotChangeTheOriginal() {
        BufferedImage source = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        source.setRGB(50, 50, Color.WHITE.getRGB());
        source.setRGB(25, 25, Color.GREEN.getRGB());
        BufferedImage copy = Edits.export(source, List.of(
                new Mark(Tool.CROP, 0.25, 0.25, 0.75, 0.75),
                new Mark(Tool.COVER, 0.45, 0.45, 0.55, 0.55),
                new Mark(Tool.ARROW, 0.25, 0.5, 0.75, 0.5)), true);
        assertEquals(50, copy.getWidth());
        assertEquals(Color.GREEN.getRGB(), copy.getRGB(0, 0));
        assertEquals(Color.BLACK.getRGB(), copy.getRGB(25, 25));
        assertNotEquals(Color.BLACK.getRGB(), copy.getRGB(10, 25));
        assertEquals(Color.WHITE.getRGB(), source.getRGB(50, 50));
    }

    @Test
    void privacyModeRejectsUnmarkedOrEmptySelections() {
        var source = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        assertThrows(IllegalStateException.class, () -> Edits.export(source, List.of(), true));
        assertThrows(IllegalStateException.class, () -> Edits.export(source,
                List.of(new Mark(Tool.COVER, 0, 0, 0, 1)), true));
        assertThrows(IllegalArgumentException.class, () -> new Mark(Tool.COVER, Double.NaN, 0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Mark(Tool.COVER, -0.1, 0, 1, 1));
    }

    @Test
    void previewPreservesAspectAndNeverEnlarges() {
        var source = new BufferedImage(80, 40, BufferedImage.TYPE_INT_RGB);
        var preview = Edits.fit(source, 48, 20);
        assertEquals(40, preview.getWidth());
        assertEquals(20, preview.getHeight());
        assertEquals(80, Edits.fit(source, 100, 100).getWidth());
    }
}
