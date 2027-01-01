package com.example.newyear;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Ёлка из ярусов-конусов, гирлянда по спирали и звезда. */
public class TreeRenderer extends EntityRenderer<TreeEntity> {
    private static final Identifier NEEDLES = Identifier.of(NewYearMod.MOD_ID, "textures/entity/needles.png");
    private static final Identifier PLAIN = Identifier.of(NewYearMod.MOD_ID, "textures/entity/plain.png");
    private static final int SIDES = 12;
    private static final int STEPS = 280;
    private static final int[] BULBS = {0xFF3B3B, 0xFFD52E, 0x3F9BFF, 0x4CF060, 0xFF62E0};

    public TreeRenderer(EntityRendererFactory.Context context) {
        super(context);
        shadowRadius = 1.4F;
    }

    @Override
    public Identifier getTexture(TreeEntity entity) {
        return NEEDLES;
    }

    /** Ширина ёлки на высоте y. */
    private static float outline(float y) {
        return 1.6F - (y - 0.9F) * 0.352F;
    }

    @Override
    public void render(TreeEntity tree, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        MatrixStack.Entry entry = matrices.peek();

        // хвоя
        VertexConsumer out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(NEEDLES));
        for (int tier = 0; tier < 5; tier++) {
            float y0 = 0.9F + tier * 0.8F;
            float y1 = y0 + 1.2F;
            float r0 = outline(y0);
            float r1 = Math.max(0.02F, r0 - 1.0F);
            int color = tier % 2 == 0 ? 0x2E8A45 : 0x35964C;
            for (int i = 0; i < SIDES; i++) {
                float a = (i + tier * 0.5F) * MathHelper.TAU / SIDES;
                float b = (i + 1 + tier * 0.5F) * MathHelper.TAU / SIDES;
                float ax = MathHelper.cos(a), az = MathHelper.sin(a);
                float bx = MathHelper.cos(b), bz = MathHelper.sin(b);
                float mx = MathHelper.cos((a + b) / 2), mz = MathHelper.sin((a + b) / 2);
                v(out, entry, ax * r0, y0, az * r0, 0, 1, color, light, mx, 0.5F, mz);
                v(out, entry, bx * r0, y0, bz * r0, 1, 1, color, light, mx, 0.5F, mz);
                v(out, entry, bx * r1, y1, bz * r1, 0.7F, 0, color, light, mx, 0.5F, mz);
                v(out, entry, ax * r1, y1, az * r1, 0.3F, 0, color, light, mx, 0.5F, mz);
                // низ яруса
                v(out, entry, ax * r0, y0, az * r0, 0, 1, 0x1F6030, light, 0, 1, 0);
                v(out, entry, bx * r0, y0, bz * r0, 1, 1, 0x1F6030, light, 0, 1, 0);
                v(out, entry, 0, y0 + 0.15F, 0, 0.5F, 0, 0x1F6030, light, 0, 1, 0);
                v(out, entry, 0, y0 + 0.15F, 0, 0.5F, 0, 0x1F6030, light, 0, 1, 0);
            }
        }

