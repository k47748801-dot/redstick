package com.example.redstick;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class ElectricPanelBlock extends HorizontalFacingBlock {
    public static final MapCodec<ElectricPanelBlock> CODEC = createCodec(ElectricPanelBlock::new);

    public ElectricPanelBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case SOUTH -> Block.createCuboidShape(1, 3, 0, 15, 13, 5);
            case EAST -> Block.createCuboidShape(0, 3, 1, 5, 13, 15);
            case WEST -> Block.createCuboidShape(11, 3, 1, 16, 13, 15);
            default -> Block.createCuboidShape(1, 3, 11, 15, 13, 16);
        };
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        Ragdoll ragdoll = (Ragdoll) player;
        if (player.isSpectator() || ragdoll.redstick$getRagdoll() > 0) {
            return ActionResult.PASS;
        }
        if (world instanceof ServerWorld server) {
            world.playSound(null, pos, RedStickMod.ZAP, SoundCategory.BLOCKS, 1.5F, 1.0F);
            server.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.5,
                    pos.getZ() + 0.5, 60, 0.6, 0.6, 0.6, 0.5);
            scatterBlocks(server, pos);

            // Отбрасываем игрока от щитка
            Vec3d away = player.getPos().subtract(Vec3d.ofCenter(pos)).multiply(1, 0, 1).normalize();
            player.setVelocity(away.x * 1.3, 0.8, away.z * 1.3);
            player.velocityModified = true;

            ragdoll.redstick$setRagdoll(100);
            ragdoll.redstick$setSooty(true);
        }
        return ActionResult.success(world.isClient);
    }

    private void scatterBlocks(ServerWorld world, BlockPos center) {
        for (BlockPos p : BlockPos.iterate(center.add(-3, -1, -3), center.add(3, 3, 3))) {
            BlockPos pos = p.toImmutable();
            BlockState state = world.getBlockState(pos);
            float hardness = state.getHardness(world, pos);
            if (state.isAir() || state.isOf(this) || hardness < 0 || hardness >= 50
                    || state.hasBlockEntity() || !state.getFluidState().isEmpty()
                    || !pos.isWithinDistance(center, 3.5) || world.random.nextFloat() > 0.5F) {
                continue;
            }
            FallingBlockEntity falling = FallingBlockEntity.spawnFromBlock(world, pos, state);
            Vec3d dir = Vec3d.ofCenter(pos).subtract(Vec3d.ofCenter(center)).normalize();
            falling.setVelocity(dir.x * 0.6, 0.4 + world.random.nextDouble() * 0.5, dir.z * 0.6);
            falling.velocityModified = true;
        }
    }
}
