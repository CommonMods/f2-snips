package org.commonmods.f2snips;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

public final class Edits {
    public enum Tool { CROP, COVER, ARROW }

    // Fractions of the original image keep selections stable across GUI scale changes.
    public record Mark(Tool tool, double x1, double y1, double x2, double y2) {
        public Mark {
            if (tool == null || !unit(x1) || !unit(y1) || !unit(x2) || !unit(y2)) {
                throw new IllegalArgumentException("Invalid selection");
            }
        }

        private static boolean unit(double value) {
            return value >= 0 && value <= 1;
        }

        public boolean hasSize() {
            return tool == Tool.ARROW ? x1 != x2 || y1 != y2 : x1 != x2 && y1 != y2;
        }

        public Rectangle bounds(int width, int height) {
            int x = (int) Math.floor(Math.min(x1, x2) * width);
            int y = (int) Math.floor(Math.min(y1, y2) * height);
            int right = (int) Math.ceil(Math.max(x1, x2) * width);
            int bottom = (int) Math.ceil(Math.max(y1, y2) * height);
            return new Rectangle(x, y, right - x, bottom - y);
        }

        public Polygon arrow(int width, int height) {
            int x = (int) Math.round(x1 * width);
            int y = (int) Math.round(y1 * height);
            int tx = (int) Math.round(x2 * width);
            int ty = (int) Math.round(y2 * height);
            double angle = Math.atan2(ty - y, tx - x);
            double head = Math.min(Math.hypot(tx - x, ty - y) * 0.45, Math.max(6, height / 28));
            Polygon line = new Polygon();
            line.addPoint(x, y);
            for (double turn : new double[]{-0.55, 0.55}) {
                line.addPoint(tx, ty);
                line.addPoint(tx - (int) Math.round(head * Math.cos(angle + turn)),
                        ty - (int) Math.round(head * Math.sin(angle + turn)));
            }
            return line;
        }
    }

    private Edits() {}

    public static boolean hasCover(List<Mark> marks) {
        return marks.stream().anyMatch(mark -> mark.tool == Tool.COVER && mark.hasSize());
    }

    public static BufferedImage export(BufferedImage source, List<Mark> marks, boolean requireCover) {
        int width = source.getWidth();
        int height = source.getHeight();
        Rectangle crop = new Rectangle(width, height);
        for (Mark mark : marks) {
            if (mark.tool == Tool.CROP && mark.hasSize()) crop = mark.bounds(width, height);
        }
        if (requireCover && !hasCover(marks)) throw new IllegalStateException("Cover an area first");

        BufferedImage result = new BufferedImage(crop.width, crop.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        try {
            g.translate(-crop.x, -crop.y);
            g.drawImage(source, 0, 0, null);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xff5048));
            g.setStroke(new BasicStroke(Math.max(2, height / 225f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (Mark mark : marks) {
                if (mark.tool == Tool.ARROW && mark.hasSize()) {
                    Polygon p = mark.arrow(width, height);
                    g.drawPolyline(p.xpoints, p.ypoints, p.npoints);
                }
            }
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g.setColor(Color.BLACK);
            for (Mark mark : marks) {
                if (mark.tool == Tool.COVER && mark.hasSize()) g.fill(mark.bounds(width, height));
            }
        } finally {
            g.dispose();
        }
        return result;
    }

    public static BufferedImage fit(BufferedImage image, int width, int height) {
        double scale = Math.min(Math.min((double) width / image.getWidth(), (double) height / image.getHeight()), 1);
        int w = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(image.getHeight() * scale));
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image, 0, 0, w, h, null);
        } finally {
            g.dispose();
        }
        return result;
    }
}
