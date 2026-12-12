package org.commonmods.f2snips;

import net.minecraft.client.gui.GuiGraphics;

abstract class ScreenAdapter extends InputAdapter {
    abstract void paint(Canvas canvas);

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        paint(new Canvas(graphics, font));
    }
}
