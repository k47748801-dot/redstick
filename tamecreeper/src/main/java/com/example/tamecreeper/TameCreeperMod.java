package com.example.tamecreeper;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

public class TameCreeperMod implements ModInitializer {
    public static final EntityType<TamedCreeperEntity> TAMED = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of("tamecreeper", "tamed_creeper"),
            EntityType.Builder.<TamedCreeperEntity>create(TamedCreeperEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.7F).maxTrackingRange(8).build("tamed_creeper"));

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(TAMED, CreeperEntity.createCreeperAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3));

        // Порох по дикому криперу — он сразу становится твоим
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player.isSpectator() || entity.getType() != EntityType.CREEPER || !entity.isAlive()
                    || !player.getStackInHand(hand).isOf(Items.GUNPOWDER)) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server) {
                CreeperEntity wild = (CreeperEntity) entity;
                TamedCreeperEntity friend = new TamedCreeperEntity(TAMED, world);
                friend.refreshPositionAndAngles(wild.getX(), wild.getY(), wild.getZ(), wild.getYaw(), wild.getPitch());
                friend.setOwner(player.getUuid());
                if (wild.hasCustomName()) {
                    friend.setCustomName(wild.getCustomName());
                }
                wild.discard();
                server.spawnEntity(friend);
                player.getStackInHand(hand).decrementUnlessCreative(1, player);
                server.spawnParticles(ParticleTypes.HEART, friend.getX(), friend.getBodyY(1.0), friend.getZ(),
                        10, 0.4, 0.3, 0.4, 0.0);
                player.sendMessage(Text.translatable("tamecreeper.tamed"), true);
            }
            return ActionResult.success(world.isClient);
        });
    }
}
