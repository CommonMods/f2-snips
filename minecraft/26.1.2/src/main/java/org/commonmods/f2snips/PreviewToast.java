package org.commonmods.f2snips;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;

import java.awt.image.BufferedImage;

final class PreviewToast extends Notice {
    private Visibility visibility = Visibility.SHOW;

    PreviewToast(Component status, BufferedImage image) {
        super(status, image);
    }

    @Override public Visibility getWantedVisibility() {
        return visibility;
    }

    @Override public void update(ToastManager manager, long time) {
        visibility = visible(time);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long time) {
        draw(new Canvas(graphics, font));
    }
}
