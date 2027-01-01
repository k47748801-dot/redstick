package com.example.redstick;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

/** Бенгальские огни и потухший факел. */
public final class Sparklers {
    public static final Block UNLIT_TORCH = Registry.register(Registries.BLOCK,
            Identifier.of(RedStickMod.MOD_ID, "unlit_torch"),
            new UnlitTorchBlock(AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()
                    .pistonBehavior(PistonBehavior.DESTROY).sounds(BlockSoundGroup.WOOD)));

    public static final Item SPARKLER = Registry.register(Registries.ITEM,
            Identifier.of(RedStickMod.MOD_ID, "sparkler"),
            new SparklerItem(new Item.Settings().maxCount(16)));

    /** Горит 30 секунд: «прочность» — это оставшееся время в тиках. */
    public static final Item LIT_SPARKLER = Registry.register(Registries.ITEM,
            Identifier.of(RedStickMod.MOD_ID, "lit_sparkler"),
            new LitSparklerItem(new Item.Settings().maxDamage(600)));

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(SPARKLER));
    }
}
