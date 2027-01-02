package com.example.eternalrgb;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class EternalRgbMod implements ModInitializer {
    /** По этому модификатору клиент понимает, что моба надо искажать (значение — сила искажения). */
    public static final Identifier MARK = Identifier.of("eternalrgb", "rgb");
    /** Длина звука из видео: 2,9 секунды. */
    private static final int DURATION = 59;

    public static final SoundEvent SOUND = Registry.register(
            Registries.SOUND_EVENT, MARK, SoundEvent.of(MARK));
    public static final Item ETERNAL_RGB = Registry.register(
            Registries.ITEM, Identifier.of("eternalrgb", "eternalrgb"),
            new RgbItem(new Item.Settings().maxCount(1)));

    private static final List<Victim> ACTIVE = new ArrayList<>();

    private static final class Victim {
        final MobEntity mob;
        final PlayerEntity player;
        final Vec3d pos;
        final boolean hadNoAi;
        int age;

        Victim(MobEntity mob, PlayerEntity player) {
            this.mob = mob;
            this.player = player;
            this.pos = mob.getPos();
            this.hadNoAi = mob.isAiDisabled();
        }
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(ETERNAL_RGB));
        ServerTickEvents.END_SERVER_TICK.register(server -> ACTIVE.removeIf(EternalRgbMod::tick));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> ACTIVE.clear());
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player.isSpectator() || !player.getStackInHand(hand).isOf(ETERNAL_RGB)
                    || !(entity instanceof MobEntity mob) || !mob.isAlive()) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld server && ACTIVE.stream().noneMatch(v -> v.mob == mob)) {
                ACTIVE.add(new Victim(mob, player));
                mob.setAiDisabled(true);
                server.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SOUND, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient);
        });
    }

    private static boolean tick(Victim v) {
        MobEntity mob = v.mob;
        if (mob.isRemoved() || !mob.isAlive() || !(mob.getWorld() instanceof ServerWorld world)) {
            return true;
        }
        // крипер не должен взорваться
        if (mob instanceof CreeperEntity creeper) {
            creeper.setFuseSpeed(-1);
        }
        EntityAttributeInstance scale = mob.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
        if (scale != null) {
            scale.removeModifier(MARK);
        }
        if (++v.age < DURATION) {
            float power = v.age / (float) DURATION;
            if (scale != null) {
                scale.addTemporaryModifier(new EntityAttributeModifier(MARK, 0.001 + power * 0.05,
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            // медленно всплывает и покачивается
            mob.requestTeleport(v.pos.x + Math.sin(v.age * 0.5) * 0.15 * power, v.pos.y + power * 0.6,
                    v.pos.z + Math.cos(v.age * 0.5) * 0.15 * power);
            for (int i = 0; i < 3; i++) {
                int rgb = MathHelper.hsvToRgb((v.age * 0.05F + i / 3.0F) % 1.0F, 1.0F, 1.0F);
                Vector3f color = new Vector3f(((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
                world.spawnParticles(new DustParticleEffect(color, 1.2F), mob.getX(), mob.getBodyY(0.5), mob.getZ(),
                        6, 0.5, 0.6, 0.5, 0);
            }
            return false;
        }
        mob.setAiDisabled(v.hadNoAi);
        mob.timeUntilRegen = 0;
        mob.damage(world.getDamageSources().playerAttack(v.player), Float.MAX_VALUE);
        if (mob.isDead()) {
            mob.discard();
        }
        return true;
    }
}
