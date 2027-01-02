package com.example.woolstairs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class SitMod implements ModInitializer {
    public static final EntityType<SeatEntity> SEAT = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of("woolstairs", "seat"),
            EntityType.Builder.<SeatEntity>create(SeatEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25F, 0.25F).maxTrackingRange(8).disableSaving().build("seat"));

    @Override
    public void onInitialize() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            // только пустой рукой, чтобы не мешать строить
            if (hand != Hand.MAIN_HAND || !player.getMainHandStack().isEmpty() || player.isSpectator()
                    || player.isSneaking() || player.hasVehicle() || hit.getSide() == Direction.DOWN) {
                return ActionResult.PASS;
            }
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (!Registries.BLOCK.getId(state.getBlock()).getNamespace().equals("woolstairs") || state.get(StairsBlock.HALF) != BlockHalf.BOTTOM
                    || !world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()
                    || !world.getEntitiesByClass(SeatEntity.class, new Box(pos), SeatEntity::hasPassengers).isEmpty()) {
                return ActionResult.PASS;
            }
            // высокая часть ступеньки — это спинка, садимся спиной к ней
            Direction back = state.get(StairsBlock.FACING);
            float yaw = back.getOpposite().asRotation();
            if (!world.isClient) {
                SeatEntity seat = new SeatEntity(SEAT, world);
                seat.refreshPositionAndAngles(pos.getX() + 0.5 - back.getOffsetX() * 0.15, pos.getY() + 0.5,
                        pos.getZ() + 0.5 - back.getOffsetZ() * 0.15, yaw, 0.0F);
                world.spawnEntity(seat);
                player.startRiding(seat);
            }
            player.setYaw(yaw);
            player.setBodyYaw(yaw);
            player.setHeadYaw(yaw);
            return ActionResult.success(world.isClient);
        });
    }
}
