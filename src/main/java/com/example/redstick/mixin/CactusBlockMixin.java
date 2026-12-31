package com.example.redstick.mixin;

import com.example.redstick.RedStickMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.CactusBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CactusBlock.class)
public class CactusBlockMixin {
    // Телефон ломает кактус, а не наоборот
    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    private void redstick$breakCactus(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (entity instanceof ItemEntity item && item.getStack().isOf(RedStickMod.PHONE)) {
            if (!world.isClient) {
                world.breakBlock(pos, true);
            }
            ci.cancel();
        }
    }
}
