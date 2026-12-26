package com.zg.natural_transmute.common.items.capability;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

@AllArgsConstructor
public class WrappedSingleSlotItemHandler implements IItemHandler, IItemHandlerModifiable {
    private final IItemHandlerModifiable handler;
    @Getter
    private final int innerSlot;
    @Getter
    private final boolean isInsertMode;
    @Nullable
    private final Predicate<ItemStack> filter;

    private void isSlotValid(int slot) {
        if (slot != 0) {
            throw new IllegalArgumentException("We have only slot 0, but got " + slot);
        }
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        isSlotValid(slot);
        return handler.getStackInSlot(innerSlot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        isSlotValid(slot);
        handler.setStackInSlot(innerSlot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!isItemValid(slot, stack)) {
            return stack;
        }
        isSlotValid(slot);

        return handler.insertItem(innerSlot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        if (isInsertMode) {
            return ItemStack.EMPTY;
        }
        isSlotValid(slot);
        return handler.extractItem(innerSlot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        isSlotValid(slot);
        return handler.getSlotLimit(innerSlot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        isSlotValid(slot);
        return isInsertMode
            && (filter == null || filter.test(stack))
            && handler.isItemValid(innerSlot, stack);
    }
}
