package com.example.redstick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.Perspective;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class RedStickClient implements ClientModInitializer {
    private Perspective before;

    @Override
    public void onInitializeClient() {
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
