package com.example.flv;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.text.Text;

public class FlvClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> dispatcher.register(
                ClientCommandManager.literal("flv")
                        .executes(context -> {
                            Trip.start();
                            context.getSource().sendFeedback(Text.translatable("flv.start"));
                            return 1;
                        })
                        .then(ClientCommandManager.literal("stop").executes(context -> {
                            Trip.stop();
                            context.getSource().sendFeedback(Text.translatable("flv.stop"));
                            return 1;
                        }))));
        Trip.registerShader();
        HudRenderCallback.EVENT.register((context, tickCounter) -> Trip.frame(context));
        // вышел из мира — всё прекращается
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (Trip.isActive() && client.world == null) {
                Trip.stop();
            }
        });

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("flv.smoke")) {
            SmokeShots.register();
        }
    }
}
