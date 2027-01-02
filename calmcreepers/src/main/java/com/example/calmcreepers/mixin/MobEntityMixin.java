package com.example.calmcreepers.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Днём крипер нападает только на того, кто его ударил. */
@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    private static final String ANGRY = "calmcreepers_angry";

    @ModifyVariable(method = "setTarget", at = @At("HEAD"), argsOnly = true)
    private LivingEntity calmcreepers$filter(LivingEntity target) {
        if (!((Object) this instanceof CreeperEntity creeper) || creeper.getWorld().isClient
                || !(target instanceof PlayerEntity) || !creeper.getWorld().isDay()) {
            return target;
        }
        if (creeper.getAttacker() == target) {
            creeper.addCommandTag(ANGRY);
        }
        return creeper.getCommandTags().contains(ANGRY) ? target : null;
    }

    // игрок убежал или умер — крипер успокаивается
    @Inject(method = "tick", at = @At("TAIL"))
    private void calmcreepers$calmDown(CallbackInfo ci) {
        if ((Object) this instanceof CreeperEntity creeper && !creeper.getWorld().isClient
                && creeper.age % 20 == 0 && creeper.getTarget() == null && creeper.getAttacker() == null) {
            creeper.removeCommandTag(ANGRY);
        }
    }
}
