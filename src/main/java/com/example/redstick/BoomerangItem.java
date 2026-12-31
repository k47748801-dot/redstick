package com.example.redstick;

import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class BoomerangItem extends PickaxeItem {
    public BoomerangItem(Settings settings) {
        super(ToolMaterials.DIAMOND, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.boomerang.hint").formatted(Formatting.GRAY));
    }
}
