package com.example.yescola;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ColaMod implements ModInitializer {
    /** «Прочность» — это глотки: всего 100. */
    public static final Item COLA = Registry.register(Registries.ITEM, Identifier.of("yescola", "cola"),
            new ColaItem(new Item.Settings().maxDamage(100)));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> entries.add(COLA));
    }
}
