package com.example.netherbed.mixin;

import net.minecraft.block.BedBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    // разрешаем лечь спать в незере
    @Redirect(method = "trySleep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/dimension/DimensionType;natural()Z"))
    private boolean netherbed$canSleep(DimensionType type) {
        World world = ((ServerPlayerEntity) (Object) this).getWorld();
        return world.getRegistryKey() == World.NETHER || type.natural();
    }

    // и возрождаться у кровати в незере
    @Redirect(method = "findRespawnPosition", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BedBlock;isBedWorking(Lnet/minecraft/world/World;)Z"))
    private static boolean netherbed$respawn(World world) {
        return world.getRegistryKey() == World.NETHER || BedBlock.isBedWorking(world);
    }
}
