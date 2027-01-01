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
    private Perspective beforeScratch;
    private boolean scratching;

    @Override
    public void onInitializeClient() {
        // Держишь L — персонаж чешет затылок (вид сзади, чтобы было видно)
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                scratching = false;
                beforeScratch = null;
                return;
            }
            boolean hold = client.currentScreen == null && net.minecraft.client.util.InputUtil.isKeyPressed(
                    client.getWindow().getHandle(), org.lwjgl.glfw.GLFW.GLFW_KEY_L);
            // L в игре открывает достижения — пока чешемся, не даём им открыться
            if (client.currentScreen == null
                    && client.options.advancementsKey.matchesKey(org.lwjgl.glfw.GLFW.GLFW_KEY_L, 0)) {
                while (client.options.advancementsKey.wasPressed()) {
                    // просто забираем нажатие
                }
            }
            if (hold == scratching) {
                return;
            }
            scratching = hold;
            ClientPlayNetworking.send(new ScratchPayload(hold));
            if (hold && client.options.getPerspective() == Perspective.FIRST_PERSON) {
                beforeScratch = Perspective.FIRST_PERSON;
                client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            } else if (!hold && beforeScratch != null) {
                client.options.setPerspective(beforeScratch);
                beforeScratch = null;
            }
        });

        net.minecraft.client.render.block.entity.BlockEntityRendererFactories
                .register(Chalk.MARK_ENTITY, ChalkMarkRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(Sparklers.UNLIT_TORCH, RenderLayer.getCutout());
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

        EntityRendererRegistry.register(Cushions.ENTITY, CushionRenderer::new);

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
