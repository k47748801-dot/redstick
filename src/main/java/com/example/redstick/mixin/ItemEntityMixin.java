package com.example.redstick.mixin;

import com.example.redstick.RedStickMod;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    // Выброшенный телефон нельзя уничтожить
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void redstick$invulnerable(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (((ItemEntity) (Object) this).getStack().isOf(RedStickMod.PHONE)) {
            cir.setReturnValue(false);
        }
    }

    // Не исчезает со временем и не пропадает в пустоте
    @Inject(method = "tick", at = @At("HEAD"))
    private void redstick$survive(CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (self.getWorld().isClient || !self.getStack().isOf(RedStickMod.PHONE)) {
            return;
        }
        self.setNeverDespawn();
        int bottom = self.getWorld().getBottomY();
        if (self.getY() < bottom - 16) {
            self.setNoGravity(true);
            self.setVelocity(Vec3d.ZERO);
            self.requestTeleport(self.getX(), bottom + 5, self.getZ());
        }
    }
}
