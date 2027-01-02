package com.example.flv;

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

/** Искажение всего экрана под видео FLV: 3 минуты 54 секунды. */
public final class Trip {
    public static final float LENGTH = 234.0F;
    private static final SoundEvent SOUND = SoundEvent.of(Identifier.of("flv", "long"));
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
        render(context, elapsed);
    }

    public static void registerShader() {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(
                Identifier.of("flv", "fx"), VertexFormats.POSITION_TEXTURE, program -> shader = program));
    }

    /** Нарисовать искажение для секунды t видео. */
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

        int mode = t < 14 ? 0 : t < 44 ? 1 : t < 75 ? 2 : t < 105 ? 3 : t < 135 ? 4 : t < 165 ? 5
                : t < 170 ? 6 : t < 195 ? 6 : t < 197 ? 0 : t < 225 ? 7 : 0;
        if (mode != 0) {
            background(t, mode);
        }

        if (t >= 44 && t < 75) {
            bouncing(t, 44, 1 + (int) Math.min(3, (t - 44) / 6), 0, 0);
        } else if (t >= 75 && t < 105) {
            bouncing(t, 75, 1, (int) Math.min(45, (t - 75) * 8), 0.07F);
        } else if (t >= 105 && t < 135) {
            ghosts(t);
            bouncing(t, 105, 1, 0, 0);
        } else if (t >= 135 && t < 165) {
            if (t > 138) {
                swarm(t);
                chevrons(t);
            }
            bouncing(t, 135, 3, 0, 0);
        } else if (t >= 165 && t < 195) {
            bouncing(t, 165, 1, 6, 0.05F);
        } else if (t >= 197 && t < 225) {
            bouncing(t, 197, 1, (int) Math.min(30, (t - 197) * 5), 0.08F);
        } else if (t >= 228) {
            rect(0, 0, w, h, 0xFF000000);
        }

        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();

        windows(context, client, t);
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

    private static final int[] PALETTE = {0xB8B8C8, 0x8C8CA0, 0xDCDCE6, 0x3040D0, 0xC83048, 0x30A060,
            0x9050C0, 0xB0A060, 0x50A0D0, 0x707080};
    private static final int[][] FACES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6},
            {0, 2, 6, 4}, {1, 5, 7, 3}};

    /** Кубы из разноцветных рамок, летают и отскакивают; trail — длина шлейфа. */
    private static void bouncing(float t, float since, int count, int trail, float gap) {
        BufferBuilder buffer = colored();
        for (int k = 0; k < count; k++) {
            Random random = new Random((long) since * 101 + k * 7717L);
            random.nextInt();
            float px = random.nextFloat() * 2;
            float py = random.nextFloat() * 2;
            float size = h * 0.11F;
            for (int i = trail; i >= 0; i--) {
                float time = t - i * gap;
                float x = size + wrap(px + time * (0.11F + k * 0.013F)) * (w - size * 2);
                float y = size + wrap(py + time * (0.19F - k * 0.017F)) * (h - size * 2);
                cube(buffer, x, y, size, time * 0.9F + k, time * 0.6F + k * 2, k, 1.0F);
            }
        }
        finish(buffer);
    }

    /** Бледные отпечатки кубов, остаются на месте. */
    private static void ghosts(float t) {
        BufferBuilder buffer = colored();
        int last = (int) ((t - 105) * 1.2F);
        for (int n = Math.max(0, last - 14); n <= last; n++) {
            Random random = new Random(n * 5309L);
            random.nextInt();
            cube(buffer, random.nextFloat() * w, random.nextFloat() * h, h * 0.13F,
                    random.nextFloat() * 6, random.nextFloat() * 6, n, 0.28F);
        }
        finish(buffer);
    }

    /** Весь экран в маленьких кубиках. */
    private static void swarm(float t) {
        BufferBuilder buffer = colored();
        int count = (int) Math.min(260, (t - 138) * 35);
        int step = (int) (t * 3);
        for (int i = 0; i < count; i++) {
            Random random = new Random(i * 911L + (i + step) / 7 * 17L);
            random.nextInt();
            cube(buffer, random.nextFloat() * w, random.nextFloat() * h, h * (0.025F + random.nextFloat() * 0.035F),
                    random.nextFloat() * 6, random.nextFloat() * 6, i, 0.95F);
        }
        finish(buffer);
    }

    private static void cube(BufferBuilder buffer, float cx, float cy, float size, float ax, float ay,
                             int seed, float alpha) {
        float[][] p = new float[8][3];
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? -1 : 1;
            float y = (i & 2) == 0 ? -1 : 1;
            float z = (i & 4) == 0 ? -1 : 1;
            float y1 = y * MathHelper.cos(ax) - z * MathHelper.sin(ax);
            float z1 = y * MathHelper.sin(ax) + z * MathHelper.cos(ax);
            float x2 = x * MathHelper.cos(ay) + z1 * MathHelper.sin(ay);
            float z2 = z1 * MathHelper.cos(ay) - x * MathHelper.sin(ay);
            float scale = size * 3.5F / (3.5F + z2 * 0.7F) * 0.75F;
            p[i][0] = cx + x2 * scale;
            p[i][1] = cy + y1 * scale;
            p[i][2] = z2;
        }
        Integer[] order = {0, 1, 2, 3, 4, 5};
        java.util.Arrays.sort(order, (a, b) -> Float.compare(depth(p, b), depth(p, a)));
        for (int face : order) {
            float mx = 0;
            float my = 0;
            for (int v : FACES[face]) {
                mx += p[v][0] / 4;
                my += p[v][1] / 4;
            }
            // рамки одна в другой, середина пустая
            for (int ring = 0; ring < 4; ring++) {
                float outer = 1.0F - ring * 0.14F;
                float inner = outer - 0.11F;
                int color = ((int) (alpha * 235) << 24) | PALETTE[Math.floorMod(seed * 7 + face * 3 + ring * 5, PALETTE.length)];
                for (int e = 0; e < 4; e++) {
                    float[] a = p[FACES[face][e]];
                    float[] b = p[FACES[face][(e + 1) % 4]];
                    vertex(buffer, mx + (a[0] - mx) * outer, my + (a[1] - my) * outer, color);
                    vertex(buffer, mx + (b[0] - mx) * outer, my + (b[1] - my) * outer, color);
                    vertex(buffer, mx + (b[0] - mx) * inner, my + (b[1] - my) * inner, color);
                    vertex(buffer, mx + (a[0] - mx) * inner, my + (a[1] - my) * inner, color);
                }
            }
        }
    }

    private static float depth(float[][] p, int face) {
        float sum = 0;
        for (int v : FACES[face]) {
            sum += p[v][2];
        }
        return sum;
    }

    /** Цветные уголки-стрелки. */
    private static void chevrons(float t) {
        BufferBuilder buffer = colored();
        int step = (int) (t * 2);
        for (int i = 0; i < 7; i++) {
            Random random = new Random(step * 31L + i * 1009L);
            random.nextInt();
            float x = random.nextFloat() * w;
            float y = random.nextFloat() * h;
            float len = h * 0.12F;
            float th = len * 0.4F;
            float dir = random.nextBoolean() ? 1 : -1;
            int color = hsv(random.nextFloat(), 0.9F, 1.0F, 1.0F);
            vertex(buffer, x, y, color);
            vertex(buffer, x + len, y - len, color);
            vertex(buffer, x + len, y - len + th, color);
            vertex(buffer, x, y + th, color);
            vertex(buffer, x + len, y - len, color);
            vertex(buffer, x + len * 2, y + (dir > 0 ? 0 : -len * 2), color);
            vertex(buffer, x + len * 2, y + (dir > 0 ? 0 : -len * 2) + th, color);
            vertex(buffer, x + len, y - len + th, color);
        }
        finish(buffer);
    }

    // ------------------------------------------------------------------ окошки

    private static void windows(DrawContext context, MinecraftClient client, float t) {
        if (t > 2 && t < 9) {
            window(context, client, w * 0.08F, h * 0.2F, w * 0.92F, h * 0.9F, "flv.txt",
                    "Ты запустил FLV.", "Выйти: /flv stop");
        } else if (t > 11 && t < 14) {
            window(context, client, w * 0.37F, h * 0.45F, w * 0.63F, h * 0.65F, "FLV", "Продолжить?", "[ Да ]  [ Да ]");
        } else if (t >= 228) {
            // синий экран, как в конце видео
            context.fill((int) (w * 0.33F), (int) (h * 0.22F), (int) (w * 0.67F), (int) (h * 0.78F), 0xFF000090);
            String[] lines = {"FLV", "", "A problem has been", "detected... (шутка)", "", "*** STOP: 0x00000FLV",
                    "Игра в порядке :)"};
            for (int i = 0; i < lines.length; i++) {
                context.drawText(client.textRenderer, lines[i], (int) (w * 0.33F) + 5,
                        (int) (h * 0.22F) + 6 + i * 11, 0xFFE0E0E0, false);
            }
            context.draw();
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