        // ствол и подставка
        out = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(PLAIN));
        box(out, entry, 0, 0.6F, 0, 0.22F, 0.6F, 0x6E4A2A, light);
        box(out, entry, 0, 0.12F, 0, 0.5F, 0.12F, 0xA82A2A, light);

        // звезда
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        box(out, entry, 0, 5.45F, 0, 0.1F, 0.1F, 0xFFE24A, full);
        for (int i = 0; i < 5; i++) {
            float a = MathHelper.HALF_PI + i * MathHelper.TAU / 5;
            float x = MathHelper.cos(a), y = MathHelper.sin(a);
            float px = -y * 0.1F, py = x * 0.1F;
            v(out, entry, px, 5.45F + py, 0, 0, 0, 0xFFD52E, full, 0, 1, 0);
            v(out, entry, x * 0.38F, 5.45F + y * 0.38F, 0, 1, 0, 0xFFF08A, full, 0, 1, 0);
            v(out, entry, -px, 5.45F - py, 0, 1, 1, 0xFFD52E, full, 0, 1, 0);
            v(out, entry, 0, 5.45F, 0, 0, 1, 0xFFD52E, full, 0, 1, 0);
        }

        // гирлянда: плавно догоняет то, что намотал игрок
        float now = tree.age + tickDelta;
        float target = tree.getWound() / (float) TreeEntity.FULL;
        if (tree.shown < 0) {
            tree.shown = target;
        } else {
            tree.shown = MathHelper.stepTowards(tree.shown, target,
                    Math.max(0, now - tree.shownAt) / TreeEntity.FULL * 1.2F);
        }
        tree.shownAt = now;

        int steps = (int) (tree.shown * STEPS);
        int blink = (int) (now / 8);
        for (int i = 0; i < steps; i++) {
            float[] p = spiral(i), q = spiral(i + 1);
            v(out, entry, p[0], p[1] - 0.025F, p[2], 0, 0, 0x14361C, light, 0, 1, 0);
            v(out, entry, q[0], q[1] - 0.025F, q[2], 1, 0, 0x14361C, light, 0, 1, 0);
            v(out, entry, q[0], q[1] + 0.025F, q[2], 1, 1, 0x14361C, light, 0, 1, 0);
            v(out, entry, p[0], p[1] + 0.025F, p[2], 0, 1, 0x14361C, light, 0, 1, 0);
            if (i % 5 == 2) {
                int n = i / 5;
                boolean on = (n + blink) % 3 != 0;
                int color = BULBS[n % BULBS.length];
                if (!on) {
                    color = (color >> 1) & 0x7F7F7F;
                }
                box(out, entry, p[0], p[1] - 0.07F, p[2], 0.065F, 0.08F, color, on ? full : light);
            }
        }
        super.render(tree, yaw, tickDelta, matrices, vertices, light);
    }

    private static float[] spiral(int i) {
        float t = i / (float) STEPS;
        float y = 1.0F + t * 4.0F;
        float r = outline(y) + 0.07F;
        float a = t * 6.5F * MathHelper.TAU;
        return new float[]{MathHelper.cos(a) * r, y, MathHelper.sin(a) * r};
    }

    /** Коробочка: центр, половина ширины и половина высоты. */
    private static void box(VertexConsumer out, MatrixStack.Entry e, float x, float y, float z,
                            float w, float h, int color, int light) {
        float[][] c = {{-w, -w}, {w, -w}, {w, w}, {-w, w}};
        for (int i = 0; i < 4; i++) {
            float[] a = c[i], b = c[(i + 1) % 4];
            v(out, e, x + a[0], y - h, z + a[1], 0, 1, color, light, 0, 1, 0);
            v(out, e, x + b[0], y - h, z + b[1], 1, 1, color, light, 0, 1, 0);
            v(out, e, x + b[0], y + h, z + b[1], 1, 0, color, light, 0, 1, 0);
            v(out, e, x + a[0], y + h, z + a[1], 0, 0, color, light, 0, 1, 0);
        }
        for (float dy : new float[]{-h, h}) {
            for (float[] a : c) {
                v(out, e, x + a[0], y + dy, z + a[1], 0, 0, color, light, 0, 1, 0);
            }
        }
    }

    private static void v(VertexConsumer out, MatrixStack.Entry e, float x, float y, float z, float u, float vv,
                          int color, int light, float nx, float ny, float nz) {
        out.vertex(e.getPositionMatrix(), x, y, z)
                .color((color >> 16) & 255, (color >> 8) & 255, color & 255, 255)
                .texture(u, vv).overlay(OverlayTexture.DEFAULT_UV).light(light)
                .normal(e, nx, ny, nz);
    }
}
