package com.example.newyear;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class NewYearClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(NewYearMod.TREE_ENTITY, TreeRenderer::new);

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("newyear.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
