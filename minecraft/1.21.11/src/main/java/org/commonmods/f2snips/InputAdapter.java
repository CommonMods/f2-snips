package org.commonmods.f2snips;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class InputAdapter extends Screen {
    InputAdapter() {
        super(Component.literal("F2 Snips"));
    }

    abstract boolean start(double x, double y);
    abstract boolean move(double x, double y, boolean finish);

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return (event.button() == 0 && start(event.x(), event.y())) || super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return (event.button() == 0 && move(event.x(), event.y(), false)) || super.mouseDragged(event, dx, dy);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        return (event.button() == 0 && move(event.x(), event.y(), true)) || super.mouseReleased(event);
    }
}
