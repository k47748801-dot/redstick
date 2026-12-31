package com.example.redstick.mixin;

import com.example.redstick.RedStickMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class SpinMixin {
    @Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"))
    private void redstick$spinStart(LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean left,
                                    MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        if (!stack.isOf(RedStickMod.BOOMERANG)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        boolean mining = entity.handSwinging || (entity == client.player
                && client.interactionManager != null && client.interactionManager.isBreakingBlock());
        if (mining) {
            float angle = (System.currentTimeMillis() % 400L) * 0.9F;
            matrices.multiply((mode.isFirstPerson() ? RotationAxis.POSITIVE_Z : RotationAxis.POSITIVE_X)
                    .rotationDegrees(angle));
        }
    }

    @Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("RETURN"))
    private void redstick$spinEnd(LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean left,
                                  MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
