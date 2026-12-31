package com.example.redstick;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class HammockBlock extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final EnumProperty<HammockPart> PART = EnumProperty.of("part", HammockPart.class);

    public HammockBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH).with(PART, HammockPart.MIDDLE));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return Block.createCuboidShape(0, 3, 0, 16, 6, 16);
    }

    // Если сломать любой кусок, пропадает весь гамак
    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbor,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.get(FACING);
        HammockPart part = state.get(PART);
        boolean needed = (direction == facing && part != HammockPart.END)
                || (direction == facing.getOpposite() && part != HammockPart.START);
        if (needed && !(neighbor.isOf(this) && neighbor.get(FACING) == facing)) {
            return Blocks.AIR.getDefaultState();
        }
        return state;
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!world.isClient && !newState.isOf(this) && state.get(PART) == HammockPart.START) {
            Block.dropStack(world, pos, new ItemStack(RedStickMod.HAMMOCK_ITEM));
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }
}
