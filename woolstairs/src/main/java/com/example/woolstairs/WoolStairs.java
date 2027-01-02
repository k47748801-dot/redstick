package com.example.woolstairs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.StairsBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

/** Ступеньки из шерсти всех 16 цветов. */
public class WoolStairs implements ModInitializer {
    @Override
    public void onInitialize() {
        for (DyeColor color : DyeColor.values()) {
            Block wool = Registries.BLOCK.get(Identifier.ofVanilla(color.getName() + "_wool"));
            Identifier id = Identifier.of("woolstairs", color.getName() + "_wool_stairs");
            Block stairs = Registry.register(Registries.BLOCK, id,
                    new StairsBlock(wool.getDefaultState(), AbstractBlock.Settings.copy(wool)) {
                    });
            Item item = Registry.register(Registries.ITEM, id, new BlockItem(stairs, new Item.Settings()));
            FlammableBlockRegistry.getDefaultInstance().add(stairs, 30, 60);
            FuelRegistry.INSTANCE.add(item, 100);
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.COLORED_BLOCKS).register(entries -> entries.add(item));
        }
    }
}
