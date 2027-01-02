package com.example.purgatorium;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

import java.util.Random;

/** Искажение всего экрана под видео Purgatorium: 11 минут 20 секунд. */
public final class Trip {
    public static final float LENGTH = 680.0F;
    private static final SoundEvent SOUND = SoundEvent.of(Identifier.of("purgatorium", "long"));
    private static boolean active;
    private static float elapsed;
    private static long last;
    private static SoundInstance sound;
    private static Framebuffer copy;
    private static ShaderProgram shader;

    // размеры экрана и матрица на время одного кадра
    private static float w;
    private static float h;
    private static Matrix4f matrix;

    private Trip() {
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
        // первые 530 секунд идут со звуком (секунды 70-600 видео), потом картинки без звука (618-768)
        render(context, elapsed < 530 ? elapsed + 70 : elapsed + 88);
    }

    public static void registerShader() {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(
                Identifier.of("purgatorium", "fx"), VertexFormats.POSITION_TEXTURE, program -> shader = program));
    }

    /** Нарисовать искажение для секунды t исходного видео. */
    public static void render(DrawContext context, float t) {
        MinecraftClient client = MinecraftClient.getInstance();
        context.draw();
        capture(client);
        w = context.getScaledWindowWidth();
        h = context.getScaledWindowHeight();
        matrix = context.getMatrices().peek().getPositionMatrix();

        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int mode = mode(t);
        if (mode != 0) {
            background(t, mode);
        }
        if (t >= 255 && t < 298) {
            cube(t);
        }

        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();

        texts(context, client, t);
    }

    /** Какой эффект идёт на этой секунде видео (0 — обычный экран). */
    private static int mode(float t) {
        if (t >= 615) {
            return 10;
        }
        if (t >= 401) {
            return 9;
        }
        if (within(t, 96, 100) || within(t, 104, 111) || within(t, 125, 128)) {
            return 1;
        }
        if (within(t, 135, 137) || within(t, 221, 223) || within(t, 317, 319) || within(t, 355, 358)
                || within(t, 398, 401)) {
            return 11;
        }
        if (within(t, 149, 152)) {
            return 2;
        }
        if (within(t, 165, 168) || within(t, 173, 176)) {
            return 3;
        }
        if (within(t, 231, 239) || within(t, 241, 248) || within(t, 251, 254)) {
            return 4;
        }
        if (within(t, 254, 257) || within(t, 260, 263) || within(t, 266, 269)) {
            return 5;
        }
        if (within(t, 285, 289) || within(t, 293, 304)) {
            return 6;
        }
        if (within(t, 305, 308) || within(t, 311, 314)) {
            return 7;
        }
        if (within(t, 329, 332) || within(t, 344, 347) || within(t, 350, 355) || within(t, 365, 369)
                || within(t, 371, 398)) {
            return 8;
        }
        return 0;
    }

    private static boolean within(float t, float from, float to) {
        return t >= from && t < to;
    }

    // ------------------------------------------------------------------ эффекты

    private static void background(float t, int mode) {
        if (shader == null) {
            return;
        }
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, copy.getColorAttachment());
        shader.getUniformOrDefault("Time").set(t);
        shader.getUniformOrDefault("Mode").set((float) mode);
        BufferBuilder buffer = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        buffer.vertex(matrix, 0, 0, 0).texture(0, 0);
        buffer.vertex(matrix, 0, h, 0).texture(0, 1);
        buffer.vertex(matrix, w, h, 0).texture(1, 1);
        buffer.vertex(matrix, w, 0, 0).texture(1, 0);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static final int[] CUBE_COLORS = {0xE8D020, 0xD02030, 0xE8E8F0};
    private static final int[][] FACES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6},
            {0, 2, 6, 4}, {1, 5, 7, 3}};

    /** Летающий куб с крестами на гранях: жёлтый, красный или белый. */
    private static void cube(float t) {
        int n = (int) ((t - 255) / 3);
        int rgb = CUBE_COLORS[n % CUBE_COLORS.length];
        float size = h * 0.16F;
        float x = size + wrap(0.9F + t * 0.17F) * (w - size * 2);
        float y = size + wrap(0.2F + t * 0.23F) * (h - size * 2);
        float ax = t * 1.1F;
        float ay = t * 0.8F;
        float[][] p = new float[8][3];
        for (int i = 0; i < 8; i++) {
            float px = (i & 1) == 0 ? -1 : 1;
            float py = (i & 2) == 0 ? -1 : 1;
            float pz = (i & 4) == 0 ? -1 : 1;
            float y1 = py * MathHelper.cos(ax) - pz * MathHelper.sin(ax);
            float z1 = py * MathHelper.sin(ax) + pz * MathHelper.cos(ax);
            float x2 = px * MathHelper.cos(ay) + z1 * MathHelper.sin(ay);
            float z2 = z1 * MathHelper.cos(ay) - px * MathHelper.sin(ay);
            float scale = size * 3.5F / (3.5F + z2 * 0.7F) * 0.75F;
            p[i][0] = x + x2 * scale;
            p[i][1] = y + y1 * scale;
            p[i][2] = z2;
        }
        Integer[] order = {0, 1, 2, 3, 4, 5};
        java.util.Arrays.sort(order, (a, b) -> Float.compare(depth(p, b), depth(p, a)));
        BufferBuilder buffer = colored();
        for (int face : order) {
            float[] a = p[FACES[face][0]];
            float[] b = p[FACES[face][1]];
            float[] c = p[FACES[face][2]];
            float[] d = p[FACES[face][3]];
            int dark = shade(rgb, 0.45F + face * 0.05F);
            int light = shade(rgb, 1.0F);
            vertex(buffer, a[0], a[1], dark);
            vertex(buffer, b[0], b[1], dark);
            vertex(buffer, c[0], c[1], dark);
            vertex(buffer, d[0], d[1], dark);
            for (int e = 0; e < 4; e++) {
                line(buffer, p[FACES[face][e]], p[FACES[face][(e + 1) % 4]], size * 0.07F, light);
            }
            line(buffer, a, c, size * 0.07F, light);
            line(buffer, b, d, size * 0.07F, light);
        }
        finish(buffer);
    }

    private static int shade(int rgb, float k) {
        int r = (int) ((rgb >> 16 & 0xFF) * k);
        int g = (int) ((rgb >> 8 & 0xFF) * k);
        int b = (int) ((rgb & 0xFF) * k);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void line(BufferBuilder buffer, float[] a, float[] b, float width, int color) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float length = Math.max(0.001F, MathHelper.sqrt(dx * dx + dy * dy));
        float nx = -dy / length * width / 2;
        float ny = dx / length * width / 2;
        vertex(buffer, a[0] + nx, a[1] + ny, color);
        vertex(buffer, b[0] + nx, b[1] + ny, color);
        vertex(buffer, b[0] - nx, b[1] - ny, color);
        vertex(buffer, a[0] - nx, a[1] - ny, color);
    }

    private static float depth(float[][] p, int face) {
        float sum = 0;
        for (int v : FACES[face]) {
            sum += p[v][2];
        }
        return sum;
    }

    // ------------------------------------------------------------------ надписи

    private static final String[] WORDS = {"Dark forever", "Trapped", "Questioning", "Trapped by Illusions",
            "Limbo", "Purgatorium", "Fleeing reality", "No way out?", "Endless loop", "Made of noise"};

    private static void texts(DrawContext context, MinecraftClient client, float t) {
        if (within(t, 70, 73)) {
            window(context, client, w * 0.2F, h * 0.3F, w * 0.8F, h * 0.65F, "Purgatorium",
                    "Ты запустил Purgatorium.", "Выйти: /Purgatorium stop");
            return;
        }
        int amount = within(t, 159, 178) ? 7 : within(t, 178, 228) ? 2 : within(t, 390, 398) ? 1 : 0;
        Random random = new Random((int) (t / 1.5F) * 7129L);
        random.nextInt();
        for (int i = 0; i < amount; i++) {
            String word = WORDS[random.nextInt(WORDS.length)];
            float x = random.nextFloat() * w * 0.75F;
            float y = random.nextFloat() * h * 0.85F;
            label(context, client, word, x, y, hsv(random.nextFloat(), 0.9F, 0.55F, 0.9F),
                    hsv(random.nextFloat(), 0.6F, 1.0F, 1.0F));
        }
        String title = t < 615 ? null : t < 645 ? "Purgatorium!" : t < 654 ? "Dark forever"
                : t < 681 ? "Colors spin together" : t < 699 ? "Things exist forever" : t < 717 ? "For eternity"
                : t < 735 ? "Endless waves" : t < 762 ? "The vortex of colors" : "Purgatorium!";
        if (title != null) {
            label(context, client, title, w * 0.5F, 2, 0xFF000000, 0xFFFFFFFF);
        }
    }

    private static void label(DrawContext context, MinecraftClient client, String text, float x, float y,
                              int back, int front) {
        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0);
        context.getMatrices().scale(1.5F, 1.5F, 1.0F);
        context.fill(-3, -2, client.textRenderer.getWidth(text) + 3, 10, back);
        context.drawText(client.textRenderer, text, 0, 0, front, false);
        context.getMatrices().pop();
        context.draw();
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

    private static BufferBuilder colored() {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    }

    private static void vertex(BufferBuilder buffer, float x, float y, int color) {
        buffer.vertex(matrix, x, y, 0).color(color);
    }

    private static void finish(BufferBuilder buffer) {
        BuiltBuffer built = buffer.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
    }

    private static void rect(float x0, float y0, float x1, float y1, int color) {
        BufferBuilder buffer = colored();
        vertex(buffer, x0, y0, color);
        vertex(buffer, x0, y1, color);
        vertex(buffer, x1, y1, color);
        vertex(buffer, x1, y0, color);
        finish(buffer);
    }
}
