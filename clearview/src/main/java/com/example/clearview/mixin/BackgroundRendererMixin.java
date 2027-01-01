package com.example.clearview.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Убирает туман: вода, лава, незер, рыхлый снег, дальность прорисовки. */
@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void clearview$noFog(Camera camera, BackgroundRenderer.FogType type, float viewDistance,
                                       boolean thickFog, float tickDelta, CallbackInfo ci) {
        // слепоту и тьму не трогаем: это эффекты, а не туман
        if (camera.getFocusedEntity() instanceof LivingEntity living
                && (living.hasStatusEffect(StatusEffects.BLINDNESS) || living.hasStatusEffect(StatusEffects.DARKNESS))) {
            return;
        }
        // обычное небо оставляем как есть, чтобы горизонт выглядел нормально
        if (type == BackgroundRenderer.FogType.FOG_SKY && !thickFog
                && camera.getSubmersionType() == CameraSubmersionType.NONE) {
            return;
        }
        RenderSystem.setShaderFogStart(1.0E7F);
        RenderSystem.setShaderFogEnd(2.0E7F);
    }
}
