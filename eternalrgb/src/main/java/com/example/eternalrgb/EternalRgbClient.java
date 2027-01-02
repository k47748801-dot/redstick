package com.example.eternalrgb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

public class EternalRgbClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("eternalrgb.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
