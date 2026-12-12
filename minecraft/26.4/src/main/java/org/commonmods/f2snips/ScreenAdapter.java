package org.commonmods.f2snips;

import net.minecraft.client.gui.GuiGraphicsExtractor;

abstract class ScreenAdapter extends InputAdapter {
    abstract void paint(Canvas canvas);

    @Override public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        paint(new Canvas(graphics, font));
    }
}
