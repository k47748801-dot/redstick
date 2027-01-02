package com.example.woolsigns;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.SignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.WoodType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SignItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Таблички из шерсти всех 16 цветов. */
public class WoolSigns implements ModInitializer {
    public static final Set<Block> SIGNS = new HashSet<>();
    public static final List<WoodType> TYPES = new ArrayList<>();

    @Override
    public void onInitialize() {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName() + "_wool";
            WoodType type = new WoodTypeBuilder().soundGroup(BlockSoundGroup.WOOL)
                    .register(Identifier.of("woolsigns", name), BlockSetType.OAK);
            TYPES.add(type);

            Block standing = Registry.register(Registries.BLOCK, Identifier.of("woolsigns", name + "_sign"),
                    new SignBlock(type, settings(color)));
            Block wall = Registry.register(Registries.BLOCK, Identifier.of("woolsigns", name + "_wall_sign"),
                    new WallSignBlock(type, settings(color).dropsLike(standing)));
            Item item = Registry.register(Registries.ITEM, Identifier.of("woolsigns", name + "_sign"),
                    new SignItem(new Item.Settings().maxCount(16), standing, wall));
            SIGNS.add(standing);
            SIGNS.add(wall);
            FlammableBlockRegistry.getDefaultInstance().add(standing, 30, 60);
            FlammableBlockRegistry.getDefaultInstance().add(wall, 30, 60);
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.COLORED_BLOCKS).register(entries -> entries.add(item));
        }
    }

    private static AbstractBlock.Settings settings(DyeColor color) {
        return AbstractBlock.Settings.create().mapColor(color.getMapColor()).solid().noCollision()
                .strength(0.8F).sounds(BlockSoundGroup.WOOL);
    }
}
