package com.example.redstick;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

import java.util.List;

public class BoxItem extends Item {
    public static final int SIZE = 254;

    public BoxItem(Settings settings) {
        super(settings);
    }

    public static DefaultedList<ItemStack> read(ItemStack box) {
        DefaultedList<ItemStack> items = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
        box.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).copyTo(items);
        return items;
    }

    public static void write(ItemStack box, List<ItemStack> items) {
        box.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(items));
    }

    // Коробку нельзя положить в коробку или шалкер
    @Override
    public boolean canBeNested() {
        return false;
    }

    // Клик по коробке предметом в инвентаре
    @Override
    public boolean onClicked(ItemStack box, ItemStack cursor, Slot slot, ClickType clickType,
                             PlayerEntity player, StackReference cursorReference) {
        if (cursor.isEmpty() || box.getCount() != 1 || !slot.canTakePartial(player)) {
            return false;
        }
        if (!cursor.getItem().canBeNested()) {
            return true;
        }
        DefaultedList<ItemStack> items = read(box);
        int wanted = clickType == ClickType.LEFT ? cursor.getCount() : 1;
        int left = wanted;
        for (ItemStack stored : items) {
            if (left > 0 && !stored.isEmpty() && ItemStack.areItemsAndComponentsEqual(stored, cursor)) {
                int moved = Math.min(left, stored.getMaxCount() - stored.getCount());
                if (moved > 0) {
                    stored.increment(moved);
                    left -= moved;
                }
            }
        }
        for (int i = 0; i < SIZE && left > 0; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, cursor.copyWithCount(left));
                left = 0;
            }
        }
        if (left < wanted) {
            write(box, items);
            cursor.decrement(wanted - left);
            player.playSound(SoundEvents.ITEM_BUNDLE_INSERT, 0.8F, 1.0F);
        }
        return true;
    }

    // Shift + ПКМ открывает коробку
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack box = user.getStackInHand(hand);
        if (!user.isSneaking() || box.getCount() != 1) {
            return TypedActionResult.pass(box);
        }
        if (!world.isClient) {
            user.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, inventory, player) -> new BoxScreenHandler(syncId, inventory, box),
                    box.getName()));
        }
        return TypedActionResult.success(box, world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        long used = read(stack).stream().filter(s -> !s.isEmpty()).count();
        tooltip.add(Text.literal(used + " / " + SIZE).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("item.redstick.box.hint").formatted(Formatting.DARK_GRAY));
    }
}
