package com.example.tamecreeper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.UUID;

/** Ручной крипер: не взрывается, а дерётся руками. */
public class TamedCreeperEntity extends CreeperEntity {
    private UUID owner;
    private boolean sitting;
    private boolean leftNext;

    public TamedCreeperEntity(EntityType<? extends CreeperEntity> type, World world) {
        super(type, world);
        setPersistent();
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    private PlayerEntity owner() {
        return owner == null ? null : getWorld().getPlayerByUuid(owner);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new SwimGoal(this));
        goalSelector.add(3, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.add(5, new FollowGoal());
        goalSelector.add(6, new WanderAroundFarGoal(this, 0.8) {
            @Override
            public boolean canStart() {
                return !sitting && super.canStart();
            }
        });
        goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.add(8, new LookAroundGoal(this));
        targetSelector.add(1, new ProtectGoal());
    }

    private boolean mayAttack(LivingEntity other) {
        if (other == null || other == this || !other.isAlive() || other instanceof ArmorStandEntity
                || other.getUuid().equals(owner)) {
            return false;
        }
        if (other instanceof TamedCreeperEntity friend && owner != null && owner.equals(friend.owner)) {
            return false;
        }
        if (other instanceof TameableEntity pet && owner != null && owner.equals(pet.getOwnerUuid())) {
            return false;
        }
        return !(other instanceof PlayerEntity player && (player.isCreative() || player.isSpectator()));
    }

    /** Кто напал на хозяина, на кого напал хозяин или кто ударил самого крипера. */
    private class ProtectGoal extends Goal {
        private LivingEntity next;
        private int seenHurt;
        private int seenHit;

        ProtectGoal() {
            setControls(EnumSet.of(Control.TARGET));
        }

        @Override
        public boolean canStart() {
            next = null;
            PlayerEntity player = owner();
            if (player != null) {
                if (player.getLastAttackedTime() != seenHurt && mayAttack(player.getAttacker())) {
                    seenHurt = player.getLastAttackedTime();
                    next = player.getAttacker();
                } else if (player.getLastAttackTime() != seenHit && mayAttack(player.getAttacking())) {
                    seenHit = player.getLastAttackTime();
                    next = player.getAttacking();
                }
            }
            if (next == null && getTarget() == null && mayAttack(getAttacker())) {
                next = getAttacker();
            }
            return next != null;
        }

        @Override
        public void start() {
            sitting = false;
            setTarget(next);
        }

        @Override
        public boolean shouldContinue() {
            return false;
        }
    }

    private class FollowGoal extends Goal {
        FollowGoal() {
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            PlayerEntity player = owner();
            return !sitting && getTarget() == null && player != null && !player.isSpectator()
                    && squaredDistanceTo(player) > 36.0;
        }

        @Override
        public boolean shouldContinue() {
            PlayerEntity player = owner();
            return !sitting && getTarget() == null && player != null && squaredDistanceTo(player) > 9.0;
        }

        @Override
        public void tick() {
            PlayerEntity player = owner();
            if (player == null) {
                return;
            }
            getLookControl().lookAt(player, 10.0F, 40.0F);
            // далеко отстал — переносится к хозяину
            if (squaredDistanceTo(player) > 400.0 && player.isOnGround()) {
                requestTeleport(player.getX(), player.getY(), player.getZ());
                getNavigation().stop();
            } else if (age % 10 == 0) {
                getNavigation().startMovingTo(player, 1.2);
            }
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient) {
            setFuseSpeed(-1);
            LivingEntity target = getTarget();
            if (target != null && (!mayAttack(target) || squaredDistanceTo(target) > 1024.0)) {
                setTarget(null);
            }
        }
    }

    // обычный крипер вместо удара взрывается, а этот бьёт, по очереди разными руками
    @Override
    public boolean tryAttack(Entity target) {
        swingHand(leftNext ? Hand.OFF_HAND : Hand.MAIN_HAND, true);
        leftNext = !leftNext;
        float damage = (float) getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE);
        boolean hit = target.damage(getDamageSources().mobAttack(this), damage);
        if (hit && target instanceof LivingEntity living) {
            living.takeKnockback(0.4, getX() - living.getX(), getZ() - living.getZ());
            playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 1.0F);
        }
        return hit;
    }

    /** Хозяин: порох — лечить, пустая рука — сидеть или идти следом. */
    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!player.getUuid().equals(owner) || hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (stack.isOf(Items.GUNPOWDER) && getHealth() < getMaxHealth()) {
            if (getWorld() instanceof ServerWorld server) {
                heal(8.0F);
                stack.decrementUnlessCreative(1, player);
                server.spawnParticles(ParticleTypes.HEART, getX(), getBodyY(1.0), getZ(), 5, 0.4, 0.3, 0.4, 0.0);
            }
            return ActionResult.success(getWorld().isClient);
        }
        if (stack.isEmpty()) {
            if (!getWorld().isClient) {
                sitting = !sitting;
                setTarget(null);
                getNavigation().stop();
                player.sendMessage(Text.translatable(sitting ? "tamecreeper.stay" : "tamecreeper.follow"), true);
            }
            return ActionResult.success(getWorld().isClient);
        }
        return ActionResult.PASS;
    }

    @Override
    public boolean isAngryAt(PlayerEntity player) {
        return false;
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (owner != null) {
            nbt.putUuid("owner", owner);
        }
        nbt.putBoolean("sitting", sitting);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        owner = nbt.containsUuid("owner") ? nbt.getUuid("owner") : null;
        sitting = nbt.getBoolean("sitting");
    }
}
