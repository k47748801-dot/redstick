package com.example.eraser.mixin;

import com.example.eraser.Erasable;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.SheepWoolFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.SheepEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Полностью стёртая овца остаётся без шерсти, иначе она прячет пустую текстуру. */
@Mixin(SheepWoolFeatureRenderer.class)
public abstract class SheepWoolMixin {
    @Inject(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/passive/SheepEntity;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void eraser$noWool(MatrixStack matrices, VertexConsumerProvider vertices, int light, SheepEntity sheep,
                               float limbAngle, float limbDistance, float tickDelta, float age, float headYaw,
                               float headPitch, CallbackInfo ci) {
        if (((Erasable) sheep).eraser$getStage() >= 16) {
            ci.cancel();
        }
    }
}
