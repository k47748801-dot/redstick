package com.example.yescola;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

public class ColaItem extends Item {
    public ColaItem(Settings settings) {
        super(settings);
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 20;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    /** Один глоток. */
    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (world.isClient || !(user instanceof PlayerEntity player)) {
            return stack;
        }
        int drunk = stack.getDamage() + 1;
        if (drunk >= stack.getMaxDamage()) {
            stack.decrement(1);
            player.sendMessage(Text.translatable("yescola.empty"), true);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_BURP,
                    SoundCategory.PLAYERS, 1.0F, 0.9F);
        } else {
            stack.setDamage(drunk);
            player.sendMessage(Text.translatable("yescola.left", stack.getMaxDamage() - drunk), true);
            if (drunk % 10 == 0) {
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_BURP,
                        SoundCategory.PLAYERS, 0.8F, 1.1F);
            }
        }
        return stack;
    }

    // бутылка не должна «дёргаться» после каждого глотка
    @Override
    public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.yescola.cola.hint").formatted(Formatting.GRAY));
    }
}
