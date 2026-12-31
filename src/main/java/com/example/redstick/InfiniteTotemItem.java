package com.example.redstick;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InfiniteTotemItem extends Item {
    public InfiniteTotemItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.infinite_totem.hint").formatted(Formatting.GRAY));
    }

    // Последнее место, где игрок стоял на твёрдой земле
    private static final Map<UUID, GlobalPos> SAFE = new HashMap<>();

    public static void register(Item totem) {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                BlockPos below = player.getBlockPos().down();
                if (player.isOnGround() && !player.getWorld().getBlockState(below)
                        .getCollisionShape(player.getWorld(), below).isEmpty()) {
                    SAFE.put(player.getUuid(), GlobalPos.create(player.getWorld().getRegistryKey(), player.getBlockPos()));
                }
            }
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            // Тотем спасает и в пустоте, но не от /kill
            boolean fromVoid = source.isOf(DamageTypes.OUT_OF_WORLD);
            if (!(entity instanceof ServerPlayerEntity player)
                    || (!fromVoid && source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
                return true;
            }
            boolean inOffHand = player.getOffHandStack().isOf(totem);
            if (!inOffHand && !player.getMainHandStack().isOf(totem)) {
                return true;
            }
            // Тотем сразу переходит во вторую руку
            if (!inOffHand) {
                ItemStack main = player.getMainHandStack();
                ItemStack off = player.getOffHandStack();
                player.setStackInHand(Hand.OFF_HAND, main);
                player.setStackInHand(Hand.MAIN_HAND, off);
            }
            player.setHealth(1.0F);
            player.clearStatusEffects();
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0));
            if (fromVoid) {
                rescue(player);
            }
            // Анимация и звук тотема
            player.getWorld().sendEntityStatus(player, (byte) 35);
            return false;
        });
    }

    // Возвращает из пустоты на последнюю твёрдую землю или на точку возрождения мира
    private static void rescue(ServerPlayerEntity player) {
        GlobalPos safe = SAFE.get(player.getUuid());
        ServerWorld world = safe == null ? null : player.server.getWorld(safe.dimension());
        BlockPos pos;
        if (world != null && safe.dimension() == player.getWorld().getRegistryKey()) {
            pos = safe.pos();
        } else {
            world = player.server.getOverworld();
            pos = world.getSpawnPos();
        }
        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0;
        player.teleport(world, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
                player.getYaw(), player.getPitch());
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 200, 0));
    }
}
