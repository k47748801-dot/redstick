package com.example.redstick;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Клиент нажал Z: плюнуть. */
public record SpitPayload() implements CustomPayload {
    public static final CustomPayload.Id<SpitPayload> ID =
            new CustomPayload.Id<>(Identifier.of(RedStickMod.MOD_ID, "spit"));
    public static final PacketCodec<RegistryByteBuf, SpitPayload> CODEC = PacketCodec.unit(new SpitPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
