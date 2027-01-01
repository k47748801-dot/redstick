package com.example.redstick;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

/** Показывает еду в выдвинутой корзине. */
public class AirFryerRenderer implements BlockEntityRenderer<AirFryerBlockEntity> {
    public AirFryerRenderer(BlockEntityRendererFactory.Context context) {
    }

    @Override
    public void render(AirFryerBlockEntity fryer, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light, int overlay) {
        if (fryer.getWorld() == null || fryer.getFood().isEmpty()
                || !fryer.getCachedState().isOf(RedStickMod.AIR_FRYER)
                || !fryer.getCachedState().get(AirFryerBlock.OPEN)) {
            return;
        }
        Direction facing = fryer.getCachedState().get(AirFryerBlock.FACING);
        matrices.push();
        matrices.translate(0.5F + facing.getOffsetX() * 0.6F, 0.16F, 0.5F + facing.getOffsetZ() * 0.6F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
        matrices.scale(0.5F, 0.5F, 0.5F);
        MinecraftClient.getInstance().getItemRenderer().renderItem(fryer.getFood(), ModelTransformationMode.FIXED,
                WorldRenderer.getLightmapCoordinates(fryer.getWorld(), fryer.getPos().offset(facing)), overlay,
                matrices, consumers, fryer.getWorld(), 0);
        matrices.pop();
    }
}
