package com.example.eraser;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class EraserClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EraserMod.ERASED, ErasedRenderer::new);

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("eraser.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
