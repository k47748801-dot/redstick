package com.example.xcf;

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
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

import java.util.Random;

/** Искажение всего экрана под видео XCF: 4 минуты 27 секунд. */
public final class Trip {
    public static final float LENGTH = 267.4F;
    private static final SoundEvent SOUND = SoundEvent.of(Identifier.of("xcf", "long"));
    private static boolean active;
    private static float elapsed;
    private static long last;
    private static SoundInstance sound;
    private static Framebuffer copy;
    private static NativeImageBackedTexture noise;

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
        Random random = new Random((int) (t * 10) * 7919L);

        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (t >= 14 && t < 22) {
            rainbowColumns(t);
        } else if (t >= 22 && t < 44) {
            grayColumns(t);
        } else if (t >= 44 && t < 75) {
            zigzag(t);
            tubes(t, 44, 2 + (int) ((t - 44) / 4), 1.0F);
        } else if (t >= 75 && t < 105) {
            if (t > 80) {
                blur((t - 80) / 20.0F);
            }
            tubes(t, 75, 1 + (int) ((t - 75) / 3), 1.0F);
        } else if (t >= 105 && t < 137) {
            rainbowRows(t);
            cubes(t, 14);
        } else if (t >= 137 && t < 168) {
            if (t > 140) {
                blobs(t);
            }
            tubes(t, 137, 2, 1.0F);
        } else if (t >= 168 && t < 190) {
            if (t > 173 && t < 187) {
                burst(t);
            }
            shapes(t, t < 170 ? 5 : 45, 168);
            tubes(t, 168, 2, 1.0F);
        } else if (t >= 190 && t < 225) {
            boolean noisy = t < 201 || (t > 208 && t < 213) || (t > 215 && t < 219) || t > 221;
            if (noisy) {
                noise(random, 0.6F);
            }
            shapes(t, noisy ? 22 : 7, 190);
            tubes(t, 190, 1, 1.0F);
        } else if (t >= 252 && t < 255) {
            rect(0, 0, w, h, 0xFF000000);
        } else if (t >= 255 && t < 260) {
            rect(0, 0, w, h, 0xFF3A6EA5);
        } else if (t >= 260) {
            rect(0, 0, w, h, 0xFF000000);
        }

        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();

