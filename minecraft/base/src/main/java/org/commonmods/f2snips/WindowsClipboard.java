package org.commonmods.f2snips;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

import java.awt.image.BufferedImage;
import java.io.IOException;

final class WindowsClipboard {
    private static final int CF_DIB = 8;
    private static final int GMEM_MOVEABLE = 2;
    private static final int HEADER_BYTES = 40;
    private static final Kernel KERNEL = Native.load("kernel32", Kernel.class);
    private static final User USER = Native.load("user32", User.class);

    interface Kernel extends StdCallLibrary {
        Pointer GlobalAlloc(int flags, long bytes);
        Pointer GlobalLock(Pointer handle);
        boolean GlobalUnlock(Pointer handle);
        Pointer GlobalFree(Pointer handle);
    }

    interface User extends StdCallLibrary {
        Pointer GetForegroundWindow();
        int GetWindowThreadProcessId(Pointer window, IntByReference process);
        boolean OpenClipboard(Pointer owner);
        boolean EmptyClipboard();
        Pointer SetClipboardData(int format, Pointer memory);
        boolean CloseClipboard();
    }

    private WindowsClipboard() {}

    // The game starts with headless AWT. CF_DIB works in that case, without changing JVM properties.
    static void put(BufferedImage image) throws IOException {
        int width = image.getWidth(), height = image.getHeight();
        long bytes = 4L * width * height;
        Pointer handle = KERNEL.GlobalAlloc(GMEM_MOVEABLE, HEADER_BYTES + bytes);
        if (handle == null) throw new IOException("Clipboard allocation failed");
        try {
            Pointer memory = KERNEL.GlobalLock(handle);
            if (memory == null) throw new IOException("Cannot lock clipboard image");
            try {
                memory.clear(HEADER_BYTES);
                memory.setInt(0, HEADER_BYTES);
                memory.setInt(4, width);
                memory.setInt(8, height);
                memory.setShort(12, (short) 1);
                memory.setShort(14, (short) 32);
                memory.setInt(20, (int) bytes);
                int[] row = new int[width];
                for (int y = 0; y < height; y++) {
                    image.getRGB(0, height - y - 1, width, 1, row, 0, width);
                    memory.write(HEADER_BYTES + 4L * width * y, row, 0, width);
                }
            } finally {
                KERNEL.GlobalUnlock(handle);
            }

            Pointer owner = USER.GetForegroundWindow();
            IntByReference pid = new IntByReference();
            if (owner == null || USER.GetWindowThreadProcessId(owner, pid) == 0
                    || pid.getValue() != ProcessHandle.current().pid() || !USER.OpenClipboard(owner)) {
                throw new IOException("Clipboard is busy or the game lost focus");
            }
            try {
                if (!USER.EmptyClipboard() || USER.SetClipboardData(CF_DIB, handle) == null) {
                    throw new IOException("Cannot copy image");
                }
                handle = null; // Windows now owns the allocation.
            } finally {
                USER.CloseClipboard();
            }
        } finally {
            if (handle != null) KERNEL.GlobalFree(handle);
        }
    }
}
