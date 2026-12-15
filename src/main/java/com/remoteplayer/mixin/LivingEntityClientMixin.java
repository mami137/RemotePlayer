package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.util.EntityCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
//? if <1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs 0 ms client-side predicted movement on any controlled Mob (including EnderDragon)
 * on the Controller's client.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityClientMixin extends Entity {
    //? if <26.3 {
    @Shadow
    protected abstract void updateSwingTime();
    //?}

    @Shadow
    public abstract void calculateEntityAnimation(boolean includeHeight);

    private LivingEntityClientMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    //? if <1.20.2 {
    /*@Inject(method = "lerpTo", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressControlledEcho1201(
            double x, double y, double z, float yRot, float xRot, int steps, boolean teleport, CallbackInfo ci
    ) {
        if (this.level().isClientSide()
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            if (this.position().distanceToSqr(x, y, z) >= 256.0D) {
                Vec3 pos = new Vec3(x, y, z);
                this.setPos(x, y, z);
                this.setOldPosAndRot();
                ClientControlState.onAuthoritativeSnap(pos);
            }
            ci.cancel();
        }
    }
    *///?} elif <1.21.5 {
    /*@Inject(method = "lerpTo", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$suppressControlledEchoLegacy(
            double x, double y, double z, float yRot, float xRot, int steps, CallbackInfo ci
    ) {
        if (this.level().isClientSide()
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            if (this.position().distanceToSqr(x, y, z) >= 256.0D) {
                Vec3 pos = new Vec3(x, y, z);
                this.setPos(x, y, z);
                this.setOldPosAndRot();
                ClientControlState.onAuthoritativeSnap(pos);
            }
            ci.cancel();
        }
    }
    *///?}

    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$predictControlledMobAiStep(CallbackInfo ci) {
        if (this.level().isClientSide()
                && !((Object) this instanceof Player)
                && !((Object) this instanceof EnderDragon)
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            ClientControlState.predictControlledMobStep((LivingEntity) (Object) this);
            //? if <26.3 {
            this.updateSwingTime();
            //?}
            this.calculateEntityAnimation(EntityCompat.isFlyingAnimal((LivingEntity) (Object) this));
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void remoteplayer$predictControlledDragonStep(CallbackInfo ci) {
        if (this.level().isClientSide()
                && (Object) this instanceof EnderDragon
                && ClientControlState.isControlling()
                && (Object) this == Minecraft.getInstance().getCameraEntity()) {
            ClientControlState.predictControlledMobStep((LivingEntity) (Object) this);
        }
    }
}
