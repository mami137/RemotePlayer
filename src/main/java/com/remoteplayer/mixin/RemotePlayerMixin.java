package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces RemotePlayer's passive interpolation-only aiStep with 0 ms client-side predicted
 * vanilla player physics, view-bobbing walk distance, and smooth hand bobbing.
 */
@Mixin(RemotePlayer.class)
public abstract class RemotePlayerMixin extends AbstractClientPlayer {
    private RemotePlayerMixin(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, gameProfile);
    }

    //? if >=26.3 {
    /*@Override
    protected boolean isLocalClientAuthoritative() {
        if (this.level().isClientSide()
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            return true;
        }
        return super.isLocalClientAuthoritative();
    }
    *///?} elif >=1.21.5 {
    @Override
    public boolean canSimulateMovement() {
        if (this.level().isClientSide()
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            return true;
        }
        return super.canSimulateMovement();
    }
    //?}

    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$predictControlledPlayerMovement(CallbackInfo ci) {
        if (ClientControlState.isControlling() && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            ClientControlState.predictControlledPlayerStep((RemotePlayer) (Object) this);
            //? if >=26.3 {
            /*if (this.onGround() && !this.isSwimming() && !this.isPassenger()) {
                float stepHoriz = (float) Math.hypot(this.getX() - this.xo, this.getZ() - this.zo);
                this.addWalkedDistance(stepHoriz * 0.6F);
            }
            this.updateBob();
            *///?} elif >=1.21.9 {
            if (this.onGround() && !this.isSwimming() && !this.isPassenger()) {
                float stepHoriz = (float) Math.hypot(this.getX() - this.xo, this.getZ() - this.zo);
                this.addWalkedDistance(stepHoriz * 0.6F);
            }
            this.updateSwingTime();
            this.updateBob();
            //?} else {
            /*this.updateSwingTime();
            this.oBob = this.bob;
            float targetBob = (!this.onGround() || this.isDeadOrDying() || this.isSwimming())
                    ? 0.0F
                    : Math.min(0.1F, (float) this.getDeltaMovement().horizontalDistance());
            this.bob += (targetBob - this.bob) * 0.4F;
            *///?}
            ci.cancel();
        }
    }
}
