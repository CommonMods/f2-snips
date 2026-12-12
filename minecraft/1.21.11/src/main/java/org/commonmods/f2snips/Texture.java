package org.commonmods.f2snips;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.awt.image.BufferedImage;

final class Texture implements AutoCloseable {
    final Identifier location;
    final int width;
    final int height;

    Texture(BufferedImage image) {
        width = image.getWidth();
        height = image.getHeight();
        NativeImage pixels = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                pixels.setPixel(x, y, image.getRGB(x, y));
            }
        }
        location = Identifier.fromNamespaceAndPath("f2_snips", "preview/" + java.util.UUID.randomUUID());
        Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(() -> "F2 Snips", pixels));
    }

    @Override public void close() {
        Minecraft.getInstance().getTextureManager().release(location);
    }
}
