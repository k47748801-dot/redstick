package com.example.redstick;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.WeakHashMap;

public final class Spit {
    // Не чаще двух раз в секунду
    private static final Map<ServerPlayerEntity, Integer> LAST = new WeakHashMap<>();

    public static void spit(ServerPlayerEntity player) {
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        Integer last = LAST.get(player);
        if (last != null && player.age - last < 10) {
            return;
        }
        LAST.put(player, player.age);

        Vec3d look = player.getRotationVec(1.0F);
        LlamaSpitEntity spit = new LlamaSpitEntity(EntityType.LLAMA_SPIT, player.getWorld());
        spit.setOwner(player);
        spit.setPosition(player.getX() + look.x * 0.4, player.getEyeY() - 0.2 + look.y * 0.4,
                player.getZ() + look.z * 0.4);
        spit.setVelocity(look.x, look.y, look.z, 1.2F, 4.0F);
        player.getWorld().spawnEntity(spit);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_LLAMA_SPIT, SoundCategory.PLAYERS, 1.0F, 1.1F);
    }
}
