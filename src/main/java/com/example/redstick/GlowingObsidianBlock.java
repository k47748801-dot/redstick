package com.example.redstick;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class GlowingObsidianBlock extends Block {
    public GlowingObsidianBlock(Settings settings) {
        super(settings);
    }

    // Красные частицы над блоком
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(3) == 0) {
            world.addParticle(DustParticleEffect.DEFAULT,
                    pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(),
                    0, 0, 0);
        }
    }
}
