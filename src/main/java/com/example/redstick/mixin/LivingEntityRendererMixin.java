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
    private int redstick$style;

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"))
    private void redstick$remember(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                   VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        redstick$sooty = entity instanceof Ragdoll r && r.redstick$isSooty();

        // monoxide.exe: модель растягивается и сплющивается
        var scale = entity.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_SCALE);
        // Лежащий в гамаке повёрнут вдоль него
        if (entity instanceof Ragdoll r && entity instanceof net.minecraft.entity.player.PlayerEntity
                && r.redstick$getLie() >= 0) {
            entity.bodyYaw = entity.prevBodyYaw = r.redstick$getLie();
            entity.headYaw = entity.prevHeadYaw = r.redstick$getLie();
        }
        redstick$style = 0;
        if (scale != null) {
            if (scale.getModifier(com.example.redstick.MonoxideItem.DISTORT) != null) redstick$style = 1;
            if (scale.getModifier(com.example.redstick.MonoxideItem.MEMO) != null) redstick$style = 2;
            if (scale.getModifier(com.example.redstick.MonoxideItem.BLADE) != null) redstick$style = 3;
            if (scale.getModifier(com.example.redstick.MonoxideItem.SULF) != null) redstick$style = 4;
        }
        matrices.push();
        var random = entity.getRandom();
        float time = entity.age + tickDelta;
        float middle = entity.getHeight() / 2;
        if (redstick$style == 1) {
            // monoxide.exe: растягивается и сплющивается
            matrices.translate((random.nextFloat() - 0.5F) * 0.3F, 0, (random.nextFloat() - 0.5F) * 0.3F);
            matrices.scale(0.3F + random.nextFloat() * 1.8F, 0.3F + random.nextFloat() * 1.8F,
                    0.3F + random.nextFloat() * 1.8F);
        } else if (redstick$style == 2) {
            // Memoxide: плоская картинка, которая кувыркается
            matrices.translate(0, middle, 0);
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(time * 35));
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(time * 22));
            matrices.scale(1.3F, 1.0F, 0.06F);
            matrices.translate(0, -middle, 0);
        } else if (redstick$style == 4) {
            // sulfoxide: перекашивается волнами, как желе, и переворачивается вверх ногами
            if ((int) (time / 12) % 2 == 1) {
                matrices.translate(0, middle, 0);
                matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(180));
                matrices.translate(0, -middle, 0);
            }
            float wave = net.minecraft.util.math.MathHelper.sin(time * 0.9F);
            matrices.multiplyPositionMatrix(new org.joml.Matrix4f()
                    .m10(wave * 0.9F)
                    .m12(net.minecraft.util.math.MathHelper.cos(time * 0.7F) * 0.5F));
            matrices.scale(1.0F + wave * 0.5F, 1.0F - wave * 0.4F, 1.0F + wave * 0.5F);
        } else if (redstick$style == 3) {
            // Клинок: рывки вбок и наклоны
            matrices.translate((random.nextInt(3) - 1) * 0.5F, 0, 0);
            matrices.translate(0, middle, 0);
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z
                    .rotationDegrees((random.nextInt(3) - 1) * 40));
            matrices.translate(0, -middle, 0);
        }
    }

    // Красим персонажа в чёрный
    @ModifyArg(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"),
            index = 4)
    private int redstick$tint(int color) {
        long step = System.currentTimeMillis() / 100;
        if (redstick$style == 1) {
            return 0xFF000000 | (int) (System.nanoTime() / 1000 % 0xFFFFFF);
        }
        if (redstick$style == 4) {
            return step % 4 < 2 ? 0xFFFF1830 : step % 4 == 2 ? 0xFFFFFFFF : 0xFF200004;
        }
        if (redstick$style == 2) {
            return step % 2 == 0 ? 0xFF30FF60 : 0xFF103018;
        }
        if (redstick$style == 3) {
            return new int[]{0xFFFFFFFF, 0xFFFF3030, 0xFF30E0FF}[(int) (step % 3)];
        }
        return redstick$sooty ? 0xFF262220 : color;
    }

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("RETURN"))
    private void redstick$restore(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                  VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
