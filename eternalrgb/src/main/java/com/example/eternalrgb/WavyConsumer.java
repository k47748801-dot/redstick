package com.example.eternalrgb;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.MathHelper;

/** Гнёт модель волнами и переливает её цветами радуги. */
public class WavyConsumer implements VertexConsumer {
    private final VertexConsumer out;
    private final float time;
    private final float power;
    private float height;

    public WavyConsumer(VertexConsumer out, float time, float power) {
        this.out = out;
        this.time = time;
        this.power = power;
    }

    @Override
    public VertexConsumer vertex(float x, float y, float z) {
        height = y;
        float amp = 0.08F + power * 0.55F;
        out.vertex(x + MathHelper.sin(y * 5.0F + time * 0.7F) * amp,
                y + MathHelper.sin(x * 4.0F + time * 0.5F) * amp * 0.5F,
                z + MathHelper.cos(y * 4.0F + time * 0.6F) * amp);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        int rgb = MathHelper.hsvToRgb(MathHelper.fractionalPart(height * 0.45F + time * 0.04F), 0.85F, 1.0F);
        out.color(red * ((rgb >> 16) & 255) / 255, green * ((rgb >> 8) & 255) / 255,
                blue * (rgb & 255) / 255, alpha);
        return this;
    }

    @Override
    public VertexConsumer texture(float u, float v) {
        out.texture(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlay(int u, int v) {
        out.overlay(u, v);
        return this;
    }

    @Override
    public VertexConsumer light(int u, int v) {
        out.light(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        out.normal(x, y, z);
        return this;
    }
}
