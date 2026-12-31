package com.example.redstick;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BouncyArrowEntity extends PersistentProjectileEntity {
    private static final int LIMIT = 50;      // чтобы игра не зависла
    private static final double RANGE = 32;   // дальше стрела разворачивается назад
    private Vec3d home;

    public BouncyArrowEntity(EntityType<? extends BouncyArrowEntity> type, World world) {
        super(type, world);
    }

    public BouncyArrowEntity(LivingEntity owner, World world, ItemStack stack, ItemStack shotFrom) {
        super(RedStickMod.BOUNCY_ARROW_ENTITY, owner, world, stack, shotFrom);
    }

    @Override
    protected ItemStack getDefaultItemStack() {
        return new ItemStack(RedStickMod.BOUNCY_ARROW);
    }

    // Своя физика вместо обычной: стрела никогда не застревает и не останавливается
    @Override
    public void tick() {
        baseTick();
        if (home == null) {
            home = getPos();
            removeExtra();
        }
        Vec3d velocity = getVelocity();
        double vx = velocity.x, vy = velocity.y - 0.05, vz = velocity.z;

        double flat = Math.sqrt(vx * vx + vz * vz);
        if (flat > 1.2) {
            vx *= 1.2 / flat;
            vz *= 1.2 / flat;
        }
        vy = Math.max(-1.2, Math.min(1.2, vy));
        if ((getX() - home.x) * vx > 0 && Math.abs(getX() - home.x) > RANGE) vx = -vx;
        if ((getZ() - home.z) * vz > 0 && Math.abs(getZ() - home.z) > RANGE) vz = -vz;
        if (getY() < getWorld().getBottomY()) vy = 1.2;

        Vec3d pos = getPos();
        Vec3d step = new Vec3d(vx, vy, vz);
        double left = 1.0;
        for (int i = 0; i < 4 && left > 0.01; i++) {
            Vec3d target = pos.add(step.multiply(left));
            BlockHitResult wall = getWorld().raycast(new RaycastContext(pos, target,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
            if (wall.getType() == HitResult.Type.MISS) {
                hurt(pos, target);
                pos = target;
                break;
            }
            Vec3d point = wall.getPos();
            hurt(pos, point);
            left *= 1.0 - Math.min(1.0, pos.distanceTo(point) / Math.max(1.0E-6, pos.distanceTo(target)));
            Direction side = wall.getSide();
            pos = point.add(side.getOffsetX() * 0.05, side.getOffsetY() * 0.05, side.getOffsetZ() * 0.05);
            step = switch (side.getAxis()) {
                case X -> new Vec3d(-step.x, step.y, step.z);
                // От пола всегда отскакивает достаточно высоко
                case Y -> new Vec3d(step.x, side == Direction.UP ? Math.max(0.6, -step.y) : -Math.abs(step.y), step.z);
                case Z -> new Vec3d(step.x, step.y, -step.z);
            };
            playSound(SoundEvents.BLOCK_SLIME_BLOCK_HIT, 0.5F, 1.4F);
        }
        setPosition(pos);
        setVelocity(step);
        double horizontal = step.horizontalLength();
        prevYaw = getYaw();
        prevPitch = getPitch();
        setYaw((float) Math.toDegrees(Math.atan2(step.x, step.z)));
        setPitch((float) Math.toDegrees(Math.atan2(step.y, horizontal)));
    }

    // Урон всем мобам рядом с траекторией, даже если задела чуть-чуть
    private void hurt(Vec3d from, Vec3d to) {
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        Box path = new Box(from, to).expand(0.6);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, path,
                e -> e.isAlive() && !(e instanceof PlayerEntity))) {
            target.damage(getDamageSources().arrow(this, getOwner()), 6.0F);
        }
    }

    private void removeExtra() {
        if (getWorld() instanceof ServerWorld world) {
            List<BouncyArrowEntity> all = new ArrayList<>(
                    world.getEntitiesByType(RedStickMod.BOUNCY_ARROW_ENTITY, e -> true));
            all.sort(Comparator.comparingInt((BouncyArrowEntity e) -> e.age).reversed());
            for (int i = 0; i < all.size() - LIMIT; i++) {
                all.get(i).discard();
            }
        }
    }

    // Присядь и коснись стрелы, чтобы забрать её
    @Override
    public void onPlayerCollision(PlayerEntity player) {
        if (!getWorld().isClient && player.isSneaking() && age > 10) {
            if (!player.isCreative()) {
                player.getInventory().offerOrDrop(getDefaultItemStack());
            }
            discard();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (home != null) {
            nbt.putDouble("HomeX", home.x);
            nbt.putDouble("HomeY", home.y);
            nbt.putDouble("HomeZ", home.z);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("HomeX")) {
            home = new Vec3d(nbt.getDouble("HomeX"), nbt.getDouble("HomeY"), nbt.getDouble("HomeZ"));
        }
    }
}
