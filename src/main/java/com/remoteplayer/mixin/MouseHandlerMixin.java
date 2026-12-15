package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.client.ClientScreenHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts mouse rotation and scroll wheel during active remote control.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    //? if >=1.20.5 {
    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$onTurnPlayer(double movementTime, CallbackInfo ci) {
        handleTurnPlayer(ci);
    }
    //?} else {
    /*@Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$onTurnPlayer(CallbackInfo ci) {
        handleTurnPlayer(ci);
    }
    *///?}

    private void handleTurnPlayer(CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            if (ClientScreenHooks.currentScreen(this.minecraft) == null && this.minecraft.isWindowActive()) {
                double sensitivity = this.minecraft.options.sensitivity().get() * 0.6D + 0.2D;
                double scale = sensitivity * sensitivity * sensitivity * 8.0D;
                double dx = this.accumulatedDX * scale;
                double dy = this.accumulatedDY * scale;
                //? if >=1.21.9 {
                boolean invertY = this.minecraft.options.invertMouseY().get();
                //?} else {
                /*boolean invertY = this.minecraft.options.invertYMouse().get();
                *///?}
                if (invertY) {
                    dy = -dy;
                }
                ClientControlState.applyControllerMouseDelta(dx, dy);
            }
            this.accumulatedDX = 0.0D;
            this.accumulatedDY = 0.0D;
            ci.cancel();
        } else if (ClientControlState.isControlled()) {
            this.accumulatedDX = 0.0D;
            this.accumulatedDY = 0.0D;
            ci.cancel();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$onScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        //? if >=1.21.9 {
        long handle = this.minecraft.getWindow().handle();
        //?} else {
        /*long handle = this.minecraft.getWindow().getWindow();
        *///?}
        if (windowPointer != handle) {
            return;
        }
        if (ClientScreenHooks.currentScreen(this.minecraft) != null) {
            return;
        }
        if (ClientControlState.isControlling()) {
            ClientControlState.scrollControllerHotbar(yOffset);
            ci.cancel();
        } else if (ClientControlState.isControlled()) {
            ci.cancel();
        }
    }
}
