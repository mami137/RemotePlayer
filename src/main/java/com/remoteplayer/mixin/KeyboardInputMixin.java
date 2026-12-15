package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.network.InputState;
import net.minecraft.client.Minecraft;
//? if >=1.21.5 {
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;
//?} elif >=1.21.2 {
/*import net.minecraft.client.player.ClientInput;
*///?} else {
/*import net.minecraft.client.player.Input;
*///?}
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts keyboard movement on both sides of an active remote control session:
 * - Controller: captures raw inputs and freezes the Controller's own local body.
 * - Target: locks local keyboard and injects the incoming Controller movement.
 */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin
        //? if >=1.21.2 {
        extends ClientInput
        //?} else {
        /*extends Input
        *///?}
{

    //? if >=1.21.5 {
    @Inject(method = "tick", at = @At("TAIL"))
    private void remoteplayer$onTickModern(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientControlState.isControlling()) {
            boolean sprint = mc.options.keySprint.isDown();
            ClientControlState.captureControllerMovement(
                    this.moveVector.y,
                    this.moveVector.x,
                    this.keyPresses.jump(),
                    this.keyPresses.shift(),
                    sprint
            );
            this.moveVector = Vec2.ZERO;
            this.keyPresses = net.minecraft.world.entity.player.Input.EMPTY;
        } else if (ClientControlState.isControlled()) {
            InputState remote = ClientControlState.getIncomingTargetInput();
            this.moveVector = new Vec2(remote.leftImpulse(), remote.forwardImpulse());
            this.keyPresses = new net.minecraft.world.entity.player.Input(
                    remote.forwardImpulse() > 0f,
                    remote.forwardImpulse() < 0f,
                    remote.leftImpulse() > 0f,
                    remote.leftImpulse() < 0f,
                    remote.jump(),
                    remote.shift(),
                    remote.sprint()
            );
        }
    }
    //?} elif >=1.21.2 {
    /*@Inject(method = "tick", at = @At("TAIL"))
    private void remoteplayer$onTick1212(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientControlState.isControlling()) {
            boolean sprint = mc.options.keySprint.isDown();
            ClientControlState.captureControllerMovement(
                    this.forwardImpulse,
                    this.leftImpulse,
                    this.keyPresses.jump(),
                    this.keyPresses.shift(),
                    sprint
            );
            this.forwardImpulse = 0.0F;
            this.leftImpulse = 0.0F;
            this.keyPresses = net.minecraft.world.entity.player.Input.EMPTY;
        } else if (ClientControlState.isControlled()) {
            InputState remote = ClientControlState.getIncomingTargetInput();
            this.forwardImpulse = remote.forwardImpulse();
            this.leftImpulse = remote.leftImpulse();
            this.keyPresses = new net.minecraft.world.entity.player.Input(
                    remote.forwardImpulse() > 0f,
                    remote.forwardImpulse() < 0f,
                    remote.leftImpulse() > 0f,
                    remote.leftImpulse() < 0f,
                    remote.jump(),
                    remote.shift(),
                    remote.sprint()
            );
        }
    }
    *///?} else {
    /*@Inject(method = "tick", at = @At("TAIL"))
    private void remoteplayer$onTickLegacy(boolean isSneaking, float sneakSlowDownFactor, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientControlState.isControlling()) {
            boolean sprint = mc.options.keySprint.isDown();
            ClientControlState.captureControllerMovement(
                    this.forwardImpulse,
                    this.leftImpulse,
                    this.jumping,
                    this.shiftKeyDown,
                    sprint
            );
            this.up = false;
            this.down = false;
            this.left = false;
            this.right = false;
            this.forwardImpulse = 0.0F;
            this.leftImpulse = 0.0F;
            this.jumping = false;
            this.shiftKeyDown = false;
        } else if (ClientControlState.isControlled()) {
            InputState remote = ClientControlState.getIncomingTargetInput();
            this.forwardImpulse = remote.forwardImpulse();
            this.leftImpulse = remote.leftImpulse();
            this.up = remote.forwardImpulse() > 0.0F;
            this.down = remote.forwardImpulse() < 0.0F;
            this.left = remote.leftImpulse() > 0.0F;
            this.right = remote.leftImpulse() < 0.0F;
            this.jumping = remote.jump();
            this.shiftKeyDown = remote.shift();
            if (this.shiftKeyDown) {
                this.forwardImpulse *= sneakSlowDownFactor;
                this.leftImpulse *= sneakSlowDownFactor;
            }
        }
    }
    *///?}
}
