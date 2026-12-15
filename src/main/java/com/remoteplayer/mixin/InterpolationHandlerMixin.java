package com.remoteplayer.mixin;

//? if >=1.21.5 {
import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses stale server interpolation echoes on the locally predicted camera entity
 * so walking, sprinting, and flying have 0 ms latency with zero rubberbanding.
 * True server teleports (Ender Pearl, Chorus Fruit, /tp) are handled deterministically via teleportSeq.
 */
@Mixin(InterpolationHandler.class)
public abstract class InterpolationHandlerMixin {
    @Shadow
    @Final
    private Entity entity;

    @Shadow
    public abstract void cancel();

    @Inject(method = "interpolateTo", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressEchoOnPredictedCamera(Vec3 pos, float yRot, float xRot, CallbackInfo ci) {
        if (this.entity.level().isClientSide()
                && ClientControlState.isControlling()
                && this.entity == Minecraft.getInstance().getCameraEntity()) {
            double distSq = this.entity.position().distanceToSqr(pos);
            if (distSq >= 256.0D) {
                this.entity.setPos(pos.x, pos.y, pos.z);
                this.entity.setOldPosAndRot();
                ClientControlState.onAuthoritativeSnap(pos);
            }
            this.cancel();
            ci.cancel();
        }
    }
}
//?}
