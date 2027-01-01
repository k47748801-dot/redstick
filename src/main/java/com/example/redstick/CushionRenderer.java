package com.example.redstick;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

/** Пуфик из ванильной шерсти нужного цвета. */
public class CushionRenderer extends EntityRenderer<CushionEntity> {
    public CushionRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(CushionEntity entity) {
        return Identifier.ofVanilla("textures/block/" + entity.getColor().getName() + "_wool.png");
    }

    @Override
    public void render(CushionEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        VertexConsumer out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(getTexture(entity)));
        MatrixStack.Entry entry = matrices.peek();
        // низ, середина, мягкий верх и пуговица
        box(out, entry, -6.5F, 0, -6.5F, 6.5F, 1, 6.5F, 0.75F, light);
        box(out, entry, -7.5F, 1, -7.5F, 7.5F, 5, 7.5F, 1.0F, light);
        box(out, entry, -6.5F, 5, -6.5F, 6.5F, 6, 6.5F, 0.93F, light);
        box(out, entry, -1, 6, -1, 1, 6.4F, 1, 0.65F, light);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    /** Коробка в пикселях. */
    private static void box(VertexConsumer out, MatrixStack.Entry entry, float x0, float y0, float z0,
                            float x1, float y1, float z1, float shade, int light) {
        for (Direction face : Direction.values()) {
            for (int i = 0; i < 4; i++) {
                int u = i == 1 || i == 2 ? 1 : 0;
                int v = i >= 2 ? 1 : 0;
                float x, y, z, tu, tv;
                if (face.getAxis() == Direction.Axis.Y) {
                    x = u == 0 ? x0 : x1;
                    z = v == 0 ? z0 : z1;
                    y = face == Direction.UP ? y1 : y0;
                    tu = x;
                    tv = z;
                } else if (face.getAxis() == Direction.Axis.X) {
                    z = u == 0 ? z0 : z1;
                    y = v == 0 ? y0 : y1;
                    x = face == Direction.EAST ? x1 : x0;
                    tu = z;
                    tv = y;
                } else {
                    x = u == 0 ? x0 : x1;
                    y = v == 0 ? y0 : y1;
                    z = face == Direction.SOUTH ? z1 : z0;
                    tu = x;
                    tv = y;
                }
                int c = (int) (255 * shade);
                out.vertex(entry.getPositionMatrix(), x / 16F, y / 16F, z / 16F)
                        .color(c, c, c, 255)
                        .texture((tu + 8) / 16F, (tv + 8) / 16F)
                        .overlay(OverlayTexture.DEFAULT_UV).light(light)
                        .normal(entry, face.getOffsetX(), face.getOffsetY(), face.getOffsetZ());
            }
        }
    }
}
