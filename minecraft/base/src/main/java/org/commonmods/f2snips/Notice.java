package org.commonmods.f2snips;

import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.network.chat.Component;

import java.awt.image.BufferedImage;

abstract class Notice implements Toast {
    private final Component status;
    private BufferedImage image;
    private Texture texture;
    private boolean expired;

    Notice(Component status, BufferedImage image) {
        this.status = status;
        this.image = image;
    }

    final Visibility visible(long time) {
        if (time >= 3500 && !expired) {
            if (texture != null) texture.close();
            texture = null;
            expired = true;
        }
        return expired ? Visibility.HIDE : Visibility.SHOW;
    }

    final void draw(Canvas canvas) {
        if (expired) return;
        // A player can enable masking while a previous notification is still visible.
        boolean showImage = Snips.preferences().mode() != Preferences.Mode.MASK;
        if (showImage && image != null) {
            texture = new Texture(image);
            image = null;
        }
        canvas.fill(0, 0, 160, 32, 0xf5222222);
        int center = 80;
        if (showImage && texture != null) {
            center = 104;
            canvas.image(texture, 25 - texture.width / 2, 16 - texture.height / 2, texture.width, texture.height);
        }
        canvas.center(status, center, 6, 0xffffffff);
        canvas.center(Snips.shortcutLabel(), center, 18, 0xffc0c0c0);
    }
}
