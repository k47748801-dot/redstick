package com.example.redstick;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

/** Разноцветные мелки и блок с рисунком. */
public final class Chalk {
    private static final String[] NAMES = {"white", "yellow", "orange", "red", "pink", "purple", "blue", "mint", "green"};
    public static final int[] COLORS = {0xEEECE6, 0xF4D638, 0xF89D48, 0xE85456, 0xF3AABE, 0xA082C4, 0x68BCE4, 0x70CFB0, 0x80BE70};

    public static final Block MARK = Registry.register(
            Registries.BLOCK,
            Identifier.of(RedStickMod.MOD_ID, "chalk_mark"),
            new ChalkMarkBlock(AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()
                    .replaceable().dropsNothing().pistonBehavior(PistonBehavior.DESTROY)
                    .sounds(BlockSoundGroup.SAND)));

    public static final BlockEntityType<ChalkMarkBlockEntity> MARK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(RedStickMod.MOD_ID, "chalk_mark"),
            BlockEntityType.Builder.create(ChalkMarkBlockEntity::new, MARK).build(null));

    public static void register() {
        for (int i = 0; i < NAMES.length; i++) {
            Item item = Registry.register(Registries.ITEM,
                    Identifier.of(RedStickMod.MOD_ID, "chalk_" + NAMES[i]),
                    new ChalkItem(i + 1, new Item.Settings().maxCount(1)));
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(item));
        }
    }
}
