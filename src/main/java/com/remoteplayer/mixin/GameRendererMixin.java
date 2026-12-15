package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.renderer.GameRenderer;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
*///?} elif >=26.1 {
/*import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
*///?} elif >=1.20.5 {
import org.joml.Matrix4f;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if <1.21.2 {
/*import net.minecraft.client.Camera;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the first-person hand only when controlling a mob (mobs have no player hand).
 * When controlling a player, ItemInHandRendererMixin displays the Target player's actual hand & held items.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    //? if >=26.3 {
    /*@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideHandForMobs(CameraRenderState cameraState, PlayerRenderState playerState, GpuTextureView depthTexture, CallbackInfo ci) {
        if (ClientControlState.isControllingMob()) {
            ci.cancel();
            return;
        }
        if (ClientControlState.isControlling()
                && playerState.avatarRenderState != null
                && Minecraft.getInstance().getCameraEntity() instanceof AbstractClientPlayer remoteTarget) {
            playerState.avatarRenderState.skin = remoteTarget.getSkin();
            playerState.avatarRenderState.mainArm = remoteTarget.getMainArm();
            playerState.avatarRenderState.currentSwing = remoteTarget.getCurrentSwing();
            playerState.avatarRenderState.swingAnimation = remoteTarget.getSwingAnimation(cameraState.cameraEntityPartialTicks);
            playerState.avatarRenderState.isUsingItem = remoteTarget.isUsingItem();
            playerState.avatarRenderState.useItemHand = remoteTarget.getUsedItemHand();
            playerState.avatarRenderState.ticksUsingItem = remoteTarget.isUsingItem()
                    ? (float) (remoteTarget.getUseItem().getUseDuration(remoteTarget) - remoteTarget.getUseItemRemainingTicks())
                    : 0.0F;
        }
    }
    *///?} elif >=26.1 {
    /*@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideHandForMobs(CameraRenderState cameraState, float partialTick, Matrix4fc modelViewMatrix, CallbackInfo ci) {
        if (ClientControlState.isControllingMob()) {
            ci.cancel();
        }
    }
    *///?} elif >=1.21.2 {
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideHandForMobs(float partialTick, boolean sleeping, Matrix4f modelViewMatrix, CallbackInfo ci) {
        if (ClientControlState.isControllingMob()) {
            ci.cancel();
        }
    }
    //?} elif >=1.20.5 {
    /*@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideHandForMobs(Camera camera, float partialTick, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (ClientControlState.isControllingMob()) {
            ci.cancel();
        }
    }
    *///?} else {
    /*@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideHandForMobs(PoseStack poseStack, Camera camera, float partialTick, CallbackInfo ci) {
        if (ClientControlState.isControllingMob()) {
            ci.cancel();
        }
    }
    *///?}
}
