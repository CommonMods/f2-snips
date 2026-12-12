package org.commonmods.f2snips;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class InputAdapter extends Screen {
    InputAdapter() {
        super(Component.literal("F2 Snips"));
    }

    abstract boolean start(double x, double y);
    abstract boolean move(double x, double y, boolean finish);

    @Override public boolean mouseClicked(double x, double y, int button) {
        return (button == 0 && start(x, y)) || super.mouseClicked(x, y, button);
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return (button == 0 && move(x, y, false)) || super.mouseDragged(x, y, button, dx, dy);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        return (button == 0 && move(x, y, true)) || super.mouseReleased(x, y, button);
    }
}
