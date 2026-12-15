package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reconciles the controlled Target player's LocalPlayer position right after LocalPlayer#aiStep()
 * and immediately before LocalPlayer#tick() sends ServerboundMovePlayerPacket to the server.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "aiStep", at = @At("TAIL"))
    private void remoteplayer$reconcileControlledTarget(CallbackInfo ci) {
        if (ClientControlState.isControlled()) {
            ClientControlState.reconcileTargetAfterAiStep((LocalPlayer) (Object) this);
        }
    }
}
