package com.example.redstick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.Perspective;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class RedStickClient implements ClientModInitializer {
    private Perspective before;

    @Override
    public void onInitializeClient() {
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories
                .register(Chalk.MARK_ENTITY, ChalkMarkRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(RedStickMod.CEILING_TORCH, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(RedStickMod.CEILING_SOUL_TORCH, RenderLayer.getCutout());

        // Клавиша Z: плюнуть (можно поменять в настройках управления)
        net.minecraft.client.option.KeyBinding spitKey = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
                .registerKeyBinding(new net.minecraft.client.option.KeyBinding("key.redstick.spit",
                        org.lwjgl.glfw.GLFW.GLFW_KEY_Z, "category.redstick"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (spitKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(new SpitPayload());
                }
            }
        });

        net.minecraft.client.render.block.entity.BlockEntityRendererFactories
                .register(RedStickMod.AIR_FRYER_ENTITY, AirFryerRenderer::new);

        EntityRendererRegistry.register(RedStickMod.BOUNCY_ARROW_ENTITY, BouncyArrowRenderer::new);

        BlockRenderLayerMap.INSTANCE.putBlock(RedStickMod.NIGHT_LIGHT, RenderLayer.getTranslucent());

        EntityRendererRegistry.register(RedStickMod.BOOMERANG_ENTITY, BoomerangRenderer::new);

        // Кнопка "/" с киркой-бумерангом в руке бросает её (чат не открывается)
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null
                    || !client.player.getMainHandStack().isOf(RedStickMod.BOOMERANG)) {
                return;
            }
            boolean pressed = false;
            while (client.options.commandKey.wasPressed()) {
                pressed = true;
            }
            if (pressed) {
                ClientPlayNetworking.send(new ThrowPayload());
            }
        });

        // Во время раггдола показываем персонажа со стороны
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean ragdoll = client.player instanceof Ragdoll r && r.redstick$getRagdoll() > 0;
            if (ragdoll && before == null) {
                before = client.options.getPerspective();
                client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            } else if (!ragdoll && before != null) {
                client.options.setPerspective(before);
                before = null;
            }
        });

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("redstick.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }
}
