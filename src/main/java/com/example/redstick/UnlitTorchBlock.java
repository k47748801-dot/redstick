package com.example.redstick;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

import java.util.List;

/** Потухший факел. Зажигается огнивом. */
public class UnlitTorchBlock extends Block {
    public static final DirectionProperty FACING = Properties.FACING;
    public static final BooleanProperty SOUL = BooleanProperty.of("soul");

    public UnlitTorchBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.UP).with(SOUL, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, SOUL);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case UP -> createCuboidShape(6, 0, 6, 10, 10, 10);
            case DOWN -> createCuboidShape(6, 6, 6, 10, 16, 10);
            case NORTH -> createCuboidShape(5.5, 3, 11, 10.5, 13, 16);
            case SOUTH -> createCuboidShape(5.5, 3, 0, 10.5, 13, 5);
            case WEST -> createCuboidShape(11, 3, 5.5, 16, 13, 10.5);
            case EAST -> createCuboidShape(0, 3, 5.5, 5, 13, 10.5);
        };
    }

    @Override
    protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        Direction facing = state.get(FACING);
        return sideCoversSmallSquare(world, pos.offset(facing.getOpposite()), facing);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (direction == state.get(FACING).getOpposite() && !canPlaceAt(state, world, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        return state;
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(Items.FLINT_AND_STEEL) && !stack.isOf(Items.FIRE_CHARGE)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!world.isClient) {
            boolean soul = state.get(SOUL);
            Direction facing = state.get(FACING);
            BlockState lit = switch (facing) {
                case UP -> (soul ? Blocks.SOUL_TORCH : Blocks.TORCH).getDefaultState();
                case DOWN -> (soul ? RedStickMod.CEILING_SOUL_TORCH : RedStickMod.CEILING_TORCH).getDefaultState();
                default -> (soul ? Blocks.SOUL_WALL_TORCH : Blocks.WALL_TORCH).getDefaultState()
                        .with(WallTorchBlock.FACING, facing);
            };
            world.setBlockState(pos, lit);
            world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (stack.isOf(Items.FIRE_CHARGE)) {
                stack.decrementUnlessCreative(1, player);
            } else {
                stack.damage(1, player, net.minecraft.entity.LivingEntity.getSlotForHand(hand));
            }
        }
        return ItemActionResult.success(world.isClient);
    }

    @Override
    protected List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return List.of(new ItemStack(state.get(SOUL) ? Items.SOUL_TORCH : Items.TORCH));
    }

    @Override
    public ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state) {
        return new ItemStack(state.get(SOUL) ? Items.SOUL_TORCH : Items.TORCH);
    }
}
