package com.example.redstick;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Клиент просит сервер бросить бумеранг. */
public record ThrowPayload() implements CustomPayload {
    public static final CustomPayload.Id<ThrowPayload> ID =
            new CustomPayload.Id<>(Identifier.of(RedStickMod.MOD_ID, "throw"));
    public static final PacketCodec<RegistryByteBuf, ThrowPayload> CODEC = PacketCodec.unit(new ThrowPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
