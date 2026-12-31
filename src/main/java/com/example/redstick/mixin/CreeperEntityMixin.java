package com.example.redstick.mixin;

import com.example.redstick.RedStickMod;
import net.minecraft.entity.mob.CreeperEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreeperEntity.class)
public class CreeperEntityMixin {
    // Крипер после клинка или monoxide.exe не может взорваться
    @Inject(method = "explode", at = @At("HEAD"), cancellable = true)
    private void redstick$noExplosion(CallbackInfo ci) {
        if (((CreeperEntity) (Object) this).getCommandTags().contains(RedStickMod.DEFUSED)) {
            ci.cancel();
        }
    }

    // И не надувается
    @Inject(method = "tick", at = @At("HEAD"))
    private void redstick$noSwelling(CallbackInfo ci) {
        CreeperEntity creeper = (CreeperEntity) (Object) this;
        if (!creeper.getWorld().isClient && creeper.getCommandTags().contains(RedStickMod.DEFUSED)) {
            creeper.setFuseSpeed(-1);
        }
    }
}
