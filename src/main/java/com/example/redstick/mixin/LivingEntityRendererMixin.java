package com.example.redstick.mixin;

import com.example.redstick.Ragdoll;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Unique
    private boolean redstick$sooty;
    @Unique
    private boolean redstick$distorted;

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"))
    private void redstick$remember(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                   VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        redstick$sooty = entity instanceof Ragdoll r && r.redstick$isSooty();

        // monoxide.exe: модель растягивается и сплющивается
        var scale = entity.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_SCALE);
        redstick$distorted = scale != null && scale.getModifier(com.example.redstick.MonoxideItem.DISTORT) != null;
        matrices.push();
        if (redstick$distorted) {
            var random = entity.getRandom();
            matrices.translate((random.nextFloat() - 0.5F) * 0.3F, 0, (random.nextFloat() - 0.5F) * 0.3F);
            matrices.scale(0.3F + random.nextFloat() * 1.8F, 0.3F + random.nextFloat() * 1.8F,
                    0.3F + random.nextFloat() * 1.8F);
        }
    }

    // Красим персонажа в чёрный
    @ModifyArg(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"),
            index = 4)
    private int redstick$tint(int color) {
        if (redstick$distorted) {
            return 0xFF000000 | (int) (System.nanoTime() / 1000 % 0xFFFFFF);
        }
        return redstick$sooty ? 0xFF262220 : color;
    }

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("RETURN"))
    private void redstick$restore(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                  VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
