package com.example.yescola;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

public class ColaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("yescola.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
