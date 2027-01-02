package com.example.pentacyano;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

import java.util.Random;

/** Искажение всего экрана под видео: 6 минут 49 секунд. */
public final class Trip {
    public static final float LENGTH = 409.0F;
    private static final SoundEvent SOUND = SoundEvent.of(Identifier.of("pentacyano", "long"));
    private static final String[] WORDS = {"Pentacyanocyclopentadiene.exe", "better luck next time lmao",
            "pentacyanocyclopentadiene", "loser", "C5H(CN)5", "ERROR"};

    private static boolean active;
    private static float elapsed;
    private static long last;
    private static SoundInstance sound;
    private static Framebuffer copy;

    // размеры экрана и матрица на время одного кадра
    private static float w;
    private static float h;
    private static Matrix4f matrix;

    private Trip() {
    }

    /** Новые координаты картинки (от 0 до 1) для точки экрана (от 0 до 1). */
    private interface Warp {
        float[] at(float x, float y);
    }

    private interface Tint {
        int at(int col, int row);
    }

    public static void start() {
        stop();
        MinecraftClient client = MinecraftClient.getInstance();
        active = true;
        elapsed = 0;
        last = System.nanoTime();
        sound = PositionedSoundInstance.master(SOUND, 1.0F, 1.0F);
        client.getMusicTracker().stop();
        client.getSoundManager().play(sound);
    }

