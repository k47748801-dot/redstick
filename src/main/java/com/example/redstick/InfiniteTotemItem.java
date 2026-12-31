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

import java.util.List;

public class InfiniteTotemItem extends Item {
    public InfiniteTotemItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.infinite_totem.hint").formatted(Formatting.GRAY));
    }

    public static void register(Item totem) {
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            // Пустота и /kill убивают, как и с обычным тотемом
            if (!(entity instanceof ServerPlayerEntity player)
                    || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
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
            // Анимация и звук тотема
            player.getWorld().sendEntityStatus(player, (byte) 35);
            return false;
        });
    }
}
