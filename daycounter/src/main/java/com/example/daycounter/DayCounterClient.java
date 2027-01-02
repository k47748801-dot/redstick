package com.example.daycounter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Счётчик дней и время суток в левом нижнем углу. */
public class DayCounterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> draw(context));

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("daycounter.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }

    private static void draw(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }
        long total = client.world.getTimeOfDay();
        long day = total / 24000L + 1;
        int t = (int) (total % 24000L);

        String phase;
        int color;
        if (t < 1000 || t >= 23000) {
            phase = "dawn";
            color = 0xFFB86B;
        } else if (t < 12000) {
            phase = "day";
            color = 0xFFE655;
        } else if (t < 13000) {
            phase = "evening";
            color = 0xFF8A4C;
        } else {
            phase = "night";
            color = 0x8FB4FF;
        }
        // тик 0 в игре — это 6 часов утра
        String clock = String.format("%02d:%02d", (t / 1000 + 6) % 24, (t % 1000) * 60 / 1000);

        int y = context.getScaledWindowHeight() - 24;
        context.drawTextWithShadow(client.textRenderer, Text.translatable("daycounter.count", day), 4, y, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer,
                Text.translatable("daycounter." + phase).append(" " + clock), 4, y + 11, color);
    }
}
