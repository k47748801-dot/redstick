package com.example.woolsigns;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.WoodType;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.Identifier;

public class WoolSignsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Только для проверки на сервере сборки: все текстуры табличек должны найтись
        if (Boolean.getBoolean("woolsigns.smoke")) {
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                // ждём конца загрузки ресурсов
                if (client.getOverlay() != null || client.currentScreen == null) {
                    return;
                }
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                int found = 0;
                for (WoodType type : WoolSigns.TYPES) {
                    SpriteIdentifier id = TexturedRenderLayers.getSignTextureId(type);
                    Identifier loaded = client.getSpriteAtlas(id.getAtlasId()).apply(id.getTextureId())
                            .getContents().getId();
                    if (loaded.equals(id.getTextureId()) && id.getTextureId().getNamespace().equals("woolsigns")) {
                        found++;
                    } else {
                        System.out.println("BAD SIGN TEXTURE " + id.getTextureId() + " -> " + loaded);
                    }
                }
                if (found == 16) {
                    System.out.println("SMOKE OK");
                }
                client.scheduleStop();
            });
        }
    }
}
