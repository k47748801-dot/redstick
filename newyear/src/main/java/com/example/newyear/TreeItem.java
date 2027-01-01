package com.example.newyear;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class TreeItem extends Item {
    public TreeItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getSide() != Direction.UP || context.getPlayer() == null) {
            return ActionResult.PASS;
        }
        World world = context.getWorld();
        BlockPos base = context.getBlockPos().up();
        Vec3d pos = new Vec3d(base.getX() + 0.5, context.getHitPos().y, base.getZ() + 0.5);
        // ствол должен помещаться, и рядом не должно быть другой ёлки
        boolean room = world.getEntitiesByClass(TreeEntity.class,
                NewYearMod.TREE_ENTITY.getDimensions().getBoxAt(pos), t -> true).isEmpty();
        for (int y = 0; y < 5 && room; y++) {
            room = world.getBlockState(base.up(y)).getCollisionShape(world, base.up(y)).isEmpty();
        }
        if (!room) {
            if (world.isClient) {
                context.getPlayer().sendMessage(Text.translatable("newyear.no_room"), true);
            }
            return ActionResult.FAIL;
        }
        if (!world.isClient) {
            TreeEntity tree = new TreeEntity(NewYearMod.TREE_ENTITY, world);
            tree.refreshPositionAndAngles(pos.x, pos.y, pos.z, 0.0F, 0.0F);
            world.spawnEntity(tree);
            world.playSound(null, base, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 1.5F, 0.8F);
            context.getStack().decrementUnlessCreative(1, context.getPlayer());
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.newyear.tree.hint").formatted(Formatting.GRAY));
    }
}
