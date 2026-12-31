package com.example.redstick;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FlyingItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BoomerangEntity extends Entity implements FlyingItemEntity {
    private static final TrackedData<ItemStack> STACK =
            DataTracker.registerData(BoomerangEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);

    private final Set<Integer> hit = new HashSet<>();
    private UUID owner;
    private int slot = -1;
    private int life;
    private boolean returning;

    public BoomerangEntity(EntityType<? extends BoomerangEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public static void launch(ServerPlayerEntity player) {
        ItemStack held = player.getMainHandStack();
        if (!held.isOf(RedStickMod.BOOMERANG) || player.isSpectator() || !player.isAlive()) {
            return;
        }
        BoomerangEntity entity = new BoomerangEntity(RedStickMod.BOOMERANG_ENTITY, player.getWorld());
        entity.owner = player.getUuid();
        entity.slot = player.getInventory().selectedSlot;
        entity.dataTracker.set(STACK, held.copy());
        entity.setPosition(player.getX(), player.getEyeY() - 0.2, player.getZ());
        entity.setVelocity(player.getRotationVec(1.0F).multiply(1.1));
        player.getInventory().setStack(entity.slot, ItemStack.EMPTY);
        player.getWorld().spawnEntity(entity);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_TRIDENT_THROW.value(), SoundCategory.PLAYERS, 1.0F, 1.2F);
    }

    @Override
    public ItemStack getStack() {
        return dataTracker.get(STACK);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        life++;
        Entity player = owner == null ? null : world.getPlayerByUuid(owner);
        if (player == null || !player.isAlive() || life > 400) {
            giveUp();
            return;
        }
        Vec3d pos = getPos();
        if (!returning && life > 36) {
            returning = true;
            hit.clear();
        }
        if (returning) {
            Vec3d back = player.getEyePos().add(0, -0.3, 0).subtract(pos);
            if (back.length() < 1.4) {
                comeHome((ServerPlayerEntity) player);
                return;
            }
            setVelocity(back.normalize().multiply(1.2));
        }
        Box path = getBoundingBox().stretch(getVelocity()).expand(0.1);
        cutBlocks(world, (ServerPlayerEntity) player, path);
        setPosition(pos.add(getVelocity()));
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, getBoundingBox().expand(0.4),
                e -> e != player && e.isAlive())) {
            if (hit.add(target.getId())) {
                target.damage(world.getDamageSources().playerAttack((ServerPlayerEntity) player), 7.0F);
            }
        }
    }

    // Срубает блоки на пути. Бедрок, обсидиан и сундуки не трогает
    private void cutBlocks(ServerWorld world, ServerPlayerEntity player, Box area) {
        if (!player.canModifyBlocks()) {
            return;
        }
        for (BlockPos p : BlockPos.iterate(
                MathHelper.floor(area.minX), MathHelper.floor(area.minY), MathHelper.floor(area.minZ),
                MathHelper.floor(area.maxX), MathHelper.floor(area.maxY), MathHelper.floor(area.maxZ))) {
            BlockPos pos = p.toImmutable();
            BlockState state = world.getBlockState(pos);
            float hardness = state.getHardness(world, pos);
            if (state.isAir() || hardness < 0 || hardness >= 50 || state.hasBlockEntity()
                    || !state.getFluidState().isEmpty() || !world.canPlayerModifyAt(player, pos)) {
                continue;
            }
            world.breakBlock(pos, false, player);
            Block.dropStacks(state, world, pos, null, player, getStack());
        }
    }

    private void comeHome(ServerPlayerEntity player) {
        ItemStack stack = getStack().copy();
        if (slot >= 0 && player.getInventory().getStack(slot).isEmpty()) {
            player.getInventory().setStack(slot, stack);
        } else {
            player.getInventory().offerOrDrop(stack);
        }
        discard();
    }

    // Хозяин пропал: бумеранг падает предметом и не теряется
    private void giveUp() {
        dropStack(getStack().copy());
        discard();
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(STACK, ItemStack.EMPTY);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(STACK, ItemStack.fromNbtOrEmpty(getRegistryManager(), nbt.getCompound("Item")));
        if (nbt.containsUuid("Owner")) {
            owner = nbt.getUuid("Owner");
        }
        slot = nbt.getInt("Slot");
        returning = true;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (!getStack().isEmpty()) {
            nbt.put("Item", getStack().encode(getRegistryManager()));
        }
        if (owner != null) {
            nbt.putUuid("Owner", owner);
        }
        nbt.putInt("Slot", slot);
    }
}
