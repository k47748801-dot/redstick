package com.example.pentacyano;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.MathHelper;

/** Рвёт модель на сдвинутые полосы разных цветов, как помехи на экране. */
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
        float amp = 0.1F + power * 1.1F;
        out.vertex(x + (noise(y, 11) - 0.5F) * amp, y, z + (noise(y, 47) - 0.5F) * amp);
        return this;
    }

    /** Случайное число для полосы высотой 1/6 блока, меняется каждые 2 тика. */
    private float noise(float y, int seed) {
        int n = MathHelper.floor(y * 6.0F) * 374761393 + (int) (time / 2) * 668265263 + seed * 1442695041;
        n = (n ^ (n >>> 13)) * 1274126177;
        return ((n ^ (n >>> 16)) & 1023) / 1023.0F;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        int rgb = MathHelper.hsvToRgb(noise(height, 5) * 0.999F, 0.9F, 1.0F);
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
