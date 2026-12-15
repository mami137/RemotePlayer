package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import com.remoteplayer.server.TargetInventoryMenu;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * - Blocks lagged ServerboundMovePlayerPackets from the controlled Target's background client from
 *   dragging the ServerPlayer backward during flight/sprinting, while preventing floating kicks.
 * - Redirects container interaction validity checks (container clicks, recipe book, enchanting/stonecutter
 *   buttons, anvil rename, villager trades) to check proximity from the controlled Target player's body.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @Shadow
    private boolean clientIsFloating;

    @Shadow
    private int aboveGroundTickCount;

    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$ignoreLaggedTargetClientMoveEchoes(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        if (this.player != null
                && ControlSessionManager.isAnyControlled(this.player.getUUID())
                && !ControlSessionManager.isMobControlled(this.player.getUUID())) {
            this.clientIsFloating = false;
            this.aboveGroundTickCount = 0;
            ci.cancel();
        }
    }

    @Redirect(
            method = {
                    "handleContainerClick",
                    "handlePlaceRecipe",
                    "handleContainerButtonClick",
                    "handleSetBeaconPacket"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;stillValid(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean remoteplayer$validateContainerActionFromTarget(AbstractContainerMenu menu, Player player) {
        if (!(menu instanceof TargetInventoryMenu)
                && player instanceof ServerPlayer controller
                && ControlSessionManager.getControlledEntity(controller) instanceof ServerPlayer target
                && target.isAlive()) {
            return menu.stillValid(target);
        }
        return menu.stillValid(player);
    }

    @Redirect(
            method = "handleRenameItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AnvilMenu;stillValid(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean remoteplayer$validateAnvilFromTarget(AnvilMenu menu, Player player) {
        if (player instanceof ServerPlayer controller
                && ControlSessionManager.getControlledEntity(controller) instanceof ServerPlayer target
                && target.isAlive()) {
            return menu.stillValid(target);
        }
        return menu.stillValid(player);
    }

    @Redirect(
            method = "handleSelectTrade",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/MerchantMenu;stillValid(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean remoteplayer$validateMerchantFromTarget(MerchantMenu menu, Player player) {
        if (player instanceof ServerPlayer controller
                && ControlSessionManager.getControlledEntity(controller) instanceof ServerPlayer target
                && target.isAlive()) {
            return menu.stillValid(target);
        }
        return menu.stillValid(player);
    }
}
