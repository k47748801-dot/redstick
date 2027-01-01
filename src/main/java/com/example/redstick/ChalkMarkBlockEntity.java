package com.example.redstick;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Рисунок: по сетке 16x16 на каждую из шести сторон, 0 — пусто, иначе номер цвета. */
public class ChalkMarkBlockEntity extends BlockEntity {
    private final byte[][] faces = new byte[6][];

    public ChalkMarkBlockEntity(BlockPos pos, BlockState state) {
        super(Chalk.MARK_ENTITY, pos, state);
    }

    public byte[] getFace(Direction face) {
        return faces[face.getId()];
    }

    public boolean paint(Direction face, int a, int b, int color) {
        int i = Math.max(0, Math.min(15, b)) * 16 + Math.max(0, Math.min(15, a));
        if (faces[face.getId()] == null) {
            faces[face.getId()] = new byte[256];
        }
        if (faces[face.getId()][i] == color) {
            return false;
        }
        faces[face.getId()][i] = (byte) color;
        return true;
    }

    public void clear(Direction face) {
        faces[face.getId()] = null;
        sync();
    }

    public boolean isEmpty() {
        for (byte[] face : faces) {
            if (face != null) {
                return false;
            }
        }
        return true;
    }

    /** Сохранить и отправить игрокам. */
    public void sync() {
        markDirty();
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.writeNbt(nbt, lookup);
        for (int i = 0; i < 6; i++) {
            if (faces[i] != null) {
                nbt.putByteArray("face" + i, faces[i].clone());
            }
        }
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.readNbt(nbt, lookup);
        for (int i = 0; i < 6; i++) {
            byte[] data = nbt.getByteArray("face" + i);
            faces[i] = data.length == 256 ? data.clone() : null;
        }
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup lookup) {
        return createNbt(lookup);
    }
}
