package com.example.redstick.mixin;

import com.example.redstick.Ragdoll;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends Input {
    // Пока раггдол, ходить нельзя
    @Inject(method = "tick", at = @At("TAIL"))
    private void redstick$freeze(boolean slowDown, float factor, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player instanceof Ragdoll r && r.redstick$getRagdoll() > 0) {
            movementForward = 0;
            movementSideways = 0;
            jumping = false;
            sneaking = false;
        }
    }
}
