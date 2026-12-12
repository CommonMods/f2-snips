package org.commonmods.f2snips;

import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;

final class Client {
    private Client() {}

    static Screen screen() {
        return Minecraft.getInstance().gui.screen();
    }

    static void open(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    static void openFolder(Path folder) {
        Blaze3D.openPath(folder);
    }

    static void notify(PreviewToast toast) {
        Minecraft.getInstance().gui.toastManager().addToast(toast);
    }
}
