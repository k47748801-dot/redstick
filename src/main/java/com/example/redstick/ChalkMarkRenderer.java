package com.example.redstick;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

public class ChalkMarkRenderer implements BlockEntityRenderer<ChalkMarkBlockEntity> {
    private static final Identifier DUST = Identifier.of(RedStickMod.MOD_ID, "textures/block/chalk_dust.png");

    public ChalkMarkRenderer(BlockEntityRendererFactory.Context context) {
    }

    @Override
    public void render(ChalkMarkBlockEntity mark, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light, int overlay) {
        VertexConsumer out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(DUST));
        MatrixStack.Entry entry = matrices.peek();
        for (Direction face : Direction.values()) {
            byte[] pixels = mark.getFace(face);
            if (pixels == null) {
                continue;
            }
            // чуть отступаем от блока, чтобы рисунок не мерцал
            float depth = face.getDirection() == Direction.AxisDirection.NEGATIVE ? 0.003F : 0.997F;
            for (int b = 0; b < 16; b++) {
                int a = 0;
                while (a < 16) {
                    int color = pixels[b * 16 + a];
                    int end = a + 1;
                    while (end < 16 && pixels[b * 16 + end] == color) {
                        end++;
                    }
                    if (color > 0 && color <= Chalk.COLORS.length) {
                        int rgb = Chalk.COLORS[color - 1];
                        float a0 = a / 16F, a1 = end / 16F, b0 = b / 16F, b1 = (b + 1) / 16F;
                        vertex(out, entry, face, a0, b0, depth, rgb, light, overlay);
                        vertex(out, entry, face, a1, b0, depth, rgb, light, overlay);
                        vertex(out, entry, face, a1, b1, depth, rgb, light, overlay);
                        vertex(out, entry, face, a0, b1, depth, rgb, light, overlay);
                    }
                    a = end;
                }
            }
        }
    }

    private static void vertex(VertexConsumer out, MatrixStack.Entry entry, Direction face,
                               float a, float b, float depth, int rgb, int light, int overlay) {
        float x = a, y = b, z = depth;
        if (face.getAxis() == Direction.Axis.Y) {
            y = depth;
            z = b;
        } else if (face.getAxis() == Direction.Axis.X) {
            x = depth;
            z = a;
        }
        out.vertex(entry.getPositionMatrix(), x, y, z)
                .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255)
                .texture(a, b).overlay(overlay).light(light)
                .normal(entry, 0.0F, 1.0F, 0.0F);
    }
}
