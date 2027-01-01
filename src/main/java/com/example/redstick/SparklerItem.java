package com.example.redstick;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

public class SparklerItem extends Item {
    public SparklerItem(Settings settings) {
        super(settings);
    }

    /** ПКМ по горящему факелу: огонь переходит на палочку, факел гаснет. */
    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockState state = world.getBlockState(pos);
        PlayerEntity player = context.getPlayer();
        Direction facing;
        boolean soul = state.isOf(Blocks.SOUL_TORCH) || state.isOf(Blocks.SOUL_WALL_TORCH)
                || state.isOf(RedStickMod.CEILING_SOUL_TORCH);
        if (state.isOf(Blocks.TORCH) || state.isOf(Blocks.SOUL_TORCH)) {
            facing = Direction.UP;
        } else if (state.isOf(Blocks.WALL_TORCH) || state.isOf(Blocks.SOUL_WALL_TORCH)) {
            facing = state.get(WallTorchBlock.FACING);
        } else if (state.isOf(RedStickMod.CEILING_TORCH) || state.isOf(RedStickMod.CEILING_SOUL_TORCH)) {
            facing = Direction.DOWN;
        } else {
            return ActionResult.PASS;
        }
        if (player == null || !player.canModifyBlocks()) {
            return ActionResult.PASS;
        }
        if (world instanceof ServerWorld server) {
            server.setBlockState(pos, Sparklers.UNLIT_TORCH.getDefaultState()
                    .with(UnlitTorchBlock.FACING, facing).with(UnlitTorchBlock.SOUL, soul));
            server.spawnParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                    10, 0.1, 0.1, 0.1, 0.01);
            world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.5F, 1.6F);
            world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.PLAYERS, 1.0F, 1.2F);

            ItemStack held = context.getStack();
            ItemStack lit = new ItemStack(Sparklers.LIT_SPARKLER);
            if (held.getCount() == 1 && !player.isCreative()) {
                player.setStackInHand(context.getHand(), lit);
            } else {
                held.decrementUnlessCreative(1, player);
                // горящий — сразу в руку, остальные — в инвентарь
                ItemStack rest = held.copy();
                player.setStackInHand(context.getHand(), lit);
                if (!rest.isEmpty()) {
                    player.getInventory().offerOrDrop(rest);
                }
            }
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.sparkler.hint").formatted(Formatting.GRAY));
    }
}
