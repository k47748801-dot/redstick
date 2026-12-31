package com.example.redstick;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class PhoneItem extends Item {
    public PhoneItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.phone.hint").formatted(Formatting.GRAY));
    }

    // ЛКМ по блоку ломает его мгновенно, и он выпадает
    public static void register(Item phone) {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            ItemStack tool = player.getStackInHand(hand);
            if (!tool.isOf(phone) || player.isSpectator() || !player.canModifyBlocks()
                    || !world.canPlayerModifyAt(player, pos)) {
                return ActionResult.PASS;
            }
            BlockState state = world.getBlockState(pos);
            if (state.isAir()) {
                return ActionResult.PASS;
            }
            if (player.getItemCooldownManager().isCoolingDown(phone)) {
                return ActionResult.FAIL;
            }
            player.getItemCooldownManager().set(phone, 5);
            if (world instanceof ServerWorld server) {
                smash(server, pos.toImmutable(), state, tool, player);
            }
            return ActionResult.SUCCESS;
        });
    }

    private static void smash(ServerWorld world, BlockPos pos, BlockState state, ItemStack tool,
                              net.minecraft.entity.player.PlayerEntity player) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        List<ItemStack> drops = Block.getDroppedStacks(state, world, pos, blockEntity, player, tool);
        // Бедрок, стекло и прочее без добычи выпадают сами
        if (drops.isEmpty() && state.getBlock().asItem() != net.minecraft.item.Items.AIR) {
            drops = List.of(new ItemStack(state.getBlock()));
        }
        world.breakBlock(pos, false, player);
        drops.forEach(drop -> Block.dropStack(world, pos, drop));
        state.onStacksDropped(world, pos, tool, true);
    }
}
