package org.commonmods.f2snips;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.awt.image.BufferedImage;

final class Texture implements AutoCloseable {
    final ResourceLocation location;
    final int width;
    final int height;

    Texture(BufferedImage image) {
        width = image.getWidth();
        height = image.getHeight();
        NativeImage pixels = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                pixels.setPixelRGBA(x, y, (rgb & 0xff00ff00) | ((rgb & 255) << 16) | ((rgb >> 16) & 255));
            }
        }
        location = Minecraft.getInstance().getTextureManager().register("f2_snips", new DynamicTexture(pixels));
    }

    @Override public void close() {
        Minecraft.getInstance().getTextureManager().release(location);
    }
}
