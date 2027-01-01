package com.example.redstick;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class LitSparklerItem extends Item {
    public LitSparklerItem(Settings settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(world instanceof ServerWorld server) || !(entity instanceof LivingEntity holder)) {
            return;
        }
        boolean main = holder.getMainHandStack() == stack;
        boolean off = holder.getOffHandStack() == stack;
        int burnt = stack.getDamage() + 1;
        if (burnt >= stack.getMaxDamage() || holder.isSubmergedInWater()) {
            server.spawnParticles(ParticleTypes.SMOKE, holder.getX(), holder.getY() + 1.1, holder.getZ(),
                    8, 0.2, 0.2, 0.2, 0.01);
            world.playSound(null, holder.getBlockPos(), SoundEvents.BLOCK_FIRE_EXTINGUISH,
                    SoundCategory.PLAYERS, 0.4F, 1.8F);
            stack.decrement(1);
            return;
        }
        stack.setDamage(burnt);
        if (!main && !off) {
            return;
        }
        // кончик палочки: чуть впереди и сбоку от руки
        Hand hand = main ? Hand.MAIN_HAND : Hand.OFF_HAND;
        boolean rightSide = (holder.getMainArm() == Arm.RIGHT) == (hand == Hand.MAIN_HAND);
        Vec3d look = holder.getRotationVec(1.0F);
        double yaw = Math.toRadians(holder.getYaw());
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d tip = holder.getEyePos().add(look.multiply(0.8))
                .add(right.multiply(rightSide ? 0.4 : -0.4)).add(0, -0.2, 0);
        server.spawnParticles(ParticleTypes.FIREWORK, tip.x, tip.y, tip.z, 1, 0.01, 0.01, 0.01, 0.05);
        server.spawnParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 3, 0.04, 0.04, 0.04, 0.3);
        if (burnt % 7 == 0) {
            world.playSound(null, holder.getBlockPos(), SoundEvents.BLOCK_CAMPFIRE_CRACKLE,
                    SoundCategory.PLAYERS, 1.0F, 1.8F);
        }
    }

    // чтобы предмет не «дёргался» в руке, пока догорает
    @Override
    public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }
}
