package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Camera;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
*///?} else {
import net.minecraft.world.level.Level;
//?}
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies client-side predicted camera rotation (0 ms latency, full frame rate)
 * whenever the local player is remotely controlling another player or mob.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    //? if >=1.21 {
    @Shadow
    protected abstract void move(float zoom, float dy, float dx);

    @Shadow
    private float getMaxZoom(float maxZoom) {
        return maxZoom;
    }
    //?} else {
    /*@Shadow
    protected abstract void move(double zoom, double dy, double dx);

    @Shadow
    private double getMaxZoom(double maxZoom) {
        return maxZoom;
    }
    *///?}

    @Shadow
    private float eyeHeight;

    @Shadow
    private float eyeHeightOld;

    //? if >=26.1 {
    /*@Shadow
    private Entity entity;

    @Shadow
    private boolean detached;

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void remoteplayer$instantPredictedRotation26(float partialTick, CallbackInfo ci) {
        boolean mirrored = Minecraft.getInstance().options.getCameraType().isMirrored();
        remoteplayer$applyPredictedCamera(this.entity, this.detached, mirrored, partialTick);
    }
    *///?} else {
    @Inject(method = "setup", at = @At("TAIL"))
    private void remoteplayer$instantPredictedRotation(
            Level level,
            Entity entity,
            boolean detached,
            boolean mirrored,
            float partialTick,
            CallbackInfo ci
    ) {
        remoteplayer$applyPredictedCamera(entity, detached, mirrored, partialTick);
    }
    //?}

    @Unique
    private void remoteplayer$applyPredictedCamera(Entity target, boolean isDetached, boolean isMirrored, float partialTick) {
        if (!ClientControlState.isControlling() || target == null) {
            return;
        }

        // Poll WASD/Space/Shift at full frame rate (60-240 FPS) so key presses dispatch with <5ms delay
        ClientControlState.pollFrameMovementChanges();

        float yaw = ClientControlState.getControllerYaw();
        float pitch = ClientControlState.getControllerPitch();

        double x = Mth.lerp(partialTick, target.xo, target.getX());
        double y = Mth.lerp(partialTick, target.yo, target.getY()) + Mth.lerp(partialTick, this.eyeHeightOld, this.eyeHeight);
        double z = Mth.lerp(partialTick, target.zo, target.getZ());

        if (isDetached) {
            this.setPosition(x, y, z);
            if (isMirrored) {
                this.setRotation(yaw + 180.0F, -pitch);
            } else {
                this.setRotation(yaw, pitch);
            }
            //? if >=1.21 {
            this.move(-this.getMaxZoom(4.0F), 0.0F, 0.0F);
            //?} else {
            /*this.move(-this.getMaxZoom(4.0D), 0.0D, 0.0D);
            *///?}
        } else {
            this.setRotation(yaw, pitch);
        }
    }
}
