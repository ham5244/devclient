package com.client.mixin;

import com.client.core.DevClient;
import com.client.event.KeyPressEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void devclient$onKey(long window, int action, KeyEvent event, CallbackInfo ci) {
        // action 1 is the initial press; ignore release, repeat and typing in screens
        if (action == 1 && Minecraft.getInstance().gui.screen() == null) {
            DevClient.EVENTS.post(new KeyPressEvent(InputConstants.getKey(event).getName()));
        }
    }
}
