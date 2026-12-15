package com.remoteplayer.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Live 36-slot Container wrapper bound strictly to a Target player's 36 inventory slots
 * using Minecraft's natural visual layout:
 * - Top 3 rows (slots 0..26)  -> Main Inventory (inv[9..35])
 * - Bottom row (slots 27..35) -> Hotbar (inv[0..8])
 * Armor slots (36..39) are excluded so non-armor items can never be equipped by mistake.
 */
public final class TargetInventoryContainer implements Container {
    private static final int CONTAINER_SIZE = 36;
    private final ServerPlayer target;

    public TargetInventoryContainer(ServerPlayer target) {
        this.target = target;
    }

    private Inventory inv() {
        return target.getInventory();
    }

    private static int toPlayerSlot(int menuSlot) {
        if (menuSlot < 0 || menuSlot >= CONTAINER_SIZE) {
            return -1;
        }
        // Bottom row (27..35) -> Hotbar (0..8); Top 3 rows (0..26) -> Main Inventory (9..35)
        return menuSlot >= 27 ? (menuSlot - 27) : (menuSlot + 9);
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < CONTAINER_SIZE; i++) {
            if (!inv().getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        int invSlot = toPlayerSlot(slot);
        return invSlot >= 0 ? inv().getItem(invSlot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        int invSlot = toPlayerSlot(slot);
        if (invSlot < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = inv().removeItem(invSlot, amount);
        setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        int invSlot = toPlayerSlot(slot);
        if (invSlot < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = inv().removeItemNoUpdate(invSlot);
        setChanged();
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        int invSlot = toPlayerSlot(slot);
        if (invSlot < 0) {
            return;
        }
        inv().setItem(invSlot, stack);
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return toPlayerSlot(slot) >= 0;
    }

    @Override
    public void setChanged() {
        inv().setChanged();
        target.inventoryMenu.sendAllDataToRemote();
        target.inventoryMenu.broadcastChanges();
        ControlSessionManager.syncHotbarForTarget(target);
    }

    @Override
    public boolean stillValid(Player viewer) {
        return target.isAlive() && !target.hasDisconnected() && ControlSessionManager.isControlling(viewer.getUUID(), target.getUUID());
    }

    @Override
    public void clearContent() {
        // Intentionally no-op to prevent accidental full inventory wipe
    }
}
