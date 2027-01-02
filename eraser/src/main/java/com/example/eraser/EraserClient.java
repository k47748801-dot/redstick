package com.example.eraser;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;

public class EraserClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EraserMod.ERASED, ErasedRenderer::new);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) ->
                addOverlay(renderer, helper));

        // Только для проверки на сервере сборки
        if (Boolean.getBoolean("eraser.smoke")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                System.out.println("SMOKE OK");
                client.scheduleStop();
            });
        }
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void addOverlay(
            LivingEntityRenderer<T, M> renderer, LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper) {
        helper.register(new ErasedFeature<>(renderer));
    }
}
