package com.example.redstick;

import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CushionEntity extends Entity {
    private static final TrackedData<Integer> COLOR =
            DataTracker.registerData(CushionEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public CushionEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    public DyeColor getColor() {
        return DyeColor.byId(dataTracker.get(COLOR));
    }

    public void setColor(DyeColor color) {
        dataTracker.set(COLOR, color.getId());
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(COLOR, 0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        setColor(DyeColor.byId(nbt.getInt("color")));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("color", getColor().getId());
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        BlockState inside = getWorld().getBlockState(getBlockPos());
        if (isInLava() || inside.getBlock() instanceof AbstractFireBlock) {
            discard();
            return;
        }
        if (age % 10 == 0) {
            BlockPos below = BlockPos.ofFloored(getX(), getY() - 0.01, getZ());
            if (getWorld().getBlockState(below).getOutlineShape(getWorld(), below).isEmpty()
                    || inside.shouldSuffocate(getWorld(), getBlockPos()) && getY() - getBlockY() < 0.1) {
                breakCushion(true);
            }
        }
    }

    @Override
    public boolean canHit() {
        return !isRemoved();
    }

    @Override
    public PistonBehavior getPistonBehavior() {
        return PistonBehavior.IGNORE;
    }

    /** ПКМ — сесть. Встать: Shift. */
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.isSneaking() || hasPassengers()) {
            return ActionResult.PASS;
        }
        if (!getWorld().isClient && player.startRiding(this)) {
            playSound(SoundEvents.BLOCK_WOOL_STEP, 1.0F, 0.8F);
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        return new Vec3d(0.0, 0.375, 0.0);
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        return new Vec3d(getX(), getY() + 0.4, getZ());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || isRemoved()) {
            return false;
        }
        boolean creative = false;
        if (source.getAttacker() instanceof PlayerEntity player) {
            if (!player.canModifyBlocks()) {
                return false;
            }
            creative = player.isCreative();
        }
        if (!getWorld().isClient) {
            breakCushion(!creative);
        }
        return true;
    }

    private void breakCushion(boolean drop) {
        if (getWorld() instanceof ServerWorld world) {
            BlockState wool = Registries.BLOCK.get(Identifier.ofVanilla(getColor().getName() + "_wool"))
                    .getDefaultState();
            world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, wool),
                    getX(), getY() + 0.2, getZ(), 20, 0.3, 0.1, 0.3, 0.05);
        }
        playSound(SoundEvents.BLOCK_WOOL_BREAK, 1.0F, 0.9F);
        if (drop) {
            dropStack(new ItemStack(Cushions.item(getColor())));
        }
        discard();
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(Cushions.item(getColor()));
    }
}
