package com.example.redstick;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public class AirFryerBlockEntity extends BlockEntity {
    private static final int FRYER_TIME = 140;        // 7 секунд
    private static final int MICROWAVE_TIME = 12000;  // 10 минут

    private ItemStack food = ItemStack.EMPTY;
    private int time;
    private boolean ready;

    public AirFryerBlockEntity(BlockPos pos, BlockState state) {
        super(RedStickMod.AIR_FRYER_ENTITY, pos, state);
    }

    public ItemStack getFood() {
        return food;
    }

    // Что получится после жарки (или пусто, если жарить нечего)
    private ItemStack cooked(ItemStack raw) {
        var input = new SingleStackRecipeInput(raw);
        ItemStack result = world.getRecipeManager().getFirstMatch(RecipeType.SMELTING, input, world)
                .map(entry -> entry.value().craft(input, world.getRegistryManager()))
                .orElse(ItemStack.EMPTY);
        return result.contains(DataComponentTypes.FOOD) ? result : ItemStack.EMPTY;
    }

    public void use(PlayerEntity player) {
        BlockState state = getCachedState();
        if (time > 0) {
            if (player.isSneaking()) {
                // Отмена: еда остаётся сырой
                time = 0;
                ready = false;
                world.setBlockState(pos, state.with(AirFryerBlock.OPEN, true).with(AirFryerBlock.LIT, false), Block.NOTIFY_ALL);
                changed();
            } else {
                int seconds = (time + 19) / 20;
                String left = String.format("%d:%02d", seconds / 60, seconds % 60);
                player.sendMessage(Text.translatable("redstick.air_fryer.wait", left), true);
            }
            return;
        }
        if (!state.get(AirFryerBlock.OPEN)) {
            setOpen(true);
            return;
        }
        ItemStack held = player.getStackInHand(Hand.MAIN_HAND);
        if (food.isEmpty()) {
            if (held.isEmpty()) {
                setOpen(false);
            } else if (held.contains(DataComponentTypes.FOOD) || !cooked(held).isEmpty()) {
                food = held.copy();
                if (!player.isCreative()) {
                    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                }
                ready = false;
                sound(SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM);
                player.sendMessage(Text.translatable("redstick.air_fryer.put"), true);
                changed();
            } else {
                player.sendMessage(Text.translatable("redstick.air_fryer.food"), true);
            }
        } else if (ready || player.isSneaking()) {
            // Забираем готовое (или сырое с Shift)
            player.getInventory().offerOrDrop(food);
            food = ItemStack.EMPTY;
            ready = false;
            sound(SoundEvents.ENTITY_ITEM_PICKUP);
            changed();
        } else {
            time = isMicrowave() ? MICROWAVE_TIME : FRYER_TIME;
            world.setBlockState(pos, state.with(AirFryerBlock.OPEN, false).with(AirFryerBlock.LIT, true), Block.NOTIFY_ALL);
            sound(SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE);
            changed();
        }
    }

    public void tick() {
        if (time <= 0 || !(world instanceof ServerWorld server)) {
            return;
        }
        time--;
        markDirty();
        if (time % (isMicrowave() ? 60 : 20) == 0) {
            sound(SoundEvents.BLOCK_BLASTFURNACE_FIRE_CRACKLE);
        }
        if (time % 5 == 0 && !isMicrowave()) {
            server.spawnParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    2, 0.15, 0.05, 0.15, 0.01);
        }
        if (time == 0) {
            ItemStack result = cooked(food);
            if (!result.isEmpty()) {
                food = result.copyWithCount(Math.min(result.getMaxCount(), food.getCount() * result.getCount()));
            }
            ready = true;
            // Корзина аэрогриля выдвигается сама, дверца микроволновки остаётся закрытой
            world.setBlockState(pos, getCachedState().with(AirFryerBlock.OPEN, !isMicrowave()).with(AirFryerBlock.LIT, false),
                    Block.NOTIFY_ALL);
            sound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value());
            changed();
        }
    }

    public boolean isMicrowave() {
        return getCachedState().isOf(RedStickMod.MICROWAVE);
    }

    private void setOpen(boolean open) {
        world.setBlockState(pos, getCachedState().with(AirFryerBlock.OPEN, open), Block.NOTIFY_ALL);
        sound(open ? SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN : SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE);
    }

    private void sound(SoundEvent event) {
        world.playSound(null, pos, event, SoundCategory.BLOCKS, 0.8F, 1.0F);
    }

    private void changed() {
        markDirty();
        world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        if (!food.isEmpty()) {
            nbt.put("Food", food.encode(registries));
        }
        nbt.putInt("Time", time);
        nbt.putBoolean("Ready", ready);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        food = ItemStack.fromNbtOrEmpty(registries, nbt.getCompound("Food"));
        time = nbt.getInt("Time");
        ready = nbt.getBoolean("Ready");
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return createNbt(registries);
    }
}
