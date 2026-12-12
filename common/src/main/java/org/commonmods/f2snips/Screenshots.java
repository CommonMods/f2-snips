package org.commonmods.f2snips;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;

public final class Screenshots {
    private static final long MAX_PIXELS = 36_000_000L;
    private final Path folder;

    public Screenshots(Path gameDirectory) {
        folder = gameDirectory.resolve("screenshots").toAbsolutePath().normalize();
    }

    public Path folder() {
        return folder;
    }

    public Path resolve(String filename) throws IOException {
        Path file = folder.resolve(filename).normalize();
        if (!folder.equals(file.getParent()) || !file.getFileName().toString().equals(filename)
                || !isScreenshot(file)) throw new IOException("Invalid screenshot path");
        return file;
    }

    private boolean isScreenshot(Path path) {
        return path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")
                && Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS);
    }

    public List<Path> recent() throws IOException {
        Files.createDirectories(folder);
        try (var files = Files.list(folder)) {
            record Entry(Path file, long modified) {}
            return files.filter(this::isScreenshot)
                    .map(p -> new Entry(p, p.toFile().lastModified()))
                    .sorted(Comparator.comparingLong(Entry::modified).reversed().thenComparing(Entry::file))
                    .limit(500).map(Entry::file).toList();
        }
    }

    public BufferedImage read(Path file) throws IOException {
        Path path = resolve(file.getFileName().toString());
        ImageReader reader = ImageIO.getImageReadersByFormatName("png").next();
        try (FileImageInputStream stream = new FileImageInputStream(path.toFile())) {
            reader.setInput(stream, true, true);
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            if (width <= 0 || height <= 0 || width > 16384 || height > 16384 || (long) width * height > MAX_PIXELS) {
                throw new IOException("Image exceeds the preview limit");
            }
            return reader.read(0);
        } finally {
            reader.dispose();
        }
    }

    public Path saveCopy(BufferedImage image) throws IOException {
        Path temp = Files.createTempFile(folder, ".snip-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                if (!ImageIO.write(image, "png", out)) throw new IOException("PNG writer unavailable");
            }
            Path target = folder.resolve("snip-" + java.util.UUID.randomUUID() + ".png");
            return Files.move(temp, target);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
