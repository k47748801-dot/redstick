package com.example.redstick;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;

/** Обычный экран сундука 6x9: 45 слотов на странице и нижний ряд с кнопками. */
public class BoxScreenHandler extends GenericContainerScreenHandler {
    private static final int PER_PAGE = 45;
    private static final int PAGES = (BoxItem.SIZE + PER_PAGE - 1) / PER_PAGE;
    private static final int PREV = 45;
    private static final int INFO = 49;
    private static final int NEXT = 53;

    private final ItemStack box;
    private final SimpleInventory view;
    private int page;

    public BoxScreenHandler(int syncId, PlayerInventory inventory, ItemStack box) {
        super(ScreenHandlerType.GENERIC_9X6, syncId, inventory, new SimpleInventory(54), 6);
        this.box = box;
        this.view = (SimpleInventory) getInventory();
        load();
    }

    // Сколько настоящих слотов на текущей странице
    private int pageSlots() {
        return Math.min(PER_PAGE, BoxItem.SIZE - page * PER_PAGE);
    }

    private boolean isLocked(int slot) {
        return slot >= pageSlots() && slot < 54;
    }

    private void load() {
        DefaultedList<ItemStack> items = BoxItem.read(box);
        for (int i = 0; i < 54; i++) {
            view.setStack(i, i < pageSlots() ? items.get(page * PER_PAGE + i) : button(Items.GRAY_STAINED_GLASS_PANE, Text.literal(" ")));
        }
        view.setStack(PREV, button(Items.ARROW, Text.translatable("redstick.box.prev")));
        view.setStack(INFO, button(Items.PAPER, Text.translatable("redstick.box.page", page + 1, PAGES)));
        view.setStack(NEXT, button(Items.ARROW, Text.translatable("redstick.box.next")));
    }

    private static ItemStack button(Item item, Text name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.CUSTOM_NAME, name);
        return stack;
    }

    private void save(PlayerEntity player) {
        if (player.getWorld().isClient || !canUse(player)) {
            return;
        }
        DefaultedList<ItemStack> items = BoxItem.read(box);
        for (int i = 0; i < pageSlots(); i++) {
            ItemStack stack = view.getStack(i);
            if (!stack.isEmpty() && !stack.getItem().canBeNested()) {
                view.setStack(i, ItemStack.EMPTY);
                player.getInventory().offerOrDrop(stack);
                stack = ItemStack.EMPTY;
            }
            items.set(page * PER_PAGE + i, stack.copy());
        }
        BoxItem.write(box, items);
    }

    @Override
    public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity player) {
        // Саму открытую коробку трогать нельзя
        if (slot >= 0 && slot < slots.size() && slots.get(slot).getStack() == box) {
            syncState();
            return;
        }
        if (action == SlotActionType.SWAP && (button == 40 ? player.getOffHandStack() : player.getInventory().getStack(button)) == box) {
            syncState();
            return;
        }
        if (isLocked(slot)) {
            if (action == SlotActionType.PICKUP && (slot == PREV || slot == NEXT)) {
                save(player);
                page = (page + (slot == NEXT ? 1 : PAGES - 1)) % PAGES;
                load();
            }
            syncState();
            return;
        }
        super.onSlotClick(slot, button, action, player);
        save(player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = slots.get(index);
        if (isLocked(index) || !slot.hasStack() || slot.getStack() == box) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        boolean moved = index < 54
                ? insertItem(stack, 54, slots.size(), true)
                : stack.getItem().canBeNested() && insertItem(stack, 0, pageSlots(), false);
        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }
        save(player);
        return moved ? stack.copy() : ItemStack.EMPTY;
    }

    @Override
    public boolean canInsertIntoSlot(ItemStack stack, Slot slot) {
        return !(slot.inventory == view && isLocked(slot.getIndex()));
    }

    @Override
    public boolean canInsertIntoSlot(Slot slot) {
        return !(slot.inventory == view && isLocked(slot.getIndex()));
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return player.isAlive() && (player.getMainHandStack() == box || player.getOffHandStack() == box);
    }
}
