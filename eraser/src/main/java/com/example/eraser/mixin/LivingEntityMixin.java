package com.example.eraser.mixin;

import com.example.eraser.Erasable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements Erasable {
    @Unique
    private static final TrackedData<Integer> ERASER_STAGE =
            DataTracker.registerData(LivingEntity.class, TrackedDataHandlerRegistry.INTEGER);
    @Unique
    private long eraser$lastWipe;

    private LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    public int eraser$getStage() { return dataTracker.get(ERASER_STAGE); }

    public void eraser$setStage(int stage) { dataTracker.set(ERASER_STAGE, stage); }

    public boolean eraser$wipe() {
        if (eraser$getStage() >= 16 || getWorld().getTime() - eraser$lastWipe < 3) {
            return false;
        }
        eraser$lastWipe = getWorld().getTime();
        eraser$setStage(eraser$getStage() + 1);
        return true;
    }

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void eraser$init(DataTracker.Builder builder, CallbackInfo ci) {
        builder.add(ERASER_STAGE, 0);
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void eraser$save(NbtCompound nbt, CallbackInfo ci) {
        nbt.putInt("eraserStage", eraser$getStage());
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void eraser$load(NbtCompound nbt, CallbackInfo ci) {
        eraser$setStage(nbt.getInt("eraserStage"));
    }
}
