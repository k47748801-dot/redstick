package com.example.newyear;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class TreeEntity extends Entity {
    /** Сколько тиков наматывать гирлянду (10 секунд). */
    public static final int FULL = 200;

    private static final TrackedData<Integer> WOUND =
            DataTracker.registerData(TreeEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private long lastWind;
    /** Для плавной отрисовки на клиенте. */
    public float shown = -1;
    public float shownAt;

    public TreeEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    public int getWound() {
        return dataTracker.get(WOUND);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(WOUND, 0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(WOUND, nbt.getInt("wound"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("wound", getWound());
    }

    @Override
    public boolean canHit() {
        return !isRemoved();
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return getBoundingBox().expand(1.0);
    }

    /** Держишь ПКМ с гирляндой — она постепенно наматывается. */
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(NewYearMod.GARLAND)) {
            return ActionResult.PASS;
        }
        if (getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        if (getWound() >= FULL) {
            player.sendMessage(Text.translatable("newyear.done"), true);
            return ActionResult.SUCCESS;
        }
        // зажатая кнопка повторяет нажатие раз в 4 тика
        if (getWorld().getTime() - lastWind < 3) {
            return ActionResult.SUCCESS;
        }
        lastWind = getWorld().getTime();
        int wound = Math.min(FULL, getWound() + 4);
        dataTracker.set(WOUND, wound);
        player.sendMessage(Text.translatable("newyear.progress", wound * 100 / FULL), true);
        playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.7F, 0.7F + wound / (float) FULL);
        if (wound >= FULL) {
            playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8F, 1.3F);
            stack.decrementUnlessCreative(1, player);
        }
        return ActionResult.SUCCESS;
    }

    /** Удар ломает ёлку: она выпадает, а намотанная гирлянда тоже. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || isRemoved()
                || !(source.getAttacker() instanceof PlayerEntity player) || !player.canModifyBlocks()) {
            return false;
        }
        if (!getWorld().isClient) {
            if (!player.isCreative()) {
                dropStack(new ItemStack(NewYearMod.TREE));
                if (getWound() >= FULL) {
                    dropStack(new ItemStack(NewYearMod.GARLAND));
                }
            }
            playSound(SoundEvents.BLOCK_GRASS_BREAK, 1.5F, 0.8F);
            discard();
        }
        return true;
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(NewYearMod.TREE);
    }
}