        windows(context, client, t);
    }

    // ------------------------------------------------------------------ эффекты

    /** Широкие разноцветные вертикальные столбы, бледнеющие со временем. */
    private static void rainbowColumns(float t) {
        screen(24, 1, (x, y) -> new float[]{x, y}, (c, r) -> hsv(c * 0.09F + t * 0.15F,
                0.75F * Math.max(0.1F, 1 - (t - 14) / 9.0F), 1.0F, 1.0F));
        columnLines(t, 60);
    }

    /** Серый зернистый экран с тонкими цветными линиями. */
    private static void grayColumns(float t) {
        rect(0, 0, w, h, 0xB0909090);
        noise(new Random((int) (t * 12)), 0.22F);
        columnLines(t, 45);
        if (t > 32 && t < 38) {
            texQuad(w * 0.4F, h * 0.55F, w * 0.65F, h * 0.62F, 0.4F, 0.4F, 0.6F, 0.46F, 0xFF40A0FF);
        }
    }

    private static void columnLines(float t, int count) {
        Random random = new Random((int) (t * 2) * 97L);
        for (int i = 0; i < count; i++) {
            float x = random.nextFloat() * w;
            rect(x, 0, x + 0.8F, h, hsv(random.nextFloat(), 0.9F, 1.0F, 0.65F));
        }
    }

    /** Полосатые «шевронные» дорожки по диагонали. */
    private static void zigzag(float t) {
        int count = 1 + (int) Math.min(8, (t - 44) / 2.5F);
        for (int k = 0; k < count; k++) {
            Random random = new Random(k * 131L + 5);
            float slope = k % 2 == 0 ? 1.0F : -1.0F;
            float start = random.nextFloat() * (w + h) - h * 0.5F;
            float width = h * (0.18F + random.nextFloat() * 0.12F);
            float grown = Math.min(1.0F, (t - 44 - k * 2.0F) / 5.0F) * h;
            for (float y = 0; y < grown; y += 2.0F) {
                float x = start + slope * y;
                int color = ((int) (y / 2 + t * 10)) % 2 == 0 ? 0xF0202020 : 0xF0D8D8D8;
                rect(x, y, x + width, y + 1.0F, color);
                rect(x, y + 1.0F, x + width, y + 2.0F, ((int) (y / 8)) % 3 == 0
                        ? hsv(k * 0.23F, 0.8F, 0.8F, 0.9F) : 0xF0808080);
            }
        }
    }

    /** Треугольная волна: точка летает туда-сюда и отскакивает от краёв. */
    private static float bounce(float value) {
        return wrap(value);
    }

    /** Объёмные разноцветные «трубы», отскакивающие от краёв экрана. */
    private static void tubes(float t, float since, int count, float alpha) {
        for (int k = 0; k < Math.min(count, 9); k++) {
            Random random = new Random(k * 313L + (long) since);
            float px = random.nextFloat() * 2;
            float py = random.nextFloat() * 2;
            float speed = 0.14F + random.nextFloat() * 0.08F;
            float hue = random.nextFloat();
            float size = h * 0.085F;
            float born = since + k * 2.5F;
            if (t < born) {
                continue;
            }
            int parts = (int) Math.min(90, (t - born) * 30);
            for (int i = parts; i >= 0; i--) {
                float time = t - i / 30.0F;
                float x = bounce(px + time * speed) * (w - size);
                float y = bounce(py + time * speed * 1.7F) * (h - size);
                float light = 1.0F - 0.75F * i / 90.0F;
                rect(x, y, x + size, y + size, hsv(hue, 0.95F, light * 0.85F, alpha));
                if (i == 0) {
                    rect(x + 2, y + 2, x + size - 2, y + size - 2, hsv(hue, 0.85F, 1.0F, alpha));
                }
            }
        }
    }

    /** Размытие: несколько сдвинутых копий экрана поверх друг друга. */
    private static void blur(float power) {
        float amount = Math.min(1.0F, power) * 0.035F;
        for (int i = 1; i <= 6; i++) {
            float angle = i * MathHelper.TAU / 6;
            float dx = MathHelper.cos(angle) * amount;
            float dy = MathHelper.sin(angle) * amount;
            screen(1, 1, (x, y) -> new float[]{x + dx, y + dy},
                    (c, r) -> hsv(angle / MathHelper.TAU, 0.6F, 1.0F, 0.3F));
        }
    }

    /** Радужные горизонтальные полосы, картинка ползёт вверх. */
    private static void rainbowRows(float t) {
        float scroll = t > 108 ? (t - 108) * 0.12F : 0;
        screen(1, 60, (x, y) -> new float[]{x, (y + scroll) % 1.0F}, (c, r) -> -1);
        int rows = 72;
        for (int i = 0; i < rows; i++) {
            float y0 = h * i / rows;
            float hue = i / 14.0F + t * 0.08F;
            float value = 0.25F + 0.75F * (i % 14) / 13.0F;
            rect(0, y0, w, y0 + h / rows, hsv(hue, 0.9F, value, 0.72F));
        }
    }

    /** Маленькие кубики с хвостом. */
    private static void cubes(float t, int count) {
        for (int k = 0; k < count; k++) {
            Random random = new Random(k * 977L + (int) (t / 2.5F));
            float size = h * 0.06F;
            float x = random.nextFloat() * (w - size);
            float y = random.nextFloat() * (h - size);
            float hue = random.nextFloat();
            for (int i = 5; i >= 0; i--) {
                float d = i * 3.0F;
                rect(x - d, y - d, x - d + size, y - d + size, hsv(hue, 0.9F, 1.0F - i * 0.12F, 1.0F - i * 0.15F));
            }
        }
    }

    /** Экран выгибается, цвета уезжают в розовый и синий. */
    private static void blobs(float t) {
        float power = Math.min(1.0F, (t - 140) / 5.0F);
        screen(64, 36, (x, y) -> {
            float dx = x - 0.5F;
            float dy = y - 0.5F;
            float d = MathHelper.sqrt(dx * dx + dy * dy);
            float zoom = 1.0F + power * (d * d * 1.4F - 0.25F);
            float a = (float) MathHelper.atan2(dy, dx) + power * 0.5F * MathHelper.sin(t * 0.8F) * d;
            return new float[]{0.5F + MathHelper.cos(a) * d * zoom, 0.5F + MathHelper.sin(a) * d * zoom};
        }, (c, r) -> {
            float n = MathHelper.sin(c * 0.17F + t * 0.9F) + MathHelper.sin(r * 0.23F - t * 0.6F)
                    + MathHelper.sin((c + r) * 0.11F + t * 0.4F);
            return n > 0.4F ? 0xFFFF30FF : n < -0.6F ? 0xFF3060FF : 0xFFFFFFFF;
        });
    }

    /** Лучи из центра. */
    private static void burst(float t) {
        for (int i = 1; i <= 7; i++) {
            float zoom = 1.0F - i * 0.07F;
            screen(1, 1, (x, y) -> new float[]{0.5F + (x - 0.5F) * zoom, 0.5F + (y - 0.5F) * zoom},
                    (c, r) -> hsv(t * 0.3F, 0.5F, 1.0F, 0.28F));
        }
        for (int i = 0; i < 160; i++) {
            Random random = new Random(i * 41L + (int) (t * 8));
            float a = random.nextFloat() * MathHelper.TAU;
            float far = w;
            quad(w / 2, h / 2, w / 2, h / 2,
                    w / 2 + MathHelper.cos(a) * far, h / 2 + MathHelper.sin(a) * far,
                    w / 2 + MathHelper.cos(a + 0.03F) * far, h / 2 + MathHelper.sin(a + 0.03F) * far,
                    hsv(random.nextFloat(), 0.9F, 1.0F, 0.55F));
        }
    }

    /** Разноцветные круги и квадраты один в другом. */
    private static void shapes(float t, int count, float since) {
        int last = (int) ((t - since) * 12);
        for (int n = Math.max(0, last - count); n <= last; n++) {
            Random random = new Random(n * 6151L + (long) since);
            float x = random.nextFloat() * w;
            float y = random.nextFloat() * h;
            float size = h * (0.08F + random.nextFloat() * 0.18F);
            boolean circle = random.nextBoolean();
            for (int ring = 0; ring < 5; ring++) {
                float s = size * (1 - ring * 0.19F);
                int color = hsv(random.nextFloat(), 0.9F, 0.5F + random.nextFloat() * 0.5F, 0.85F);
                if (circle) {
                    circle(x, y, s, color);
                } else {
                    rect(x - s, y - s, x + s, y + s, color);
                }
            }
        }
    }

    private static void circle(float x, float y, float radius, int color) {
        for (int i = 0; i < 28; i++) {
            float a = i * MathHelper.TAU / 28;
            float b = (i + 1) * MathHelper.TAU / 28;
            quad(x, y, x, y, x + MathHelper.cos(b) * radius, y + MathHelper.sin(b) * radius,
                    x + MathHelper.cos(a) * radius, y + MathHelper.sin(a) * radius, color);
        }
    }

    /** Цветной «песок» поверх экрана. */
    private static void noise(Random random, float alpha) {
        if (noise == null) {
            NativeImage image = new NativeImage(256, 256, false);
            Random pixels = new Random(1);
            for (int x = 0; x < 256; x++) {
                for (int y = 0; y < 256; y++) {
                    image.setColor(x, y, 0xFF000000 | pixels.nextInt(0x1000000));
                }
            }
            noise = new NativeImageBackedTexture(image);
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, noise.getGlId());
        RenderSystem.setShaderColor(1, 1, 1, 1);
        BufferBuilder buffer = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        int color = hsv(0, 0, 1, alpha);
        float u = random.nextInt(128) / 256.0F;
        float v = random.nextInt(128) / 256.0F;
        buffer.vertex(matrix, 0, 0, 0).texture(u, v).color(color);
        buffer.vertex(matrix, 0, h, 0).texture(u, v + 0.5F).color(color);
        buffer.vertex(matrix, w, h, 0).texture(u + 0.5F, v + 0.5F).color(color);
        buffer.vertex(matrix, w, 0, 0).texture(u + 0.5F, v).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    // ------------------------------------------------------------------ окошки

    private static void windows(DrawContext context, MinecraftClient client, float t) {
        if (t > 3 && t < 11) {
            window(context, client, w * 0.08F, h * 0.18F, w * 0.74F, h * 0.8F, "xcf.txt",
                    "Ты запустил XCF.", "Выйти: /xcf stop");
        } else if ((t > 12 && t < 14) || (t > 27 && t < 29)) {
            window(context, client, w * 0.35F, h * 0.38F, w * 0.65F, h * 0.58F, "XCF", "Продолжить?", "[ Да ]  [ Да ]");
        } else if (t > 234 && t < 247) {
            window(context, client, w * 0.08F, h * 0.15F, w * 0.6F, h * 0.75F, "Мой компьютер", "Documents", "");
            if (t > 243) {
                window(context, client, w * 0.3F, h * 0.45F, w * 0.8F, h * 0.65F, "Ошибка", "xcf.exe: ошибка", "[ OK ]");
            }
        } else if ((t > 252 && t < 260) || (t > 261 && t < 266)) {
            window(context, client, w * 0.32F, h * 0.36F, w * 0.68F, h * 0.62F, "XCF",
                    t < 258 ? "Выход из системы..." : "Завершение работы...", "Подождите");
        }
    }

    private static void window(DrawContext context, MinecraftClient client, float x0, float y0, float x1, float y1,
                               String title, String first, String second) {
        context.fill((int) x0, (int) y0, (int) x1, (int) y1, 0xFFF0F0F0);
        context.fill((int) x0, (int) y0, (int) x1, (int) y0 + 14, 0xFF3A6EA5);
        context.drawText(client.textRenderer, title, (int) x0 + 4, (int) y0 + 3, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, first, (int) x0 + 6, (int) y0 + 22, 0xFF101010, false);
        context.drawText(client.textRenderer, second, (int) x0 + 6, (int) y0 + 34, 0xFF101010, false);
        context.draw();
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
