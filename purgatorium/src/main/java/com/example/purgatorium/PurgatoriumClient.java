package com.example.purgatorium;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.text.Text;

public class PurgatoriumClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> {
            command(dispatcher, "Purgatorium");
            command(dispatcher, "purgatorium");
        });
        Trip.registerShader();
        HudRenderCallback.EVENT.register((context, tickCounter) -> Trip.frame(context));
        // вышел из мира — всё прекращается
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (Trip.isActive() && client.world == null) {
                Trip.stop();
            }
        });

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("purgatorium.smoke")) {
            SmokeShots.register();
        }
    }

    private static void command(CommandDispatcher<FabricClientCommandSource> dispatcher, String name) {
        dispatcher.register(ClientCommandManager.literal(name)
                .executes(context -> {
                    Trip.start();
                    context.getSource().sendFeedback(Text.translatable("purgatorium.start"));
                    return 1;
                })
                .then(ClientCommandManager.literal("stop").executes(context -> {
                    Trip.stop();
                    context.getSource().sendFeedback(Text.translatable("purgatorium.stop"));
                    return 1;
                })));
    }
}
