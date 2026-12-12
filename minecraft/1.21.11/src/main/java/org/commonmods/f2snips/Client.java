package org.commonmods.f2snips;

import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;

final class Client {
    private Client() {}

    static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    static void open(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    static void openFolder(Path folder) {
        Util.getPlatform().openFile(folder.toFile());
    }

    static void notify(PreviewToast toast) {
        Minecraft.getInstance().getToastManager().addToast(toast);
    }
}
