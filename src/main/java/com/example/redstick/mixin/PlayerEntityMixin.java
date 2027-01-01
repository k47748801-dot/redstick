package com.example.redstick.mixin;

import com.example.redstick.Ragdoll;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity implements Ragdoll {
    @Unique
    private static final TrackedData<Integer> REDSTICK_RAGDOLL =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    @Unique
    private static final TrackedData<Boolean> REDSTICK_SOOTY =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    @Unique
    private static final TrackedData<Boolean> REDSTICK_SCRATCH =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public boolean redstick$isScratching() { return dataTracker.get(REDSTICK_SCRATCH); }
    public void redstick$setScratching(boolean scratching) { dataTracker.set(REDSTICK_SCRATCH, scratching); }

    @Unique
    private static final TrackedData<Integer> REDSTICK_LIE =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    @Unique
    private net.minecraft.util.math.Vec3d redstick$lieSpot;
    @Unique
    private boolean redstick$sneakReleased;

    public int redstick$getLie() { return dataTracker.get(REDSTICK_LIE); }

    public void redstick$setLie(int yaw) {
        dataTracker.set(REDSTICK_LIE, yaw);
        redstick$lieSpot = null;
        redstick$sneakReleased = false;
    }

    protected PlayerEntityMixin(EntityType<? extends LivingEntity> type, World world) {
        super(type, world);
    }

    public int redstick$getRagdoll() { return dataTracker.get(REDSTICK_RAGDOLL); }
    public void redstick$setRagdoll(int ticks) { dataTracker.set(REDSTICK_RAGDOLL, ticks); }
    public boolean redstick$isSooty() { return dataTracker.get(REDSTICK_SOOTY); }
    public void redstick$setSooty(boolean sooty) { dataTracker.set(REDSTICK_SOOTY, sooty); }

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void redstick$init(DataTracker.Builder builder, CallbackInfo ci) {
        builder.add(REDSTICK_RAGDOLL, 0);
        builder.add(REDSTICK_SOOTY, false);
        builder.add(REDSTICK_LIE, -1);
        builder.add(REDSTICK_SCRATCH, false);
    }

    // Пока раггдол, персонаж лежит
    @Inject(method = "updatePose", at = @At("HEAD"), cancellable = true)
    private void redstick$pose(CallbackInfo ci) {
        if (redstick$getRagdoll() > 0) {
            setPose(EntityPose.SWIMMING);
            ci.cancel();
        } else if (redstick$getLie() >= 0) {
            setPose(EntityPose.SLEEPING);
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void redstick$tick(CallbackInfo ci) {
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        if (redstick$isScratching() && age % 6 == 0) {
            world.playSound(null, getX(), getEyeY(), getZ(), com.example.redstick.RedStickMod.SCRATCH_SOUND,
                    net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 0.9F + random.nextFloat() * 0.2F);
        }
        // Встаём: отошёл в сторону, снова нажал Shift или гамак пропал
        if (redstick$getLie() >= 0) {
            if (!isSneaking()) {
                redstick$sneakReleased = true;
            }
            if (redstick$lieSpot == null && age % 5 == 0) {
                redstick$lieSpot = getPos();
            }
            boolean moved = redstick$lieSpot != null
                    && (getX() - redstick$lieSpot.x) * (getX() - redstick$lieSpot.x)
                    + (getZ() - redstick$lieSpot.z) * (getZ() - redstick$lieSpot.z) > 0.16;
            if (moved || (isSneaking() && redstick$sneakReleased) || isSleeping()) {
                redstick$setLie(-1);
            }
        }
        int ticks = redstick$getRagdoll();
        if (ticks > 0) {
            redstick$setRagdoll(ticks - 1);
            fallDistance = 0;
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.4, getZ(), 6, 0.4, 0.3, 0.4, 0.1);
            // Ток немного ранит, но не убивает
            if (ticks % 25 == 0 && getHealth() > 2.0F) {
                damage(getDamageSources().lightningBolt(), 1.0F);
            }
        }
        // Вода смывает копоть
        if (redstick$isSooty() && isTouchingWater()) {
            redstick$setSooty(false);
        }
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void redstick$save(NbtCompound nbt, CallbackInfo ci) {
        nbt.putBoolean("redstickSooty", redstick$isSooty());
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void redstick$load(NbtCompound nbt, CallbackInfo ci) {
        redstick$setSooty(nbt.getBoolean("redstickSooty"));
    }
}
