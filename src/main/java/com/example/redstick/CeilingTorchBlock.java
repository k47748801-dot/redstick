package com.example.redstick;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** Обычный факел, прикреплённый к потолку. */
public class CeilingTorchBlock extends Block {
    private final Item torch;
    private final ParticleEffect flame;

    public CeilingTorchBlock(Item torch, ParticleEffect flame, Settings settings) {
        super(settings);
        this.torch = torch;
        this.flame = flame;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return Block.createCuboidShape(6, 6, 6, 10, 16, 10);
    }

    @Override
    protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Block.sideCoversSmallSquare(world, pos.up(), Direction.DOWN);
    }

    // Убрали блок сверху: факел падает
    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbor,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && !canPlaceAt(state, world, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        return state;
    }

    @Override
    public ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state) {
        return new ItemStack(torch);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.3, z = pos.getZ() + 0.5;
        world.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0, 0);
        world.addParticle(flame, x, y, z, 0, 0, 0);
    }

    // ПКМ факелом по нижней стороне блока
    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack stack = player.getStackInHand(hand);
            Block block = stack.isOf(Items.TORCH) ? RedStickMod.CEILING_TORCH
                    : stack.isOf(Items.SOUL_TORCH) ? RedStickMod.CEILING_SOUL_TORCH : null;
            if (block == null || hit.getSide() != Direction.DOWN || player.isSpectator() || !player.canModifyBlocks()) {
                return ActionResult.PASS;
            }
            BlockPos pos = hit.getBlockPos().down();
            BlockState state = block.getDefaultState();
            if (!world.getBlockState(pos).isReplaceable() || !world.getFluidState(pos).isEmpty()
                    || !state.canPlaceAt(world, pos) || !world.canPlayerModifyAt(player, pos)) {
                return ActionResult.PASS;
            }
            if (!world.isClient) {
                world.setBlockState(pos, state);
                world.playSound(null, pos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 1.0F, 0.8F);
                stack.decrementUnlessCreative(1, player);
            }
            return ActionResult.success(world.isClient);
        });
    }
}
