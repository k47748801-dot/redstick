package com.example.eraser;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/** Невидимая метка на блоке: насколько стёрта его текстура. */
public class ErasedEntity extends Entity {
    public static final int FULL = 16;

    private static final TrackedData<Integer> STAGE =
            DataTracker.registerData(ErasedEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private Block block = Blocks.AIR;
    private long lastWipe;

    public ErasedEntity(EntityType<?> type, World world) {
        super(type, world);
        noClip = true;
    }

    public int getStage() {
        return dataTracker.get(STAGE);
    }

    public void setBlock(Block block) {
        this.block = block;
    }

    /** Зажатая кнопка повторяет нажатие раз в 4 тика. */
    public void wipe() {
        if (getStage() >= FULL || getWorld().getTime() - lastWipe < 3) {
            return;
        }
        lastWipe = getWorld().getTime();
        dataTracker.set(STAGE, getStage() + 1);
        playSound(SoundEvents.BLOCK_WET_SPONGE_HIT, 1.0F, 1.2F);
        ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.SPLASH,
                getX(), getY() + 1.05, getZ(), 12, 0.3, 0.05, 0.3, 0.0);
    }

    public void wipeAll() {
        if (getStage() < FULL) {
            dataTracker.set(STAGE, FULL);
            playSound(SoundEvents.BLOCK_WET_SPONGE_HIT, 1.0F, 0.8F);
        }
    }

    @Override
    public void tick() {
        // блок сломали или заменили — стирать больше нечего
        if (!getWorld().isClient && age % 5 == 0 && !getWorld().getBlockState(getBlockPos()).isOf(block)) {
            discard();
        }
    }

    @Override
    public PistonBehavior getPistonBehavior() {
        return PistonBehavior.IGNORE;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(STAGE, 0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(STAGE, nbt.getInt("stage"));
        block = Registries.BLOCK.get(Identifier.of(nbt.getString("block")));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("stage", getStage());
        nbt.putString("block", Registries.BLOCK.getId(block).toString());
    }
}
