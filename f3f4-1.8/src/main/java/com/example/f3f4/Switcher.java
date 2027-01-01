package com.example.f3f4;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.Window;
import org.lwjgl.input.Keyboard;

/** Окно выбора режима игры: держишь F3, нажимаешь F4, отпускаешь F3. */
public final class Switcher {
    private static final String[] NAMES = {
        "Режим выживания", "Творческий режим", "Режим приключения", "Режим наблюдателя"};
    // Порядок как в новых версиях: творческий, выживание, приключение, наблюдатель
    private static final int[] ORDER = {1, 0, 2, 3};

    private static boolean open;
    private static boolean f4Before;
    private static int selected;

    public static void frame(MinecraftClient client) {
        boolean f3 = Keyboard.isKeyDown(Keyboard.KEY_F3);
        boolean f4 = Keyboard.isKeyDown(Keyboard.KEY_F4);
        boolean pressed = f4 && !f4Before;
        f4Before = f4;

        if (client.player == null || client.currentScreen != null) {
            open = false;
            return;
        }
        if (f3 && pressed) {
            if (open) {
                selected = (selected + 1) % ORDER.length;
            } else {
                open = true;
                // Сразу предлагаем другой режим: из творческого в выживание и наоборот
                selected = client.player.abilities.creativeMode ? 1 : 0;
            }
        }
        if (open && !f3) {
            open = false;
            // F3 открывает экран отладки, возвращаем как было
            client.options.debugEnabled = !client.options.debugEnabled;
            client.player.sendChatMessage("/gamemode " + ORDER[selected]);
        }
        if (open) {
            draw(client);
        }
    }

    private static void draw(MinecraftClient client) {
        Window window = new Window(client, client.width, client.height);
        int cx = window.getWidth() / 2;
        int cy = window.getHeight() / 2;

        DrawableHelper.fill(cx - 66, cy - 44, cx + 66, cy + 30, 0xD0101018);
        center(client, NAMES[ORDER[selected]], cx, cy - 38, 0xFFFFFF);

        for (int i = 0; i < ORDER.length; i++) {
            int x = cx - 60 + i * 31;
            int y = cy - 24;
            DrawableHelper.fill(x, y, x + 27, y + 27, i == selected ? 0xFFFFFFFF : 0xFF555560);
            DrawableHelper.fill(x + 1, y + 1, x + 26, y + 26, 0xFF202028);
            icon(ORDER[i], x + 5, y + 5);
        }
        center(client, "[F4] Далее", cx, cy + 14, 0x55FFFF);
    }

    private static void center(MinecraftClient client, String text, int x, int y, int color) {
        client.textRenderer.drawWithShadow(text, x - client.textRenderer.getStringWidth(text) / 2, y, color);
    }

    // Простые пиксельные значки 8x8, каждый пиксель 2x2
    private static void icon(int mode, int x, int y) {
        String[][] icons = {
            {"......WW", ".....WWW", "....WWW.", "B..WWW..", ".BWWW...", "..BW....", ".NNBB...", "NN......"},
            {"GGGGGGGG", "GGGGGGGG", "GNGNNGNG", "NNNNNNNN", "NBNNNBNN", "NNNNNNNN", "NNNBNNNB", "NNNNNNNN"},
            {"YYYYYYYY", "YBBYYGGY", "YBBYGGGY", "YYYYYYYY", "YYRYYBBY", "YRYRYBBY", "YYRYYYYY", "YYYYYYYY"},
            {"........", "..WWWW..", ".WWGGWW.", "WWGNNGWW", "WWGNNGWW", ".WWGGWW.", "..WWWW..", "........"}};
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int color;
                switch (icons[mode][row].charAt(col)) {
                    case 'W': color = 0xFFE8E8F0; break;
                    case 'B': color = 0xFF6B4A2A; break;
                    case 'N': color = 0xFF3A2A1C; break;
                    case 'G': color = 0xFF4CAF3C; break;
                    case 'Y': color = 0xFFD8C690; break;
                    case 'R': color = 0xFFC0302C; break;
                    default: continue;
                }
                DrawableHelper.fill(x + col * 2, y + row * 2, x + col * 2 + 2, y + row * 2 + 2, color);
            }
        }
    }
}
