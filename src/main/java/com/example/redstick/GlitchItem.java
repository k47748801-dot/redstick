package com.example.redstick;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class GlitchItem extends Item {
    private static final int DURATION = 30;
    private static final List<Glitch> ACTIVE = new ArrayList<>();

    private static final class Glitch {
        final MobEntity mob;
        final PlayerEntity player;
        final Vec3d pos;
        final boolean hadNoAi;
        int ticks = DURATION;

        Glitch(MobEntity mob, PlayerEntity player) {
            this.mob = mob;
            this.player = player;
            this.pos = mob.getPos();
            this.hadNoAi = mob.isAiDisabled();
        }
    }

    public GlitchItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.glitch_blade.hint").formatted(Formatting.GRAY));
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.getWorld() instanceof ServerWorld world) {
            world.playSound(null, target.getX(), target.getY(), target.getZ(),
                    RedStickMod.GLITCH, SoundCategory.PLAYERS, 1.0F, 1.0F);
            if (target instanceof MobEntity mob && mob.isAlive() && attacker instanceof PlayerEntity player
                    && ACTIVE.stream().noneMatch(g -> g.mob == mob)) {
                mob.addCommandTag(RedStickMod.DEFUSED);
                ACTIVE.add(new Glitch(mob, player));
                mob.setAiDisabled(true);
            }
        }
        return true;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> ACTIVE.removeIf(GlitchItem::tick));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING
                .register(server -> ACTIVE.clear());
    }

    // Возвращает true, когда глюк закончился
    private static boolean tick(Glitch g) {
        MobEntity mob = g.mob;
        if (mob.isRemoved() || !mob.isAlive() || !(mob.getWorld() instanceof ServerWorld world)) {
            return true;
        }
        if (--g.ticks > 0) {
            // Клинок: моб "лагает" и прыгает между несколькими точками
            var random = world.getRandom();
            var scale = mob.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
            if (scale != null && scale.getModifier(MonoxideItem.BLADE) == null) {
                scale.addTemporaryModifier(new EntityAttributeModifier(MonoxideItem.BLADE, 0.001,
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            if (g.ticks % 3 == 0) {
                mob.requestTeleport(g.pos.x + (random.nextInt(3) - 1) * 1.2, g.pos.y,
                        g.pos.z + (random.nextInt(3) - 1) * 1.2);
                world.spawnParticles(ParticleTypes.FLASH, mob.getX(), mob.getBodyY(0.5), mob.getZ(), 1, 0, 0, 0, 0);
            }
            world.spawnParticles(ParticleTypes.CRIT, g.pos.x, g.pos.y + 1, g.pos.z, 8, 1.0, 0.6, 1.0, 0.1);
            return false;
        }
        mob.setInvisible(false);
        mob.setAiDisabled(g.hadNoAi);
        // Смерть от игрока даёт обычную добычу, тело сразу исчезает
        mob.timeUntilRegen = 0;
        mob.damage(world.getDamageSources().playerAttack(g.player), Float.MAX_VALUE);
        if (mob.isDead()) {
            mob.discard();
        }
        return true;
    }
}
