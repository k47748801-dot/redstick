package com.example.clearview;

import net.fabricmc.api.ClientModInitializer;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class ClearViewClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("clearview.smoke")) {
            Thread thread = new Thread(() -> {
                var client = net.minecraft.client.MinecraftClient.getInstance();
                while (client.getOverlay() != null || client.currentScreen == null) {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                client.execute(() -> {
                    MixinEnvironment.getCurrentEnvironment().audit();
                    System.out.println("SMOKE OK");
                    client.scheduleStop();
                });
            });
            thread.setDaemon(true);
            thread.start();
        }
    }
}
