package com.example.f3f4.mixin;

import com.example.f3f4.Switcher;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void f3f4$render(float tickDelta, CallbackInfo ci) {
        Switcher.frame(MinecraftClient.getInstance());
    }

    // Только для проверки на сервере сборки
    @Inject(method = "<init>", at = @At("TAIL"))
    private void f3f4$smoke(CallbackInfo ci) {
        if (Boolean.getBoolean("f3f4.smoke")) {
            System.out.println("SMOKE OK");
            System.exit(0);
        }
    }
}
