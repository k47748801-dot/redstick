package com.example.redstick;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Клиент зажал или отпустил L: чесать затылок. */
public record ScratchPayload(boolean on) implements CustomPayload {
    public static final CustomPayload.Id<ScratchPayload> ID =
            new CustomPayload.Id<>(Identifier.of(RedStickMod.MOD_ID, "scratch"));
    public static final PacketCodec<RegistryByteBuf, ScratchPayload> CODEC =
            PacketCodecs.BOOL.xmap(ScratchPayload::new, ScratchPayload::on).cast();

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
