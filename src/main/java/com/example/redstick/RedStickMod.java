package com.example.redstick;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.sound.SoundEvent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.block.BlockState;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class RedStickMod implements ModInitializer {
    public static final String MOD_ID = "redstick";
    /** Метка крипера, которому запрещено взрываться. */
    public static final String DEFUSED = "redstick_defused";

    public static final Item RED_STICK = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "red_stick"),
            new Item(new Item.Settings().maxCount(1)));

    public static final Item BISACODYL = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "bisacodyl"),
            new PillsItem(new Item.Settings().maxDamage(30)));

    public static final Item DIAMOND_INGOT = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "diamond_ingot"),
            new Item(new Item.Settings()));

    public static final Block GLOWING_OBSIDIAN = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "glowing_obsidian"),
            new GlowingObsidianBlock(AbstractBlock.Settings.create()
                    .requiresTool().strength(50.0F, 1200.0F).luminance(state -> 12)));

    public static final Item CHICKEN = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "chicken"),
            new Item(new Item.Settings().food(
                    new FoodComponent.Builder().nutrition(6).saturationModifier(0.6F).build())));

    public static final SoundEvent ZAP = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "zap"),
            SoundEvent.of(Identifier.of(MOD_ID, "zap")));

    public static final Block ELECTRIC_PANEL = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "electric_panel"),
            new ElectricPanelBlock(AbstractBlock.Settings.create().strength(2.0F).nonOpaque()));

    public static final Item BOX = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "box"),
            new BoxItem(new Item.Settings().maxCount(1)));

    public static final Item PHONE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "phone"),
            new PhoneItem(new Item.Settings().maxCount(1).fireproof()));

    public static final Item INFINITE_TOTEM = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "infinite_totem"),
            new InfiniteTotemItem(new Item.Settings().maxCount(1).fireproof()));

    public static final Item PISTOL = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "pistol"),
            new PistolItem(new Item.Settings().maxCount(1)));

    public static final Item BOOMERANG = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "boomerang"),
            new BoomerangItem(new Item.Settings().attributeModifiers(
                    PickaxeItem.createAttributeModifiers(ToolMaterials.DIAMOND, 1.0F, -2.8F))));

    public static final EntityType<BoomerangEntity> BOOMERANG_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "boomerang"),
            EntityType.Builder.<BoomerangEntity>create(BoomerangEntity::new, SpawnGroup.MISC)
                    .dimensions(0.8F, 0.3F).maxTrackingRange(8).trackingTickInterval(1).build("boomerang"));

    public static final SoundEvent GLITCH = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "glitch"),
            SoundEvent.of(Identifier.of(MOD_ID, "glitch")));

    public static final Item GLITCH_BLADE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "glitch_blade"),
            new GlitchItem(new Item.Settings().maxCount(1)));

    public static final Block NIGHT_LIGHT = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "night_light"),
            new NightLightBlock(AbstractBlock.Settings.create().strength(0.5F).nonOpaque()
                    .luminance(state -> state.get(NightLightBlock.LIT) ? 14 : 0)));

    public static final SoundEvent MONOXIDE_SOUND = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "monoxide"),
            SoundEvent.of(Identifier.of(MOD_ID, "monoxide")));

    public static final Item MONOXIDE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "monoxide"),
            new MonoxideItem(new Item.Settings().maxCount(1)));

    public static final SoundEvent MEMOXIDE_SOUND = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "memoxide"),
            SoundEvent.of(Identifier.of(MOD_ID, "memoxide")));

    public static final Item MEMOXIDE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "memoxide"),
            new MonoxideItem(new Item.Settings().maxCount(1)));

    public static final Item BOUNCY_ARROW = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "bouncy_arrow"),
            new BouncyArrowItem(new Item.Settings()));

    public static final EntityType<BouncyArrowEntity> BOUNCY_ARROW_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "bouncy_arrow"),
            EntityType.Builder.<BouncyArrowEntity>create(BouncyArrowEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5F, 0.5F).maxTrackingRange(6).trackingTickInterval(2).build("bouncy_arrow"));

    public static final Block HAMMOCK = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "hammock"),
            new HammockBlock(AbstractBlock.Settings.create().strength(0.4F).nonOpaque()));

    public static final Item HAMMOCK_ITEM = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "hammock"),
            new HammockItem(new Item.Settings()));

    public static final SoundEvent SULFOXIDE_SOUND = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "sulfoxide"),
            SoundEvent.of(Identifier.of(MOD_ID, "sulfoxide")));

    public static final Item SULFOXIDE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "sulfoxide"),
            new MonoxideItem(new Item.Settings().maxCount(1)));

    public static final Block AIR_FRYER = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "air_fryer"),
            new AirFryerBlock(AbstractBlock.Settings.create().strength(1.0F).nonOpaque()
                    .luminance(state -> state.get(AirFryerBlock.LIT) ? 7 : 0)));

    public static final Block MICROWAVE = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "microwave"),
            new AirFryerBlock(AbstractBlock.Settings.create().strength(1.0F).nonOpaque()
                    .luminance(state -> state.get(AirFryerBlock.LIT) ? 7 : 0)));

    public static final net.minecraft.block.entity.BlockEntityType<AirFryerBlockEntity> AIR_FRYER_ENTITY =
            Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(MOD_ID, "air_fryer"),
                    net.minecraft.block.entity.BlockEntityType.Builder
                            .create(AirFryerBlockEntity::new, AIR_FRYER, MICROWAVE).build(null));

    public static final Block CEILING_TORCH = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "ceiling_torch"),
            new CeilingTorchBlock(net.minecraft.item.Items.TORCH, net.minecraft.particle.ParticleTypes.FLAME,
                    AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()
                            .sounds(net.minecraft.sound.BlockSoundGroup.WOOD).luminance(state -> 14)));

    public static final Block CEILING_SOUL_TORCH = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "ceiling_soul_torch"),
            new CeilingTorchBlock(net.minecraft.item.Items.SOUL_TORCH, net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME,
                    AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()
                            .sounds(net.minecraft.sound.BlockSoundGroup.WOOD).luminance(state -> 10)));

    public static final SoundEvent WHISTLE_SOUND = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "whistle"),
            SoundEvent.of(Identifier.of(MOD_ID, "whistle")));

    public static final Item WHISTLE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "whistle"),
            new WhistleItem(new Item.Settings().maxCount(1)));

    public static final SoundEvent SCRATCH_SOUND = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "scratch"),
            SoundEvent.of(Identifier.of(MOD_ID, "scratch")));

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(ScratchPayload.ID, ScratchPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ScratchPayload.ID, (payload, context) ->
                ((Ragdoll) context.player()).redstick$setScratching(payload.on()));
        WhistleItem.register();
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(WHISTLE));
        CeilingTorchBlock.register();
        Sparklers.register();
        Cushions.register();
        Chalk.register();
        PayloadTypeRegistry.playC2S().register(SpitPayload.ID, SpitPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SpitPayload.ID,
                (payload, context) -> Spit.spit(context.player()));
        Item microwaveItem = Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "microwave"),
                new BlockItem(MICROWAVE, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(microwaveItem));
        Item airFryerItem = Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "air_fryer"),
                new BlockItem(AIR_FRYER, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(airFryerItem));

        Hammocks.register();
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(HAMMOCK_ITEM));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(BOUNCY_ARROW));

        MonoxideItem.init();
        MonoxideItem.register(MONOXIDE, MONOXIDE_SOUND, 60, MonoxideItem.DISTORT);
        MonoxideItem.register(MEMOXIDE, MEMOXIDE_SOUND, 88, MonoxideItem.MEMO);
        MonoxideItem.register(SULFOXIDE, SULFOXIDE_SOUND, 88, MonoxideItem.SULF);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(SULFOXIDE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(MEMOXIDE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(MONOXIDE));

        Item nightLightItem = Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "night_light"),
                new BlockItem(NIGHT_LIGHT, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(nightLightItem));

        GlitchItem.register();
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(GLITCH_BLADE));

        PayloadTypeRegistry.playC2S().register(ThrowPayload.ID, ThrowPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ThrowPayload.ID,
                (payload, context) -> BoomerangEntity.launch(context.player()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(BOOMERANG));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(PISTOL));

        InfiniteTotemItem.register(INFINITE_TOTEM);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(INFINITE_TOTEM));

        PhoneItem.register(PHONE);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(PHONE));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(BOX));

        Item panelItem = Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "electric_panel"),
                new BlockItem(ELECTRIC_PANEL, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(panelItem));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK)
                .register(entries -> entries.add(CHICKEN));

        Item glowingObsidianItem = Registry.register(Registries.ITEM,
                Identifier.of(MOD_ID, "glowing_obsidian"),
                new BlockItem(GLOWING_OBSIDIAN, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS)
                .register(entries -> entries.add(glowingObsidianItem));

        Ruby.init();
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
                .register(entries -> entries.add(DIAMOND_INGOT));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK)
                .register(entries -> entries.add(BISACODYL));

        // Творческое меню, вкладка "Инструменты"
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(RED_STICK));

        // ПКМ по мобу
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player.isSpectator()
                    || !player.getStackInHand(hand).isOf(RED_STICK)
                    || !(entity instanceof MobEntity mob)
                    || !mob.isAlive()) {
                return ActionResult.PASS;
            }
            if (world.isClient) {
                return ActionResult.SUCCESS;
            }

            BlockPos pos = mob.getBlockPos();
            if (!world.getBlockState(pos).isReplaceable()) {
                pos = pos.up();
            }
            if (!world.getBlockState(pos).isReplaceable()) {
                return ActionResult.FAIL;
            }

            BlockPos target = pos;
            List<BlockState> states = Registries.BLOCK.stream()
                    .filter(block -> block.asItem() != Items.AIR)       // без технических блоков
                    .filter(block -> block.getHardness() >= 0)          // без бедрока, барьера и т.п.
                    .filter(block -> block.isEnabled(world.getEnabledFeatures()))
                    .map(Block::getDefaultState)
                    .filter(state -> state.canPlaceAt(world, target))
                    .toList();

            if (states.isEmpty()) {
                return ActionResult.FAIL;
            }

            mob.discard();
            world.setBlockState(target, states.get(world.random.nextInt(states.size())));
            return ActionResult.SUCCESS;
        });
    }
}
