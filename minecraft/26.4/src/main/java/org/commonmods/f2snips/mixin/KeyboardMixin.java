package org.commonmods.f2snips.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.commonmods.f2snips.Snips;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void f2snips$open(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (!event.repeat() && Snips.shortcut(event.key(), action, event.modifiers())) ci.cancel();
    }
}
