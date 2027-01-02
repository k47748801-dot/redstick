package com.example.eraser;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

/** Рисует «пустую текстуру» поверх блока по его форме. */
public class ErasedRenderer extends EntityRenderer<ErasedEntity> {
    private static final float GAP = 0.002F;

    public ErasedRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ErasedEntity entity) {
        return Identifier.of(EraserMod.MOD_ID, "textures/entity/erase_"
                + Math.max(1, Math.min(ErasedEntity.FULL, entity.getStage())) + ".png");
    }

    @Override
    public void render(ErasedEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        if (entity.getStage() <= 0) {
            return;
        }
        BlockPos pos = entity.getBlockPos();
        BlockState state = entity.getWorld().getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        VoxelShape shape = state.getOutlineShape(entity.getWorld(), pos);
        if (shape.isEmpty()) {
            shape = VoxelShapes.fullCube();
        }
        matrices.push();
        matrices.translate(pos.getX() - entity.getX(), pos.getY() - entity.getY(), pos.getZ() - entity.getZ());
        MatrixStack.Entry entry = matrices.peek();
        VertexConsumer out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(getTexture(entity)));
        for (Box box : shape.getBoundingBoxes()) {
            for (Direction face : Direction.values()) {
                int faceLight = WorldRenderer.getLightmapCoordinates(entity.getWorld(), pos.offset(face));
                face(out, entry, box, face, faceLight);
            }
        }
        matrices.pop();
    }

    private static void face(VertexConsumer out, MatrixStack.Entry entry, Box box, Direction face, int light) {
        for (int i = 0; i < 4; i++) {
            boolean u = i == 1 || i == 2;
            boolean v = i >= 2;
            float x, y, z, tu, tv;
            if (face.getAxis() == Direction.Axis.Y) {
                x = (float) (u ? box.maxX : box.minX);
                z = (float) (v ? box.maxZ : box.minZ);
                y = (float) (face == Direction.UP ? box.maxY + GAP : box.minY - GAP);
                tu = x;
                tv = z;
            } else if (face.getAxis() == Direction.Axis.X) {
                z = (float) (u ? box.maxZ : box.minZ);
                y = (float) (v ? box.maxY : box.minY);
                x = (float) (face == Direction.EAST ? box.maxX + GAP : box.minX - GAP);
                tu = z;
                tv = 1 - y;
            } else {
                x = (float) (u ? box.maxX : box.minX);
                y = (float) (v ? box.maxY : box.minY);
                z = (float) (face == Direction.SOUTH ? box.maxZ + GAP : box.minZ - GAP);
                tu = x;
                tv = 1 - y;
            }
            out.vertex(entry.getPositionMatrix(), x, y, z)
                    .color(255, 255, 255, 255)
                    .texture(tu, tv).overlay(OverlayTexture.DEFAULT_UV).light(light)
                    .normal(entry, 0.0F, 1.0F, 0.0F);
        }
    }
}
