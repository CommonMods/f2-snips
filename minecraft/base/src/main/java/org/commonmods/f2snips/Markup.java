package org.commonmods.f2snips;

import org.commonmods.f2snips.Edits.Mark;
import org.commonmods.f2snips.Edits.Tool;

import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.List;

final class Markup {
    private Markup() {}

    static void draw(Canvas canvas, Rectangle area, List<Mark> marks, Mark drag) {
        Mark crop = null;
        for (Mark mark : marks) {
            if (mark.tool() == Tool.CROP) crop = mark;
            if (mark.tool() == Tool.ARROW) arrow(canvas, area, mark);
        }
        if (drag != null && drag.hasSize()) {
            if (drag.tool() == Tool.CROP) crop = drag;
            if (drag.tool() == Tool.ARROW) arrow(canvas, area, drag);
        }
        for (Mark mark : marks) if (mark.tool() == Tool.COVER) cover(canvas, area, mark);
        if (drag != null && drag.tool() == Tool.COVER) cover(canvas, area, drag);
        if (crop != null) {
            Rectangle box = crop.bounds(area.width, area.height);
            int x = area.x + box.x, y = area.y + box.y;
            int right = x + box.width, bottom = y + box.height;
            int shade = 0xb0000000;
            canvas.fill(area.x, area.y, area.x + area.width, y, shade);
            canvas.fill(area.x, bottom, area.x + area.width, area.y + area.height, shade);
            canvas.fill(area.x, y, x, bottom, shade);
            canvas.fill(right, y, area.x + area.width, bottom, shade);
            canvas.fill(x, y, right, y + 1, 0xffffffff);
            canvas.fill(x, bottom - 1, right, bottom, 0xffffffff);
            canvas.fill(x, y, x + 1, bottom, 0xffffffff);
            canvas.fill(right - 1, y, right, bottom, 0xffffffff);
        }
    }

    private static void cover(Canvas canvas, Rectangle area, Mark mark) {
        Rectangle box = mark.bounds(area.width, area.height);
        int x = area.x + box.x, y = area.y + box.y;
        canvas.fill(x, y, x + box.width, y + box.height, 0xff000000);
    }

    private static void arrow(Canvas canvas, Rectangle area, Mark mark) {
        Polygon p = mark.arrow(area.width, area.height);
        for (int i = 1; i < p.npoints; i++) {
            int dx = p.xpoints[i] - p.xpoints[i - 1], dy = p.ypoints[i] - p.ypoints[i - 1];
            int steps = Math.max(Math.abs(dx), Math.abs(dy));
            for (int s = 0; s < steps; s++) {
                int x = area.x + p.xpoints[i - 1] + dx * s / steps;
                int y = area.y + p.ypoints[i - 1] + dy * s / steps;
                canvas.fill(x - 1, y - 1, x + 1, y + 1, 0xffff5048);
            }
        }
    }
}
