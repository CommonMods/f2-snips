package org.commonmods.f2snips;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;

import java.awt.image.BufferedImage;

final class PreviewToast extends Notice {
    PreviewToast(Component status, BufferedImage image) {
        super(status, image);
    }

    @Override public Visibility render(GuiGraphics graphics, ToastComponent toasts, long time) {
        draw(new Canvas(graphics, Minecraft.getInstance().font));
        return visible(time);
    }
}
