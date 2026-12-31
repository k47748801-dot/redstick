package com.example.redstick;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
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
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HammockItem extends Item {
    private record First(GlobalPos pos) {}

    private static final Map<UUID, First> FIRST = new HashMap<>();

    public HammockItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.hammock.hint").formatted(Formatting.GRAY));
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        if (world.isClient || player == null) {
            return ActionResult.success(world.isClient);
        }
        Direction side = context.getSide();
        if (side.getAxis().isVertical()) {
            return say(player, "side");
        }
        BlockPos end = context.getBlockPos().offset(side);
        First first = FIRST.get(player.getUuid());
        if (first == null || first.pos().dimension() != world.getRegistryKey()) {
            FIRST.put(player.getUuid(), new First(GlobalPos.create(world.getRegistryKey(), end)));
            return say(player, "first");
        }
        FIRST.remove(player.getUuid());
        BlockPos start = first.pos().pos();
        int dx = end.getX() - start.getX();
        int dz = end.getZ() - start.getZ();
        int length = Math.abs(dx) + Math.abs(dz) + 1;
        if (start.getY() != end.getY() || (dx != 0 && dz != 0) || length < 2 || length > 12) {
            return say(player, "line");
        }
        Direction facing = dx > 0 ? Direction.EAST : dx < 0 ? Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
        for (int i = 0; i < length; i++) {
            BlockPos pos = start.offset(facing, i);
            if (!world.getBlockState(pos).isReplaceable() || !world.canPlayerModifyAt(player, pos)) {
                return say(player, "busy");
            }
        }
        for (int i = 0; i < length; i++) {
            BlockState state = RedStickMod.HAMMOCK.getDefaultState()
                    .with(HammockBlock.FACING, facing)
                    .with(HammockBlock.PART, i == 0 ? HammockPart.START : i == length - 1 ? HammockPart.END : HammockPart.MIDDLE);
            // Без обновления соседей, пока гамак не собран целиком
            world.setBlockState(start.offset(facing, i), state, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        world.playSound(null, end, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
        context.getStack().decrementUnlessCreative(1, player);
        return ActionResult.SUCCESS;
    }

    private static ActionResult say(PlayerEntity player, String key) {
        player.sendMessage(Text.translatable("redstick.hammock." + key), true);
        return ActionResult.SUCCESS;
    }
}
