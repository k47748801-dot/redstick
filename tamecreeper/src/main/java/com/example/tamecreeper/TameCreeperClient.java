package com.example.tamecreeper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class TameCreeperClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(TameCreeperMod.TAMED, TamedCreeperRenderer::new);

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("tamecreeper.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
