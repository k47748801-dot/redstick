package com.example.redstick;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.item.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.gen.GenerationStep;

public class Ruby {
    public static final Item RUBY = item("ruby", new Item(new Item.Settings()));
    public static final Block ORE = ore("ruby_ore", 3.0F, BlockSoundGroup.STONE);
    public static final Block DEEPSLATE_ORE = ore("deepslate_ruby_ore", 4.5F, BlockSoundGroup.DEEPSLATE);

    public static final ToolMaterial MATERIAL = new ToolMaterial() {
        public int getDurability() { return 1200; }
        public float getMiningSpeedMultiplier() { return 7.5F; }
        public float getAttackDamage() { return 3.0F; }
        public TagKey<Block> getInverseTag() { return BlockTags.INCORRECT_FOR_DIAMOND_TOOL; }
        public int getEnchantability() { return 15; }
        public Ingredient getRepairIngredient() { return Ingredient.ofItems(RUBY); }
    };

    public static final Item SWORD = item("ruby_sword", new SwordItem(MATERIAL,
            new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(MATERIAL, 3, -2.4F))));
    public static final Item PICKAXE = item("ruby_pickaxe", new PickaxeItem(MATERIAL,
            new Item.Settings().attributeModifiers(PickaxeItem.createAttributeModifiers(MATERIAL, 1.0F, -2.8F))));
    public static final Item AXE = item("ruby_axe", new AxeItem(MATERIAL,
            new Item.Settings().attributeModifiers(AxeItem.createAttributeModifiers(MATERIAL, 5.0F, -3.0F))));
    public static final Item SHOVEL = item("ruby_shovel", new ShovelItem(MATERIAL,
            new Item.Settings().attributeModifiers(ShovelItem.createAttributeModifiers(MATERIAL, 1.5F, -3.0F))));
    public static final Item HOE = item("ruby_hoe", new HoeItem(MATERIAL,
            new Item.Settings().attributeModifiers(HoeItem.createAttributeModifiers(MATERIAL, -3.0F, 0.0F))));

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(RedStickMod.MOD_ID, name), item);
    }

    private static Block ore(String name, float hardness, BlockSoundGroup sound) {
        Block block = Registry.register(Registries.BLOCK, Identifier.of(RedStickMod.MOD_ID, name),
                new ExperienceDroppingBlock(UniformIntProvider.create(3, 7),
                        AbstractBlock.Settings.create().requiresTool().strength(hardness, 3.0F).sounds(sound)));
        item(name, new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(e -> {
            e.add(ORE);
            e.add(DEEPSLATE_ORE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> e.add(RUBY));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> {
            e.add(SWORD);
            e.add(PICKAXE);
            e.add(AXE);
            e.add(SHOVEL);
            e.add(HOE);
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(RedStickMod.MOD_ID, "ruby_ore")));
    }
}
