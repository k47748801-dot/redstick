package com.example.eternalrgb.mixin;

import com.example.eternalrgb.EternalRgbMod;
import com.example.eternalrgb.WavyConsumer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Unique
    private float eternalrgb$power = -1;
    @Unique
    private float eternalrgb$time;

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"))
    private void eternalrgb$remember(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                     VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        eternalrgb$power = -1;
        var scale = entity.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
        if (scale != null) {
            var mark = scale.getModifier(EternalRgbMod.MARK);
            if (mark != null) {
                eternalrgb$power = (float) Math.max(0, (mark.value() - 0.001) / 0.05);
                eternalrgb$time = entity.age + tickDelta;
            }
        }
    }

    @ModifyArg(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"),
            index = 1)
    private VertexConsumer eternalrgb$wavy(VertexConsumer consumer) {
        return eternalrgb$power < 0 ? consumer : new WavyConsumer(consumer, eternalrgb$time, eternalrgb$power);
    }
}
