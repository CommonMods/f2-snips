package org.commonmods.f2snips;

import net.minecraft.client.gui.GuiGraphicsExtractor;

abstract class ScreenAdapter extends InputAdapter {
    abstract void paint(Canvas canvas);

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        paint(new Canvas(graphics, font));
    }
}
