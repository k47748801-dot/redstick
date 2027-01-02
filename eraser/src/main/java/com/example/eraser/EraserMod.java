package com.example.eraser;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.List;

public class EraserMod implements ModInitializer {
    public static final String MOD_ID = "eraser";

    public static final EntityType<ErasedEntity> ERASED = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "erased"),
            EntityType.Builder.<ErasedEntity>create(ErasedEntity::new, SpawnGroup.MISC)
                    .dimensions(1.0F, 1.0F).maxTrackingRange(8).trackingTickInterval(20).build("erased"));

    public static final Item SPONGE = Registry.register(
            Registries.ITEM, Identifier.of(MOD_ID, "sponge"), new SpongeItem(new Item.Settings().maxCount(1)));

    public static final Item INSTANT_SPONGE = Registry.register(
            Registries.ITEM, Identifier.of(MOD_ID, "instant_sponge"), new SpongeItem(new Item.Settings().maxCount(1)));

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(SPONGE);
            entries.add(INSTANT_SPONGE);
        });

        // То же самое с мобами
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(player.getStackInHand(hand).getItem() instanceof SpongeItem) || player.isSpectator() || !player.canModifyBlocks()
                    || !(entity instanceof LivingEntity living) || !living.isAlive()) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server) {
                Erasable target = (Erasable) living;
                if (player.isSneaking()) {
                    if (target.eraser$getStage() > 0) {
                        target.eraser$setStage(0);
                        world.playSound(null, living.getBlockPos(), SoundEvents.ITEM_BUCKET_EMPTY,
                                SoundCategory.BLOCKS, 0.6F, 1.6F);
                    }
                } else if (wipeMob(target, player.getStackInHand(hand))) {
                    living.playSound(SoundEvents.BLOCK_WET_SPONGE_HIT, 1.0F, 1.2F);
                    server.spawnParticles(ParticleTypes.SPLASH, living.getX(), living.getBodyY(0.7), living.getZ(),
                            12, 0.3, 0.3, 0.3, 0.0);
                }
            }
            return ActionResult.success(world.isClient);
        });

        // Срабатывает раньше самого блока, поэтому сундуки и двери не открываются, а стираются
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!(player.getStackInHand(hand).getItem() instanceof SpongeItem) || player.isSpectator() || !player.canModifyBlocks()) {
                return ActionResult.PASS;
            }
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (world.isClient) {
                return ActionResult.SUCCESS;
            }
            if (!world.canPlayerModifyAt(player, pos) || state.isAir()) {
                return ActionResult.FAIL;
            }
            List<ErasedEntity> found = world.getEntitiesByClass(ErasedEntity.class,
                    new Box(pos), e -> e.getBlockPos().equals(pos));
            if (player.isSneaking()) {
                // вернуть текстуру
                if (!found.isEmpty()) {
                    found.forEach(ErasedEntity::discard);
                    world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.6F, 1.6F);
                }
                return ActionResult.SUCCESS;
            }
            ErasedEntity erased;
            if (found.isEmpty()) {
                erased = new ErasedEntity(ERASED, world);
                erased.setBlock(state.getBlock());
                erased.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
                world.spawnEntity(erased);
            } else {
                erased = found.get(0);
            }
            if (player.getStackInHand(hand).isOf(INSTANT_SPONGE)) {
                erased.wipeAll();
            } else {
                erased.wipe();
            }
            return ActionResult.SUCCESS;
        });
    }

    private static boolean wipeMob(Erasable target, ItemStack sponge) {
        if (!sponge.isOf(INSTANT_SPONGE)) {
            return target.eraser$wipe();
        }
        if (target.eraser$getStage() >= ErasedEntity.FULL) {
            return false;
        }
        target.eraser$setStage(ErasedEntity.FULL);
        return true;
    }
}
