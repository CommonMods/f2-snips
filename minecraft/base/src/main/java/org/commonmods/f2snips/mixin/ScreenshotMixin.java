package org.commonmods.f2snips.mixin;

import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.commonmods.f2snips.Snips;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

@Mixin(Screenshot.class)
abstract class ScreenshotMixin {
    // Observe only the ordinary screenshot callback. Vanilla still owns capture, naming, saving and chat.
    @ModifyVariable(method = "grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static Consumer<Component> f2snips$observeSave(Consumer<Component> callback) {
        return Snips.afterSave(callback);
    }
}
