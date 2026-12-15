package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
//? if >=26.3 {
/*import net.minecraft.network.protocol.game.ClientboundSwingAnimationPacket;
*///?} else {
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
//?}
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Filters delayed server echoes on the main client thread:
 * - Suppresses duplicate block-place / block-break / throw sounds and level-event 2001 packets
 *   that ClientControlState already played at 0 ms on the Controller client.
 * - Mutes world sound packets on an unfocused background Target client (e.g. when testing with two
 *   Minecraft instances on the same PC) so Windows audio never plays delayed background echoes.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    //? if >=26.3 {
    /*@Inject(method = "handleSwingAnimation", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressDelayedArmSwingEcho263(ClientboundSwingAnimationPacket packet, CallbackInfo ci) {
        if (!Minecraft.getInstance().isSameThread()) {
            return;
        }
        if (ClientControlState.isControlling() && packet.entityId() == ClientControlState.getPartnerEntityId()) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "handleAnimate", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressDelayedArmSwingEcho(ClientboundAnimatePacket packet, CallbackInfo ci) {
        if (!Minecraft.getInstance().isSameThread()) {
            return;
        }
        if (ClientControlState.isControlling()
                && packet.getId() == ClientControlState.getPartnerEntityId()
                && (packet.getAction() == ClientboundAnimatePacket.SWING_MAIN_HAND
                || packet.getAction() == ClientboundAnimatePacket.SWING_OFF_HAND)) {
            ci.cancel();
        }
    }
    //?}

    @Inject(method = "handleSoundEvent", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressPredictedSoundEcho(ClientboundSoundPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread()) {
            return;
        }
        if (ClientControlState.isControlled() && !mc.isWindowActive()) {
            ci.cancel();
            return;
        }
        if (ClientControlState.isControlling()
                && ClientControlState.shouldSuppressServerSoundEcho(
                packet.getSound().value(),
                packet.getX(),
                packet.getY(),
                packet.getZ()
        )) {
            ci.cancel();
        }
    }

    @Inject(method = "handleSoundEntityEvent", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$muteUnfocusedControlledEntitySound(ClientboundSoundEntityPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread()) {
            return;
        }
        if (ClientControlState.isControlled() && !mc.isWindowActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "handleLevelEvent", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressPredictedBreakEventEcho(ClientboundLevelEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isSameThread()) {
            return;
        }
        if (ClientControlState.isControlling()
                && packet.getType() == 2001
                && ClientControlState.shouldSuppressServerBreakEventEcho(packet.getPos())) {
            ci.cancel();
        }
    }
}
