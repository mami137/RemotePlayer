package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import com.remoteplayer.server.TargetInventoryMenu;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Evaluates container proximity from the controlled Target player's body and mirrors private
 * chat messages (such as /msg whispers sent to/from Target) onto the Controller's HUD.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Redirect(
            method = {"tick", "doTick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;stillValid(Lnet/minecraft/world/entity/player/Player;)Z"
            )
    )
    private boolean remoteplayer$validateMenuFromTargetBody(AbstractContainerMenu menu, Player player) {
        if (!(menu instanceof TargetInventoryMenu)
                && player instanceof ServerPlayer controller
                && ControlSessionManager.getControlledEntity(controller) instanceof ServerPlayer target
                && target.isAlive()) {
            return menu.stillValid(target);
        }
        return menu.stillValid(player);
    }

    @Inject(method = "sendChatMessage", at = @At("TAIL"))
    private void remoteplayer$mirrorPrivateWhispersToController(
            OutgoingChatMessage message,
            boolean filterMaskEnabled,
            ChatType.Bound bound,
            CallbackInfo ci
    ) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        ServerPlayer controller = ControlSessionManager.getControllerOfTarget(self);
        if (controller != null && controller != self) {
            // Only mirror private/outgoing whispers (public chat is already sent to all players)
            //? if >=1.20.5 {
            String typeKey = bound.chatType().value().chat().translationKey();
            //?} else {
            /*String typeKey = bound.chatType().chat().translationKey();
            *///?}
            if (typeKey != null && !typeKey.equals("chat.type.text") && !typeKey.equals("chat.type.emote") && !typeKey.equals("chat.type.announcement")) {
                controller.sendSystemMessage(bound.decorate(message.content()));
            }
        }
    }
}
