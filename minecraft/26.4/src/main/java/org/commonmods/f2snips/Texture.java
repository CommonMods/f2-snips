package org.commonmods.f2snips;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.awt.image.BufferedImage;

final class Texture implements AutoCloseable {
    final Identifier location;
    final int width;
    final int height;

    Texture(BufferedImage image) {
        width = image.getWidth();
        height = image.getHeight();
        location = Identifier.fromNamespaceAndPath("f2_snips", "preview/" + java.util.UUID.randomUUID());
        Minecraft.getInstance().getTextureManager().registerProvider(location, new TextureProvider2d() {
            @Override public TextureContents prepareState(ResourceManager manager, Identifier id) {
                NativeImage pixels = new NativeImage(width, height, false);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) pixels.setPixel(x, y, image.getRGB(x, y));
                }
                return new TextureContents(pixels, null);
            }
        });
    }

    @Override public void close() {
        Minecraft.getInstance().getTextureManager().release(location);
    }
}
