package com.example.redstick;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.List;

public class PistolItem extends Item {
    private static final double RANGE = 60;

    public PistolItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.redstick.pistol.hint").formatted(Formatting.GRAY));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND) {
            return TypedActionResult.pass(stack);
        }
        user.getItemCooldownManager().set(this, 8);
        if (world instanceof ServerWorld server) {
            shoot(server, user);
        }
        return TypedActionResult.consume(stack);
    }

    private void shoot(ServerWorld world, PlayerEntity user) {
        Vec3d start = user.getEyePos();
        Vec3d look = user.getRotationVec(1.0F);
        HitResult wall = world.raycast(new RaycastContext(start, start.add(look.multiply(RANGE)),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
        Vec3d end = wall.getPos();
        EntityHitResult hit = ProjectileUtil.raycast(user, start, end,
                user.getBoundingBox().stretch(end.subtract(start)).expand(1.0),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator(),
                start.squaredDistanceTo(end));
        if (hit != null) {
            Entity target = hit.getEntity();
            end = hit.getPos();
            target.damage(world.getDamageSources().playerAttack(user), 8.0F);
            world.spawnParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 8, 0.1, 0.1, 0.1, 0.2);
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.5F, 2.0F);
        // След пули
        double length = start.distanceTo(end);
        for (double d = 1.2; d < length; d += 1.5) {
            Vec3d p = start.add(look.multiply(d));
            world.spawnParticles(ParticleTypes.SMOKE, p.x, p.y - 0.15, p.z, 1, 0, 0, 0, 0);
        }
    }
}
