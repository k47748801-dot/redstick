package com.example.newyear;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class NewYearMod implements ModInitializer {
    public static final String MOD_ID = "newyear";

    public static final EntityType<TreeEntity> TREE_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "tree"),
            EntityType.Builder.<TreeEntity>create(TreeEntity::new, SpawnGroup.MISC)
                    .dimensions(1.8F, 5.6F).maxTrackingRange(10).trackingTickInterval(20).build("tree"));

    public static final Item TREE = Registry.register(
            Registries.ITEM, Identifier.of(MOD_ID, "tree"), new TreeItem(new Item.Settings()));

    public static final Item GARLAND = Registry.register(
            Registries.ITEM, Identifier.of(MOD_ID, "garland"), new GarlandItem(new Item.Settings()));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(TREE);
            entries.add(GARLAND);
        });
    }
}
