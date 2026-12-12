package org.commonmods.f2snips;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

record Canvas(GuiGraphicsExtractor graphics, Font font) {
    void fill(int x, int y, int right, int bottom, int color) {
        if (x < right && y < bottom) graphics.fill(x, y, right, bottom, color);
    }

    void center(Component text, int x, int y, int color) {
        graphics.centeredText(font, text, x, y, color);
    }

    void image(Texture texture, int x, int y, int width, int height) {
        graphics.blit(texture.location, x, y, x + width, y + height, 0f, 1f, 0f, 1f);
    }
}
