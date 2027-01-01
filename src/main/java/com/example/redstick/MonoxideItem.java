package com.example.redstick;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class MonoxideItem extends Item {
    /** По этому модификатору клиент понимает, что моба надо искажать. */
    public static final Identifier DISTORT = Identifier.of(RedStickMod.MOD_ID, "distort");
    public static final Identifier MEMO = Identifier.of(RedStickMod.MOD_ID, "memo");
    public static final Identifier BLADE = Identifier.of(RedStickMod.MOD_ID, "blade");
    public static final Identifier SULF = Identifier.of(RedStickMod.MOD_ID, "sulf");
    private static final List<Victim> ACTIVE = new ArrayList<>();

    private static final class Victim {
        final MobEntity mob;
        final PlayerEntity player;
        final Vec3d pos;
        final boolean hadNoAi;
        final int duration;
        Identifier style = DISTORT;
        int ticks;

        Victim(MobEntity mob, PlayerEntity player, int duration) {
            this.duration = duration;
            this.ticks = duration;
            this.mob = mob;
            this.player = player;
            this.pos = mob.getPos();
            this.hadNoAi = mob.isAiDisabled();
        }
    }

    public MonoxideItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.monoxide.hint").formatted(Formatting.GRAY));
    }

    /** Один раз: обновляет всех искажаемых мобов. */
    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> ACTIVE.removeIf(MonoxideItem::tick));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> ACTIVE.clear());
    }

    public static void register(Item monoxide, SoundEvent sound, int duration, Identifier style) {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player.isSpectator() || !player.getStackInHand(hand).isOf(monoxide)
                    || !(entity instanceof MobEntity mob) || !mob.isAlive()) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server && ACTIVE.stream().noneMatch(v -> v.mob == mob)) {
                mob.addCommandTag(RedStickMod.DEFUSED);
                Victim victim = new Victim(mob, player, duration);
                victim.style = style;
                ACTIVE.add(victim);
                mob.setAiDisabled(true);
                server.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                        sound, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient);
        });
    }

    private static boolean tick(Victim v) {
        MobEntity mob = v.mob;
        if (mob.isRemoved() || !mob.isAlive() || !(mob.getWorld() instanceof ServerWorld world)) {
            return true;
        }
        EntityAttributeInstance scale = mob.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
        if (scale != null) {
            scale.removeModifier(v.style);
        }
        var random = world.getRandom();
        if (--v.ticks > 0) {
            // Искажение усиливается к концу
            double power = 1.0 - (double) v.ticks / v.duration;
            if (v.style.equals(SULF)) {
                // sulfoxide: моб подпрыгивает рывками и крутится в красном дыму
                if (scale != null) {
                    scale.addTemporaryModifier(new EntityAttributeModifier(SULF, 0.001,
                            EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
                mob.requestTeleport(v.pos.x, v.pos.y + Math.abs(Math.sin(v.ticks * 0.5)) * (0.2 + power), v.pos.z);
                float turn = v.ticks / 4 * 90;
                mob.setYaw(turn);
                mob.setBodyYaw(turn);
                mob.setHeadYaw(turn);
                var red = new net.minecraft.particle.DustParticleEffect(
                        new org.joml.Vector3f(0.8F, 0.0F, 0.05F), 1.4F);
                world.spawnParticles(red, mob.getX(), mob.getBodyY(0.5), mob.getZ(), 18, 0.6, 0.6, 0.6, 0);
                world.spawnParticles(ParticleTypes.SQUID_INK, mob.getX(), mob.getBodyY(0.5), mob.getZ(),
                        3, 0.3, 0.4, 0.3, 0.05);
                return false;
            }
            if (v.style.equals(MEMO)) {
                // Memoxide: моб сжимается, взлетает по спирали и "стирается из памяти"
                if (scale != null) {
                    scale.addTemporaryModifier(new EntityAttributeModifier(MEMO, -0.85 * power,
                            EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
                double angle = v.ticks * 0.6;
                mob.requestTeleport(v.pos.x + Math.cos(angle) * power, v.pos.y + power * 2.5,
                        v.pos.z + Math.sin(angle) * power);
                world.spawnParticles(ParticleTypes.ENCHANT, mob.getX(), mob.getBodyY(0.5), mob.getZ(),
                        25, 0.4, 0.5, 0.4, 0.6);
                world.spawnParticles(ParticleTypes.SCULK_SOUL, v.pos.x, v.pos.y + 0.3, v.pos.z,
                        2, 0.4, 0.1, 0.4, 0.02);
                return false;
            }
            if (scale != null) {
                scale.addTemporaryModifier(new EntityAttributeModifier(DISTORT,
                        (random.nextDouble() - 0.4) * (0.6 + power * 2),
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            mob.requestTeleport(v.pos.x + (random.nextDouble() - 0.5) * (0.4 + power),
                    v.pos.y + random.nextDouble() * power,
                    v.pos.z + (random.nextDouble() - 0.5) * (0.4 + power));
            float yaw = random.nextFloat() * 360;
            mob.setYaw(yaw);
            mob.setBodyYaw(yaw);
            mob.setHeadYaw(random.nextFloat() * 360);
            mob.setInvisible(random.nextInt(5) == 0);
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getBodyY(0.5), mob.getZ(),
                    20, 0.5, 0.7, 0.5, 0.1);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, mob.getX(), mob.getBodyY(0.5), mob.getZ(),
                    6, 0.5, 0.7, 0.5, 0.3);
            return false;
        }
        mob.setInvisible(false);
        mob.setNoGravity(false);
        mob.setAiDisabled(v.hadNoAi);
        mob.timeUntilRegen = 0;
        mob.damage(world.getDamageSources().playerAttack(v.player), Float.MAX_VALUE);
        if (mob.isDead()) {
            mob.discard();
        }
        return true;
    }
}
