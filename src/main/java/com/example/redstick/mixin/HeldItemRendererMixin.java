package com.example.redstick.mixin;

import com.example.redstick.RedStickMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow
    public abstract void renderItem(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                                    boolean leftHanded, MatrixStack matrices, VertexConsumerProvider consumers, int light);

    // От первого лица пистолет держится двумя руками по центру
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void redstick$twoHands(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                   float swing, ItemStack stack, float equip, MatrixStack matrices,
                                   VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        if (!player.getMainHandStack().isOf(RedStickMod.PISTOL)) {
            return;
        }
        ci.cancel();
        if (hand != Hand.MAIN_HAND) {
            return;
        }
        float recoil = player.getItemCooldownManager().getCooldownProgress(RedStickMod.PISTOL, tickDelta);
        matrices.push();
        matrices.translate(0.0F, -0.46F - equip * 1.2F, -0.72F + recoil * 0.12F);

        if (!player.isInvisible()) {
            PlayerEntityRenderer renderer = (PlayerEntityRenderer) (Object) MinecraftClient.getInstance()
                    .getEntityRenderDispatcher().getRenderer(player);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-85.0F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            for (float side : new float[]{1.0F, -1.0F}) {
                matrices.push();
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(92.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -41.0F));
                matrices.translate(side * 0.3F, -1.1F, 0.45F);
                if (side > 0) {
                    renderer.renderRightArm(matrices, consumers, light, player);
                } else {
                    renderer.renderLeftArm(matrices, consumers, light, player);
                }
                matrices.pop();
            }
            matrices.pop();
        }

        matrices.translate(0.0F, 0.2F, -0.05F);
        renderItem(player, stack, ModelTransformationMode.FIRST_PERSON_RIGHT_HAND, false, matrices, consumers, light);
        matrices.pop();
    }
}
