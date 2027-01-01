package com.example.redstick;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class ChalkMarkBlock extends BlockWithEntity {
    public static final MapCodec<ChalkMarkBlock> CODEC = createCodec(ChalkMarkBlock::new);

    public ChalkMarkBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ChalkMarkBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        VoxelShape shape = VoxelShapes.empty();
        if (world.getBlockEntity(pos) instanceof ChalkMarkBlockEntity mark) {
            for (Direction face : Direction.values()) {
                if (mark.getFace(face) != null) {
                    shape = VoxelShapes.union(shape, slab(face));
                }
            }
        }
        return shape;
    }

    private static VoxelShape slab(Direction face) {
        return switch (face) {
            case DOWN -> createCuboidShape(0, 0, 0, 16, 0.5, 16);
            case UP -> createCuboidShape(0, 15.5, 0, 16, 16, 16);
            case NORTH -> createCuboidShape(0, 0, 0, 16, 16, 0.5);
            case SOUTH -> createCuboidShape(0, 0, 15.5, 16, 16, 16);
            case WEST -> createCuboidShape(0, 0, 0, 0.5, 16, 16);
            case EAST -> createCuboidShape(15.5, 0, 0, 16, 16, 16);
        };
    }

    /** Если блок под рисунком убрали, рисунок на этой стороне пропадает. */
    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (world.getBlockEntity(pos) instanceof ChalkMarkBlockEntity mark && mark.getFace(direction) != null
                && !neighborState.isSideSolidFullSquare(world, neighborPos, direction.getOpposite())) {
            mark.clear(direction);
            if (mark.isEmpty()) {
                return Blocks.AIR.getDefaultState();
            }
        }
        return state;
    }
}
