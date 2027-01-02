package com.example.purgatorium;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;

/** Только для проверки на сервере сборки: рисует все эффекты в меню и печатает картинку в журнал. */
final class SmokeShots {
    private static final float[] TIMES = {100, 151, 168, 236, 258, 300, 308, 375, 420, 625, 650, 675, 693, 712, 725, 745};
    private static int frame;

    static void register() {
        BufferedImage sheet = new BufferedImage(4 * 200, 4 * 112, BufferedImage.TYPE_INT_RGB);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) -> {
                    if (client.getOverlay() != null) {
                        return;
                    }
                    // пропускаем первые кадры, пока меню появляется
                    int index = ++frame - 60;
                    if (index < 0 || index > TIMES.length) {
                        return;
                    }
                    if (index < TIMES.length) {
                        Trip.render(context, TIMES[index]);
                        context.draw();
                        try (NativeImage image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
                            for (int x = 0; x < 198; x++) {
                                for (int y = 0; y < 110; y++) {
                                    int c = image.getColor(x * image.getWidth() / 198, y * image.getHeight() / 110);
                                    int rgb = (c & 0xFF) << 16 | (c & 0xFF00) | (c >> 16 & 0xFF);
                                    sheet.setRGB(index % 4 * 200 + x, index / 4 * 112 + y, rgb);
                                }
                            }
                        }
                        return;
                    }
                    try {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        ImageIO.write(sheet, "jpg", bytes);
                        String text = Base64.getEncoder().encodeToString(bytes.toByteArray());
                        for (int i = 0; i < text.length(); i += 4000) {
                            System.out.println("SHOT " + text.substring(i, Math.min(text.length(), i + 4000)));
                        }
                        System.out.println("GL error code " + org.lwjgl.opengl.GL11.glGetError());
                        System.out.println("SMOKE OK");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    client.scheduleStop();
                }));
    }
}
