package com.example.woolstairs;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

public class SitClient implements ClientModInitializer {
    /** Сиденье невидимое. */
    private static class SeatRenderer extends EntityRenderer<SeatEntity> {
        SeatRenderer(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(SeatEntity entity) {
            return Identifier.ofVanilla("textures/misc/white.png");
        }
    }

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(SitMod.SEAT, SeatRenderer::new);

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("woolstairs.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
