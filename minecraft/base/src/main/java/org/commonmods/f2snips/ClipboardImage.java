package org.commonmods.f2snips;

import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;

final class ClipboardImage {
    private ClipboardImage() {}

    static void copy(BufferedImage image) throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.startsWith("windows")) {
            WindowsClipboard.put(image);
        } else if (os.startsWith("mac")) {
            macCopy(image);
        } else if (System.getenv("WAYLAND_DISPLAY") != null && Files.isExecutable(Path.of("/usr/bin/wl-copy"))) {
            pipe(image, "/usr/bin/wl-copy", "--type", "image/png");
        } else if (Files.isExecutable(Path.of("/usr/bin/xclip"))) {
            pipe(image, "/usr/bin/xclip", "-selection", "clipboard", "-t", "image/png", "-i");
        } else if (!GraphicsEnvironment.isHeadless()) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageTransfer(image), null);
        } else {
            throw new IOException("Install wl-clipboard or xclip to copy images");
        }
    }

    private static void macCopy(BufferedImage image) throws IOException {
        Path file = Files.createTempFile("f2-snips-", ".png");
        try {
            if (!ImageIO.write(image, "png", file.toFile())) throw new IOException("PNG writer unavailable");
            Process process = new ProcessBuilder("/usr/bin/osascript", "-e", "on run argv",
                    "-e", "set the clipboard to (read (POSIX file (item 1 of argv)) as «class PNGf»)",
                    "-e", "end run", file.toString()).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
            await(process);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void pipe(BufferedImage image, String... command) throws IOException {
        Process process = new ProcessBuilder(command).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        try (var output = process.getOutputStream()) {
            if (!ImageIO.write(image, "png", output)) throw new IOException("PNG writer unavailable");
        } catch (IOException e) {
            process.destroyForcibly();
            throw e;
        }
        await(process);
    }

    private static void await(Process process) throws IOException {
        try {
            if (!process.waitFor(5, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new IOException("Clipboard unavailable");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Copy interrupted", e);
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    private record ImageTransfer(BufferedImage image) implements Transferable {
        @Override public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) throw new UnsupportedFlavorException(flavor);
            return image;
        }
    }
}
