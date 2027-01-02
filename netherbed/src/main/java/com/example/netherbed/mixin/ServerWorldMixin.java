package com.example.netherbed.mixin;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    // время хранится в обычном мире: переводим его на утро там
    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/world/ServerWorld;setTimeOfDay(J)V"))
    private void netherbed$morning(ServerWorld world, long time) {
        if (world.getRegistryKey() == World.NETHER) {
            world.getServer().getOverworld().setTimeOfDay(time);
        } else {
            world.setTimeOfDay(time);
        }
    }
}
