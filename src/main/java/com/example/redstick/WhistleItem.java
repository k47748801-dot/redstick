package com.example.redstick;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Свисток: мирные мобы разбегаются, монстры идут на звук. */
public class WhistleItem extends Item {
    private static final double RADIUS = 32.0;

    private static final class Heard {
        final Vec3d source;
        final boolean monster;
        int ticks;
        Path path;

        Heard(Vec3d source, boolean monster) {
            this.source = source;
            this.monster = monster;
            this.ticks = monster ? 300 : 160;
        }
    }

    private static final Map<MobEntity, Heard> HEARD = new HashMap<>();

    public WhistleItem(Settings settings) {
        super(settings);
    }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WhistleItem::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HEARD.clear());
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(null, user.getX(), user.getEyeY(), user.getZ(), RedStickMod.WHISTLE_SOUND,
                SoundCategory.PLAYERS, 2.5F, 1.0F);
        user.getItemCooldownManager().set(this, 30);
        if (world instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.NOTE, user.getX(), user.getEyeY() + 0.5, user.getZ(),
                    8, 0.5, 0.2, 0.5, 1.0);
            Vec3d source = user.getPos();
            for (MobEntity mob : world.getEntitiesByClass(MobEntity.class,
                    user.getBoundingBox().expand(RADIUS), MobEntity::isAlive)) {
                if (mob instanceof WitherEntity || mob instanceof EnderDragonEntity || mob.isAiDisabled()) {
                    continue;
                }
                boolean monster = mob instanceof Monster;
                // приручённые и големы не пугаются
                if (!monster && (mob instanceof GolemEntity
                        || mob instanceof TameableEntity pet && pet.isTamed()
                        || mob instanceof AbstractHorseEntity horse && horse.isTame())) {
                    continue;
                }
                if (!monster) {
                    mob.stopRiding();
                }
                HEARD.put(mob, new Heard(source, monster));
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    private static void tick(ServerWorld world) {
        Iterator<Map.Entry<MobEntity, Heard>> it = HEARD.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<MobEntity, Heard> entry = it.next();
            MobEntity mob = entry.getKey();
            Heard heard = entry.getValue();
            if (mob.getWorld() != world && mob.isAlive()) {
                continue;
            }
            if (!mob.isAlive() || --heard.ticks <= 0
                    || heard.monster && mob.squaredDistanceTo(heard.source) < 4.0) {
                it.remove();
                continue;
            }
            if (heard.monster) {
                lure(mob, heard);
            } else {
                scare(mob, heard);
            }
        }
    }

    /** Монстр никого не видит и идёт туда, откуда свистнули. */
    private static void lure(MobEntity mob, Heard heard) {
        Vec3d to = heard.source;
        mob.setTarget(null);
        mob.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
        mob.getBrain().remember(MemoryModuleType.WALK_TARGET, new WalkTarget(to, 1.1F, 1));
        if (mob instanceof PathAwareEntity) {
            if (heard.path == null || mob.getNavigation().getCurrentPath() != heard.path) {
                heard.path = mob.getNavigation().findPathTo(to.x, to.y, to.z, 1);
                mob.getNavigation().startMovingAlong(heard.path, 1.1);
            }
        } else {
            mob.getLookControl().lookAt(to.x, to.y, to.z);
            mob.getMoveControl().moveTo(to.x, to.y, to.z, 1.0);
        }
    }

    private static void scare(MobEntity mob, Heard heard) {
        if (mob instanceof PathAwareEntity walker) {
            if (heard.path == null || heard.path.isFinished() || mob.getNavigation().getCurrentPath() != heard.path) {
                Vec3d away = NoPenaltyTargeting.findFrom(walker, 16, 7, heard.source);
                if (away != null) {
                    heard.path = mob.getNavigation().findPathTo(away.x, away.y, away.z, 0);
                    mob.getNavigation().startMovingAlong(heard.path, 1.6);
                    mob.getBrain().remember(MemoryModuleType.WALK_TARGET, new WalkTarget(away, 1.2F, 0));
                }
            }
        } else {
            Vec3d away = mob.getPos().subtract(heard.source).normalize().multiply(0.04);
            mob.addVelocity(away.x, 0, away.z);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.whistle.hint").formatted(Formatting.GRAY));
    }
}
