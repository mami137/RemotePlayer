package com.remoteplayer.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
//? if >=26.1 {
/*import net.minecraft.world.inventory.ContainerInput;
*///?} else {
import net.minecraft.world.inventory.ClickType;
//?}
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side 4-row menu wrapping a Target player's 36 inventory slots.
 * - MK-I & MK-II (allowSelfTransfer = false): Controller can rearrange slots and drop items
 *   inside the Target's inventory, but cannot transfer items into or out of their own inventory.
 * - MK-III & MK-IV (allowSelfTransfer = true): Full bidirectional item transfer allowed.
 */
public final class TargetInventoryMenu extends ChestMenu {
    private static final int TARGET_SLOT_COUNT = 36;
    private final ServerPlayer target;
    private final boolean allowSelfTransfer;

    public TargetInventoryMenu(
            int containerId,
            Inventory viewerInventory,
            Container targetContainer,
            ServerPlayer target,
            boolean allowSelfTransfer
    ) {
        super(MenuType.GENERIC_9x4, containerId, viewerInventory, targetContainer, 4);
        this.target = target;
        this.allowSelfTransfer = allowSelfTransfer;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!allowSelfTransfer) {
            return ItemStack.EMPTY;
        }
        return super.quickMoveStack(player, index);
    }

    //? if >=26.1 {
    /*@Override
    public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
        if (!allowSelfTransfer) {
            if (slotId >= TARGET_SLOT_COUNT) {
                return;
            }
            if (clickType == ContainerInput.SWAP || clickType == ContainerInput.QUICK_MOVE || clickType == ContainerInput.PICKUP_ALL) {
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }
    *///?} else {
    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!allowSelfTransfer) {
            // Block any interaction with the Controller's own bottom inventory slots (36..71)
            if (slotId >= TARGET_SLOT_COUNT) {
                return;
            }
            // Block hotbar-number swap (would swap with Controller's hotbar), shift-click, and double-click gather
            if (clickType == ClickType.SWAP || clickType == ClickType.QUICK_MOVE || clickType == ClickType.PICKUP_ALL) {
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }
    //?}

    @Override
    public void removed(Player player) {
        if (!allowSelfTransfer) {
            // Prevent item stealing by holding an item on the cursor and pressing ESC
            ItemStack carried = this.getCarried();
            if (!carried.isEmpty()) {
                this.setCarried(ItemStack.EMPTY);
                if (target.isAlive() && !target.hasDisconnected()) {
                    if (!target.getInventory().add(carried)) {
                        //? if >=26.3 {
                        /*target.drop(carried, false, net.minecraft.util.Prediction.SERVER_ONLY);
                        *///?} else {
                        target.drop(carried, false);
                        //?}
                    }
                    target.inventoryMenu.broadcastChanges();
                }
            }
        }
        super.removed(player);
    }
}
