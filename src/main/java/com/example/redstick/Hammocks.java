package com.example.redstick;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Лежать и спать в гамаке. */
public final class Hammocks {
    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (hand != Hand.MAIN_HAND || player.isSpectator() || !state.isOf(RedStickMod.HAMMOCK)) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity serverPlayer) {
                // Середина гамака
                Direction facing = state.get(HammockBlock.FACING);
                BlockPos start = pos;
                while (server.getBlockState(start.offset(facing.getOpposite())).isOf(RedStickMod.HAMMOCK)
                        && server.getBlockState(start).get(HammockBlock.PART) != HammockPart.START) {
                    start = start.offset(facing.getOpposite());
                }
                int length = 1;
                while (length < 12 && server.getBlockState(start.offset(facing, length - 1))
                        .get(HammockBlock.PART) != HammockPart.END) {
                    length++;
                }
                if (player.isSneaking()) {
                    Vec3d middle = Vec3d.ofBottomCenter(start).add(Vec3d.of(facing.getVector()).multiply((length - 1) / 2.0));
                    Vec3d feet = middle.subtract(Vec3d.of(facing.getVector()).multiply(0.9));
                    int yaw = Math.floorMod(90 - (int) facing.asRotation(), 360);
                    serverPlayer.teleport(server, feet.x, start.getY() + 0.4, feet.z, player.getYaw(), player.getPitch());
                    ((Ragdoll) player).redstick$setLie(yaw);
                } else if (server.isDay()) {
                    player.sendMessage(Text.translatable("redstick.hammock.day"), true);
                } else {
                    serverPlayer.trySleep(start.offset(facing, length / 2)).ifLeft(reason -> {
                        if (reason.getMessage() != null) {
                            player.sendMessage(reason.getMessage(), true);
                        }
                    });
                }
            }
            return ActionResult.SUCCESS;
        });

        // Гамак считается кроватью, но точку возрождения не меняет
        EntitySleepEvents.ALLOW_BED.register((entity, pos, state, vanilla) ->
                state.isOf(RedStickMod.HAMMOCK) ? ActionResult.SUCCESS : ActionResult.PASS);
        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((player, pos) ->
                !player.getWorld().getBlockState(pos).isOf(RedStickMod.HAMMOCK));
    }
}