    public static void stop() {
        active = false;
        if (sound != null) {
            MinecraftClient.getInstance().getSoundManager().stop(sound);
            sound = null;
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static void frame(DrawContext context) {
        if (!active) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        long now = System.nanoTime();
        if (!client.isPaused()) {
            elapsed += Math.min(0.5F, (now - last) / 1.0E9F);
        }
        last = now;
        if (elapsed >= LENGTH) {
            stop();
            return;
        }
        render(context, elapsed);
    }

    /** Нарисовать искажение для секунды t видео. */
    public static void render(DrawContext context, float t) {
        MinecraftClient client = MinecraftClient.getInstance();
        context.draw();
        capture(client);
        w = context.getScaledWindowWidth();
        h = context.getScaledWindowHeight();
        matrix = context.getMatrices().peek().getPositionMatrix();
        int frame = (int) (t * 12);
        Random random = new Random(frame * 7919L);

        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (t < 32) {
            intro(t);
        } else if (t < 61) {
            stripes(random, Math.min(1.0F, (t - 32) / 8.0F));
        } else if (t < 92) {
            colorWash(t, random);
        } else if (t < 122) {
            blocks(random, Math.min(1.0F, (t - 92) / 20.0F));
        } else if (t < 136) {
            tearing(random);
        } else if (t < 150) {
            tunnel(t);
        } else if (t < 168) {
            bands(t, random);
        } else if (t < 181) {
            swirl(t, random);
        } else if (t < 211) {
            diagonal(t);
        } else if (t < 243) {
            melt(t, random);
        } else if (t < 272) {
            gray(random);
        } else if (t < 302) {
            rings(t, t > 281);
        } else if (t < 333) {
            grayLines(t);
        } else if (t < 362) {
            tiles(t);
        } else if (t < 392) {
            wavy(t);
        } else if (t < 395) {
            blocks(random, 1.0F);
        } else {
            rect(0, 0, w, h, 0xFF000000);
            if (t < 401) {
                rect(w * 0.38F, h * 0.33F, w * 0.62F, h * 0.67F, 0xFF000A80);
            } else {
                rect(w * 0.4F, h * 0.72F, w * 0.4F + w * 0.2F * Math.min(1, (t - 401) / 7.0F), h * 0.74F, 0xFFBBBBBB);
            }
        }

        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();

        texts(context, client, t, random);
    }

    // ------------------------------------------------------------------ эффекты

    private static void intro(float t) {
        // тихое начало: окна с предупреждениями рисуются текстом, экран чуть дрожит
        if (t > 14) {
            float k = (t - 14) / 18.0F;
            screen(1, 1, (x, y) -> new float[]{x + MathHelper.sin(t * 40) * 0.004F * k, y}, (c, r) -> -1);
        }
    }

    private static void stripes(Random random, float power) {
        int rows = 90;
        float[] shift = new float[rows];
        int[] color = new int[rows];
        for (int i = 0; i < rows; i++) {
            shift[i] = (random.nextFloat() - 0.5F) * power;
            color[i] = hsv(random.nextFloat(), 0.7F, 1.0F, 1.0F);
        }
        rows(rows, (row, x) -> x + shift[row], row -> color[row]);
        for (int i = 0; i < rows; i++) {
            if (random.nextFloat() < 0.75F * power) {
                rect(0, h * i / rows, w, h * (i + 1) / rows,
                        hsv(random.nextFloat(), 0.4F, 0.6F, 0.75F * power));
            }
        }
    }

    private static void colorWash(float t, Random random) {
        float split = 0.35F + 0.3F * MathHelper.sin(t * 0.9F);
        float hue = t * 0.13F;
        screen(40, 24, (x, y) -> new float[]{x, y + MathHelper.sin(x * 9 + t * 3) * 0.08F},
                (c, r) -> hsv(hue + c * 0.004F, 0.9F, 1.0F, 1.0F));
        rect(0, 0, w, h * split, hsv(hue + 0.4F, 0.7F, 0.9F, 0.65F));
        rect(0, h * split, w, h, hsv(hue + 0.05F, 0.8F, 0.8F, 0.4F));
    }

    private static void blocks(Random random, float power) {
        screen(1, 1, (x, y) -> new float[]{x, y}, (c, r) -> -1);
        int count = (int) (900 * power);
        float size = w / 48.0F;
        for (int i = 0; i < count; i++) {
            float x = random.nextInt(48) * size;
            float y = random.nextInt((int) (h / size) + 1) * size;
            if (random.nextFloat() < 0.5F) {
                float u = random.nextFloat() * 0.9F;
                float v = random.nextFloat() * 0.9F;
                texQuad(x, y, x + size * 2, y + size, u, v, u + 0.05F, v + 0.04F,
                        hsv(random.nextFloat(), 0.8F, 1.0F, 1.0F));
            } else {
                rect(x, y, x + size * (0.3F + random.nextFloat()), y + size * random.nextFloat(),
                        hsv(random.nextFloat(), random.nextFloat(), 0.4F + random.nextFloat() * 0.6F, 0.85F));
            }
        }
    }

    private static void tearing(Random random) {
        int rows = 60;
        float[] shift = new float[rows];
        int[] color = new int[rows];
        for (int i = 0; i < rows; i++) {
            shift[i] = (random.nextFloat() - 0.5F) * 0.35F;
            color[i] = hsv(random.nextFloat(), 0.6F, 1.0F, 1.0F);
        }
        rows(rows, (row, x) -> x + shift[row], row -> color[row]);
    }

    private static void tunnel(float t) {
        screen(64, 36, (x, y) -> {
            float dx = x - 0.5F;
            float dy = y - 0.5F;
            float d = MathHelper.sqrt(dx * dx + dy * dy);
            float zoom = 1.0F + 0.8F * MathHelper.sin(d * 22 - t * 5);
            return new float[]{0.5F + dx * zoom, 0.5F + dy * zoom};
        }, (c, r) -> hsv((c + r) * 0.008F + t * 0.2F, 0.6F, 1.0F, 1.0F));
    }

    private static void bands(float t, Random random) {
        boolean vertical = ((int) (t / 3)) % 2 == 0;
        screen(48, 32, (x, y) -> vertical
                        ? new float[]{x, y + 0.4F * MathHelper.sin((int) (x * 8) * 2.1F + t * 2)}
                        : new float[]{x + 0.4F * MathHelper.sin((int) (y * 6) * 2.7F + t * 2), y},
                (c, r) -> hsv((vertical ? c / 12 : r / 8) * 0.23F + t * 0.1F, 0.85F, 1.0F, 1.0F));
        for (int i = 0; i < 40; i++) {
            float y = random.nextFloat() * h;
            rect(0, y, w, y + 1.5F, hsv(random.nextFloat(), 0.8F, 1.0F, 0.5F));
        }
    }

    private static void swirl(float t, Random random) {
        screen(64, 36, (x, y) -> {
            float dx = x - 0.5F;
            float dy = y - 0.5F;
            float d = MathHelper.sqrt(dx * dx + dy * dy);
            float a = (float) MathHelper.atan2(dy, dx) + (0.8F - d) * 4 * MathHelper.sin(t * 1.3F);
            return new float[]{0.5F + MathHelper.cos(a) * d, 0.5F + MathHelper.sin(a) * d};
        }, (c, r) -> hsv(t * 0.25F, 0.7F, 1.0F, 1.0F));
        if (t < 171) {
            rect(0, 0, w, h, 0xCC8A1AA8);
        }
    }

    private static void diagonal(float t) {
        screen(48, 28, (x, y) -> new float[]{x + 0.03F * MathHelper.sin((x + y) * 30 + t * 4), y},
                (c, r) -> hsv((c + r) * 0.07F - t * 0.5F, 0.9F, 1.0F, 1.0F));
        float step = w / 22.0F;
        float move = (t * 30) % (step * 3);
        int i = 0;
        for (float x = -h - step * 3 + move; x < w; x += step, i++) {
            quad(x, 0, x + step * 0.45F, 0, x + step * 0.45F + h, h, x + h, h,
                    hsv(i % 3 / 3.0F, 0.9F, 1.0F, 0.4F));
        }
    }

    private static void melt(float t, Random random) {
        float hue = (int) (t / 3) * 0.17F;
        screen(64, 36, (x, y) -> new float[]{x, y - 0.25F * y * Math.abs(MathHelper.sin(x * 23 + MathHelper.sin(x * 7 + t)))},
                (c, r) -> hsv(hue + c * 0.006F, 0.8F, 1.0F, 1.0F));
        for (int i = 0; i < 64; i++) {
            float x = w * i / 64;
            float down = h * (0.5F + 0.5F * MathHelper.sin(i * 1.7F + t * 0.7F));
            rect(x, 0, x + w / 64, down, hsv(hue + i * 0.012F, 0.5F, 1.0F, 0.35F));
        }
        rect(0, 0, w, h, 0x50FFFFFF);
    }

    private static void gray(Random random) {
        screen(1, 1, (x, y) -> new float[]{x, y}, (c, r) -> -1);
        rect(0, 0, w, h, 0xE8808080);
        for (int i = 0; i < 60; i++) {
            float y = random.nextFloat() * h;
            float x = random.nextFloat() * w;
            rect(x, y, x + random.nextFloat() * w * 0.4F, y + 1, hsv(random.nextFloat(), 0.5F, 0.8F, 0.8F));
        }
    }

    private static void rings(float t, boolean colorless) {
        screen(64, 36, (x, y) -> {
            float dx = x - 0.5F;
            float dy = y - 0.5F;
            float d = MathHelper.sqrt(dx * dx + dy * dy);
            float zoom = 1.0F + 0.12F * MathHelper.sin(d * 60 - t * 8);
            return new float[]{0.5F + dx * zoom, 0.5F + dy * zoom};
        }, (c, r) -> -1);
        if (colorless) {
            rect(0, 0, w, h, 0x90B8B8B8);
        }
        float max = MathHelper.sqrt(w * w + h * h) / 2;
        float step = max / 24;
        int n = 0;
        for (float inner = (t * 40) % step; inner < max; inner += step, n++) {
            int color = colorless ? (n % 2 == 0 ? 0x70FFFFFF : 0x70404040)
                    : hsv(n / 8.0F - t * 0.3F, 0.9F, 1.0F, 0.45F);
            for (int s = 0; s < 40; s++) {
                float a = s * MathHelper.TAU / 40;
                float b = (s + 1) * MathHelper.TAU / 40;
                float outer = inner + step * 0.55F;
                quad(w / 2 + MathHelper.cos(a) * inner, h / 2 + MathHelper.sin(a) * inner,
                        w / 2 + MathHelper.cos(b) * inner, h / 2 + MathHelper.sin(b) * inner,
                        w / 2 + MathHelper.cos(b) * outer, h / 2 + MathHelper.sin(b) * outer,
                        w / 2 + MathHelper.cos(a) * outer, h / 2 + MathHelper.sin(a) * outer, color);
            }
        }
    }

    private static void grayLines(float t) {
        screen(32, 18, (x, y) -> new float[]{x + 0.05F * MathHelper.sin(y * 12 + t), y}, (c, r) -> -1);
        rect(0, 0, w, h, 0x80808080);
        float slope = 0.22F * w * (t < 306 ? 2.5F : 1.0F);
        float step = h / 28.0F;
        for (float y = -slope + (t * 12) % step; y < h; y += step) {
            quad(0, y, w, y + slope, w, y + slope + step * 0.45F, 0, y + step * 0.45F, 0xB0303030);
            quad(0, y + step * 0.45F, w, y + slope + step * 0.45F, w, y + slope + step * 0.65F,
                    0, y + step * 0.65F, 0x90E0E0E0);
        }
    }

    private static void tiles(float t) {
        int across = t < 336 ? 3 : t < 355 ? 7 : 10;
        int down = Math.max(2, across * 2 / 3);
        screen(across * 6, down * 6, (x, y) -> new float[]{(x * across + t * 0.2F) % 1.0F, (y * down) % 1.0F},
                (c, r) -> {
                    float p = (c % 6) / 5.0F;
                    return (r / 6) % 2 == 0 ? hsv(0.33F - p * 0.33F, 1.0F, 1.0F, 1.0F)
                            : hsv(p * 0.25F, 1.0F, 1.0F, 1.0F);
                });
    }

    private static void wavy(float t) {
        screen(64, 36, (x, y) -> new float[]{
                        x + 0.06F * MathHelper.sin(y * 28 + t * 5) * Math.max(0, 1 - Math.abs(x - 0.5F) * 2.2F),
                        y + 0.02F * MathHelper.sin(x * 16 + t * 3)},
                (c, r) -> 0xFF8CD0FF);
    }

    private static void texts(DrawContext context, MinecraftClient client, float t, Random random) {
        if (t >= 395) {
            return;
        }
        if (t < 32) {
            if (t > 3 && t < 14) {
                window(context, client, w * 0.18F, h * 0.12F, w * 0.82F, h * 0.75F, "pentacyanocyclopentadiene.txt",
                        "Ты запустил pentacyanocyclopentadiene.", "Выйти: /pentacyanocyclopentadiene stop");
            } else if (t > 20) {
                window(context, client, w * 0.3F, h * 0.35F, w * 0.7F, h * 0.62F, "Внимание!",
                        t < 27 ? "Это будет искажать экран." : "Последнее предупреждение!",
                        t < 27 ? "Продолжить?" : "Пути назад нет (почти).");
            }
            return;
        }
        int amount = t < 122 ? 0 : t < 181 ? 5 : t < 272 ? 14 : t < 362 ? 9 : 16;
        Random place = new Random((int) (t * 3) * 31L);
        for (int i = 0; i < amount; i++) {
            String word = WORDS[place.nextInt(WORDS.length)];
            int color = hsv(place.nextFloat(), 0.8F, 1.0F, 1.0F);
            context.drawTextWithShadow(client.textRenderer, word,
                    (int) (place.nextFloat() * w) - 30, (int) (place.nextFloat() * h), color);
        }
    }

    private static void window(DrawContext context, MinecraftClient client, float x0, float y0, float x1, float y1,
                               String title, String first, String second) {
        context.fill((int) x0, (int) y0, (int) x1, (int) y1, 0xFFF0F0F0);
        context.fill((int) x0, (int) y0, (int) x1, (int) y0 + 14, 0xFF3A6EA5);
        context.drawText(client.textRenderer, title, (int) x0 + 4, (int) y0 + 3, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, first, (int) x0 + 6, (int) y0 + 22, 0xFF101010, false);
        context.drawText(client.textRenderer, second, (int) x0 + 6, (int) y0 + 34, 0xFF101010, false);
    }

    // ------------------------------------------------------------------ рисование

    /** Копия готового кадра игры, чтобы рисовать её искажённой. */
    private static void capture(MinecraftClient client) {
        Framebuffer main = client.getFramebuffer();
        int width = main.textureWidth;
        int height = main.textureHeight;
        if (copy == null) {
            copy = new SimpleFramebuffer(width, height, false, MinecraftClient.IS_SYSTEM_MAC);
        } else if (copy.textureWidth != width || copy.textureHeight != height) {
            copy.resize(width, height, MinecraftClient.IS_SYSTEM_MAC);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, copy.fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, width, height, 0, 0, width, height,
                GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        // прозрачные точки копии делаем непрозрачными
        copy.beginWrite(false);
        RenderSystem.colorMask(false, false, false, true);
        RenderSystem.clearColor(0, 0, 0, 1);
        RenderSystem.clear(GL30.GL_COLOR_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
        RenderSystem.colorMask(true, true, true, true);
        main.beginWrite(false);
    }

    private static int hsv(float hue, float saturation, float value, float alpha) {
        int rgb = MathHelper.hsvToRgb(MathHelper.fractionalPart(hue + 100), MathHelper.clamp(saturation, 0, 1),
                MathHelper.clamp(value, 0, 0.999F));
        return ((int) (MathHelper.clamp(alpha, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static float wrap(float u) {
        float m = u % 2.0F;
        if (m < 0) {
            m += 2.0F;
        }
        return m > 1.0F ? 2.0F - m : m;
    }

    private static BufferBuilder textured() {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, copy.getColorAttachment());
        RenderSystem.setShaderColor(1, 1, 1, 1);
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
    }

    private static void point(BufferBuilder buffer, float x, float y, float u, float v, int color) {
        buffer.vertex(matrix, x, y, 0).texture(u, 1.0F - v).color(color);
    }

    /** Весь экран сеткой cols x rows с искажением. */
    private static void screen(int cols, int rows, Warp warp, Tint tint) {
        BufferBuilder buffer = textured();
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                float x0 = (float) c / cols;
                float x1 = (float) (c + 1) / cols;
                float y0 = (float) r / rows;
                float y1 = (float) (r + 1) / rows;
                int color = tint.at(c, r);
                float[][] corners = {{x0, y0}, {x0, y1}, {x1, y1}, {x1, y0}};
                for (float[] p : corners) {
                    float[] uv = warp.at(p[0], p[1]);
                    point(buffer, p[0] * w, p[1] * h, wrap(uv[0]), wrap(uv[1]), color);
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private interface RowShift {
        float at(int row, float x);
    }

    /** Горизонтальные полосы, каждая сдвинута по-своему. */
    private static void rows(int rows, RowShift shift, java.util.function.IntUnaryOperator tint) {
        BufferBuilder buffer = textured();
        int parts = 8;
        for (int r = 0; r < rows; r++) {
            float y0 = (float) r / rows;
            float y1 = (float) (r + 1) / rows;
            int color = tint.applyAsInt(r);
            for (int c = 0; c < parts; c++) {
                float x0 = (float) c / parts;
                float x1 = (float) (c + 1) / parts;
                float u0 = wrap(shift.at(r, x0));
                float u1 = wrap(shift.at(r, x1));
                point(buffer, x0 * w, y0 * h, u0, y0, color);
                point(buffer, x0 * w, y1 * h, u0, y1, color);
                point(buffer, x1 * w, y1 * h, u1, y1, color);
                point(buffer, x1 * w, y0 * h, u1, y0, color);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void texQuad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1,
                                int color) {
        BufferBuilder buffer = textured();
        point(buffer, x0, y0, u0, v0, color);
        point(buffer, x0, y1, u0, v1, color);
        point(buffer, x1, y1, u1, v1, color);
        point(buffer, x1, y0, u1, v0, color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void rect(float x0, float y0, float x1, float y1, int color) {
        quad(x0, y0, x0, y1, x1, y1, x1, y0, color);
    }

    private static void quad(float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy,
                             int color) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        BufferBuilder buffer = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, ax, ay, 0).color(color);
        buffer.vertex(matrix, bx, by, 0).color(color);
        buffer.vertex(matrix, cx, cy, 0).color(color);
        buffer.vertex(matrix, dx, dy, 0).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }
}
