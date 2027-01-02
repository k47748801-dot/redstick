package com.example.netherbed.mixin;

import net.minecraft.block.BedBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BedBlock.class)
public abstract class BedBlockMixin {
    // в незере кровать не взрывается
    @Redirect(method = "onUse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BedBlock;isBedWorking(Lnet/minecraft/world/World;)Z"))
    private boolean netherbed$noBoom(World world) {
        return world.getRegistryKey() == World.NETHER || BedBlock.isBedWorking(world);
    }
}
