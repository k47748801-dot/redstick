package com.example.clearview.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {
    // Когда горишь, огонь маленький: опускаем его вниз экрана
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void clearview$lowFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.push();
        matrices.translate(0.0F, -0.32F, 0.0F);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void clearview$lowFireEnd(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.pop();
    }

    // Мутная пелена под водой
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void clearview$clearWater(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        ci.cancel();
    }
}
