package com.example.redstick;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class ChalkItem extends Item {
    private final int color;
    /** Куда игрок смотрел в прошлый тик: чтобы линия не рвалась при быстром движении. */
    private final Map<PlayerEntity, Vec3d[]> last = new WeakHashMap<>();

    public ChalkItem(int color, Settings settings) {
        super(settings);
        this.color = color;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getPlayer() == null) {
            return ActionResult.PASS;
        }
        context.getPlayer().setCurrentHand(context.getHand());
        return ActionResult.CONSUME;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!(world instanceof ServerWorld server) || !(user instanceof PlayerEntity player)
                || !player.canModifyBlocks()) {
            return;
        }
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d[] before = remainingUseTicks >= getMaxUseTime(stack, user) ? null : last.get(player);
        last.put(player, new Vec3d[]{eye, look});

        int steps = 1;
        if (before != null) {
            double move = before[1].distanceTo(look) * 5.0 + before[0].distanceTo(eye);
            steps = Math.max(1, Math.min(200, (int) Math.ceil(move / 0.03)));
        }
        Set<ChalkMarkBlockEntity> changed = new HashSet<>();
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3d from = before == null ? eye : before[0].lerp(eye, t);
            Vec3d dir = before == null ? look : before[1].lerp(look, t).normalize();
            paint(server, player, from, dir, changed);
        }
        for (ChalkMarkBlockEntity mark : changed) {
            mark.sync();
        }
        if (!changed.isEmpty() && remainingUseTicks % 4 == 0) {
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_SAND_HIT,
                    SoundCategory.PLAYERS, 0.5F, 1.6F);
        }
    }

    private void paint(ServerWorld world, PlayerEntity player, Vec3d from, Vec3d dir,
                       Set<ChalkMarkBlockEntity> changed) {
        Vec3d to = from.add(dir.multiply(player.getBlockInteractionRange()));
        BlockHitResult hit = world.raycast(new RaycastContext(from, to,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos support = hit.getBlockPos();
        Direction side = hit.getSide();
        BlockPos pos = support.offset(side);
        if (!world.getBlockState(support).isSideSolidFullSquare(world, support, side)
                || !world.canPlayerModifyAt(player, pos)) {
            return;
        }
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(Chalk.MARK)) {
            if (!state.isAir()) {
                return;
            }
            world.setBlockState(pos, Chalk.MARK.getDefaultState());
        }
        if (world.getBlockEntity(pos) instanceof ChalkMarkBlockEntity mark) {
            Vec3d p = hit.getPos().subtract(pos.getX(), pos.getY(), pos.getZ());
            Direction face = side.getOpposite();
            double a = face.getAxis() == Direction.Axis.X ? p.z : p.x;
            double b = face.getAxis() == Direction.Axis.Y ? p.z : p.y;
            if (mark.paint(face, (int) (a * 16), (int) (b * 16), color)) {
                changed.add(mark);
            }
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.chalk.hint").formatted(Formatting.GRAY));
    }
}
