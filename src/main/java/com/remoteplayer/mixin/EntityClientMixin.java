package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Enables vanilla ground landing reset (Block#updateEntityMovementAfterFallOn) on the locally
 * predicted camera entity so downward velocity never accumulates while walking on blocks.
 */
@Mixin(Entity.class)
public abstract class EntityClientMixin {
    @Shadow
    public abstract Level level();

    //? if >=1.21.5 {
    @Inject(method = "canSimulateMovement", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$enableGroundLandingResetOnCameraEntity(CallbackInfoReturnable<Boolean> cir) {
        if (this.level().isClientSide()
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            cir.setReturnValue(true);
        }
    }
    //?} else {
    /*@Inject(method = "isControlledByLocalInstance", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$enableGroundLandingResetOnCameraEntity(CallbackInfoReturnable<Boolean> cir) {
        if (this.level().isClientSide()
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            cir.setReturnValue(true);
        }
    }
    *///?}
}
