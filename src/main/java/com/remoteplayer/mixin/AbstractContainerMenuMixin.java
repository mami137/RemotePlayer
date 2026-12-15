package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import com.remoteplayer.server.TargetInventoryMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
//? if >=26.1 {
/*import net.minecraft.world.inventory.ContainerInput;
*///?} else {
import net.minecraft.world.inventory.ClickType;
//?}
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures any world container (Crafting Table, Chest, Furnace, Anvil, Enchanting Table, Villager, etc.)
 * opened while remotely controlling a player operates 100% on the controlled Target player's inventory,
 * XP levels, hotbar swaps, and position rather than the Controller's own body.
 */
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Unique
    private Player remoteplayer$resolveMenuActor(Player original) {
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        if (self instanceof TargetInventoryMenu || self == original.inventoryMenu) {
            return original;
        }
        if (original instanceof ServerPlayer controller
                && ControlSessionManager.getControlledEntity(controller) instanceof ServerPlayer target
                && target.isAlive()) {
            return target;
        }
        return original;
    }

    @ModifyVariable(
            method = "stillValid(Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/Block;)Z",
            at = @At("HEAD"),
            argsOnly = true
    )
    private static Player remoteplayer$checkDistanceFromControlledTarget(Player player) {
        if (player instanceof ServerPlayer controller
                && ControlSessionManager.getControlledEntity(controller) instanceof ServerPlayer target
                && target.isAlive()) {
            return target;
        }
        return player;
    }

    @ModifyVariable(method = "clicked", at = @At("HEAD"), argsOnly = true)
    private Player remoteplayer$useControlledTargetForClicks(Player player) {
        return remoteplayer$resolveMenuActor(player);
    }

    //? if >=26.1 {
    /*@Inject(method = "clicked", at = @At("TAIL"))
    private void remoteplayer$syncTargetHotbarAfterContainerClick(int slotId, int button, ContainerInput clickType, Player player, CallbackInfo ci) {
    *///?} else {
    @Inject(method = "clicked", at = @At("TAIL"))
    private void remoteplayer$syncTargetHotbarAfterContainerClick(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
    //?}
        if (player instanceof ServerPlayer sp) {
            if (ControlSessionManager.isAnyControlled(sp.getUUID())) {
                sp.inventoryMenu.broadcastChanges();
                ControlSessionManager.syncHotbarForTarget(sp);
            } else if (ControlSessionManager.getControlledEntity(sp) instanceof ServerPlayer target) {
                target.inventoryMenu.broadcastChanges();
                ControlSessionManager.syncHotbarForTarget(target);
            }
        }
    }

    @ModifyVariable(method = "removed", at = @At("HEAD"), argsOnly = true)
    private Player remoteplayer$returnCursorItemsToControlledTarget(Player player) {
        return remoteplayer$resolveMenuActor(player);
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void remoteplayer$syncTargetHotbarAfterClose(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer sp) {
            if (ControlSessionManager.isAnyControlled(sp.getUUID())) {
                sp.inventoryMenu.broadcastChanges();
                ControlSessionManager.syncHotbarForTarget(sp);
            } else if (ControlSessionManager.getControlledEntity(sp) instanceof ServerPlayer target) {
                target.inventoryMenu.broadcastChanges();
                ControlSessionManager.syncHotbarForTarget(target);
            }
        }
    }

    @ModifyVariable(method = "clearContainer", at = @At("HEAD"), argsOnly = true)
    private Player remoteplayer$returnGridItemsToControlledTarget(Player player) {
        return remoteplayer$resolveMenuActor(player);
    }
}
