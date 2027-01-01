package com.example.redstick;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CushionItem extends Item {
    private final DyeColor color;

    public CushionItem(DyeColor color, Settings settings) {
        super(settings);
        this.color = color;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getSide() != Direction.UP) {
            return ActionResult.PASS;
        }
        World world = context.getWorld();
        BlockPos support = context.getBlockPos();
        Vec3d pos = new Vec3d(support.getX() + 0.5, context.getHitPos().y, support.getZ() + 0.5);
        Box box = Cushions.ENTITY.getDimensions().getBoxAt(pos);
        if (!world.getEntitiesByClass(CushionEntity.class, box, c -> true).isEmpty()) {
            return ActionResult.FAIL;
        }
        if (!world.isClient) {
            CushionEntity cushion = new CushionEntity(Cushions.ENTITY, world);
            cushion.setColor(color);
            float yaw = context.getPlayerYaw();
            cushion.refreshPositionAndAngles(pos.x, pos.y, pos.z, Math.round(yaw / 90.0F) * 90.0F, 0.0F);
            world.spawnEntity(cushion);
            world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BLOCK_WOOL_PLACE,
                    SoundCategory.BLOCKS, 1.0F, 0.9F);
            PlayerEntity player = context.getPlayer();
            context.getStack().decrementUnlessCreative(1, player);
        }
        return ActionResult.success(world.isClient);
    }
}
