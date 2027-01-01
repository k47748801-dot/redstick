package com.example.redstick;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

/** Пуфики (как в 26.3) 16 цветов. */
public final class Cushions {
    private static final Item[] ITEMS = new Item[DyeColor.values().length];

    public static final EntityType<CushionEntity> ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(RedStickMod.MOD_ID, "cushion"),
            EntityType.Builder.<CushionEntity>create(CushionEntity::new, SpawnGroup.MISC)
                    .dimensions(0.875F, 0.375F).maxTrackingRange(10).trackingTickInterval(20).build("cushion"));

    public static Item item(DyeColor color) {
        return ITEMS[color.ordinal()];
    }

    public static void register() {
        for (DyeColor color : DyeColor.values()) {
            Item item = Registry.register(Registries.ITEM,
                    Identifier.of(RedStickMod.MOD_ID, color.getName() + "_cushion"),
                    new CushionItem(color, new Item.Settings().maxCount(16)));
            ITEMS[color.ordinal()] = item;
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(item));
        }
    }
}
