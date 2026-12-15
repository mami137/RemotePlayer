package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=26.3 {
/*import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.world.entity.HumanoidArm;
*///?} else {
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//?}
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drives the Controller's first-person hand view 100% from the controlled Target player (RemotePlayer):
 * - Authentic vanilla slot-switch lower-then-raise equip animation
 * - Authentic eating food, drinking potions, bow/crossbow draw, trident charge, and shield block animations
 * - Arm swing read from RemotePlayer so the Controller's own real body never swings in the world
 * - Smooth vanilla camera-turn hand sway (xBob / yBob)
 */
//? if >=26.3 {
/*@Mixin(FirstPersonHandsAndItems.class)
*///?} else {
@Mixin(ItemInHandRenderer.class)
//?}
public abstract class ItemInHandRendererMixin {
    @Shadow
    private ItemStack mainHandItem;

    @Shadow
    private ItemStack offHandItem;

    @Shadow
    private float mainHandHeight;

    @Shadow
    private float oMainHandHeight;

    @Shadow
    private float offHandHeight;

    @Shadow
    private float oOffHandHeight;

    @Unique
    private int remoteplayer$lastSlot = -1;

    @Unique
    private float remoteplayer$xBob;

    @Unique
    private float remoteplayer$xBobO;

    @Unique
    private float remoteplayer$yBob;

    @Unique
    private float remoteplayer$yBobO;

    @Unique
    private void remoteplayer$runTargetEquipTick(CallbackInfo ci) {
        if (!ClientControlState.isControlling() || ClientControlState.isControllingMob()) {
            this.remoteplayer$lastSlot = -1;
            return;
        }

        this.oMainHandHeight = this.mainHandHeight;
        this.oOffHandHeight = this.offHandHeight;

        // Smooth camera-turn hand sway matching LocalPlayer#aiStep
        float pitch = ClientControlState.getControllerPitch();
        float yaw = ClientControlState.getControllerYaw();
        this.remoteplayer$xBobO = this.remoteplayer$xBob;
        this.remoteplayer$yBobO = this.remoteplayer$yBob;
        this.remoteplayer$xBob += (pitch - this.remoteplayer$xBob) * 0.5F;
        this.remoteplayer$yBob += (yaw - this.remoteplayer$yBob) * 0.5F;

        int currentSlot = ClientControlState.getControllerHotbarSlot();
        if (this.remoteplayer$lastSlot == -1) {
            this.remoteplayer$lastSlot = currentSlot;
        }
        boolean sameSlot = (currentSlot == this.remoteplayer$lastSlot);

        ItemStack targetMain = ClientControlState.getTargetMainHandItem();
        ItemStack targetOff = ClientControlState.getTargetOffHandItem();

        //? if >=1.20.5 {
        boolean sameMainType = ItemStack.isSameItemSameComponents(this.mainHandItem, targetMain);
        boolean sameOffType = ItemStack.isSameItemSameComponents(this.offHandItem, targetOff);
        //?} else {
        /*boolean sameMainType = ItemStack.isSameItemSameTags(this.mainHandItem, targetMain);
        boolean sameOffType = ItemStack.isSameItemSameTags(this.offHandItem, targetOff);
        *///?}

        if (sameSlot && sameMainType) {
            this.mainHandItem = targetMain;
        }
        if (sameOffType) {
            this.offHandItem = targetOff;
        }

        // Keep hand raised at 1.0 while actively eating, drinking, drawing bow, or blocking with shield
        Minecraft mc = Minecraft.getInstance();
        boolean usingItem = mc.getCameraEntity() instanceof LivingEntity cam && cam.isUsingItem();

        float swapScale = usingItem ? 1.0F : ClientControlState.getTargetItemSwapScale();
        boolean readyToRaiseMain = sameSlot && (this.mainHandItem == targetMain);
        float desiredMain = readyToRaiseMain ? (swapScale * swapScale * swapScale) : 0.0F;
        float desiredOff = (this.offHandItem == targetOff) ? 1.0F : 0.0F;

        this.mainHandHeight += Mth.clamp(desiredMain - this.mainHandHeight, -0.4F, 0.4F);
        this.offHandHeight += Mth.clamp(desiredOff - this.offHandHeight, -0.4F, 0.4F);

        if (this.mainHandHeight < 0.1F) {
            this.mainHandItem = targetMain;
            this.remoteplayer$lastSlot = currentSlot;
        }
        if (this.offHandHeight < 0.1F) {
            this.offHandItem = targetOff;
        }

        ci.cancel();
    }

    //? if >=26.3 {
    /*@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$tickTargetHandItems263(LocalPlayer localPlayer, CallbackInfo ci) {
        remoteplayer$runTargetEquipTick(ci);
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getCurrentSwing()Lnet/minecraft/world/entity/LivingEntity$SwingDescription;"
            )
    )
    private LivingEntity.SwingDescription remoteplayer$useTargetSwingDesc(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.getCurrentSwing();
        }
        return localPlayer.getCurrentSwing();
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getViewXRot(F)F"
            )
    )
    private float remoteplayer$getControllerViewXRot263(LocalPlayer localPlayer, float partialTick) {
        return ClientControlState.isControlling() ? ClientControlState.getControllerPitch() : localPlayer.getViewXRot(partialTick);
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getViewYRot(F)F"
            )
    )
    private float remoteplayer$getControllerViewYRot263(LocalPlayer localPlayer, float partialTick) {
        return ClientControlState.isControlling() ? ClientControlState.getControllerYaw() : localPlayer.getViewYRot(partialTick);
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;xBobO:F"
            )
    )
    private float remoteplayer$getXBobO263(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$xBobO : localPlayer.xBobO;
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;xBob:F"
            )
    )
    private float remoteplayer$getXBob263(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$xBob : localPlayer.xBob;
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;yBobO:F"
            )
    )
    private float remoteplayer$getYBobO263(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$yBobO : localPlayer.yBobO;
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;yBob:F"
            )
    )
    private float remoteplayer$getYBob263(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$yBob : localPlayer.yBob;
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getUseItemRemainingTicks()I"
            )
    )
    private int remoteplayer$getTargetUseItemRemainingTicks263(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.getUseItemRemainingTicks();
        }
        return localPlayer.getUseItemRemainingTicks();
    }

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getMainArm()Lnet/minecraft/world/entity/HumanoidArm;"
            )
    )
    private HumanoidArm remoteplayer$getTargetMainArm263(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof AbstractClientPlayer remoteTarget) {
            return remoteTarget.getMainArm();
        }
        return localPlayer.getMainArm();
    }

    @Redirect(
            method = "evaluateWhichHandsToRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private static ItemStack remoteplayer$evalTargetMainItem263(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? ClientControlState.getTargetMainHandItem() : localPlayer.getMainHandItem();
    }

    @Redirect(
            method = "evaluateWhichHandsToRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private static ItemStack remoteplayer$evalTargetOffItem263(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? ClientControlState.getTargetOffHandItem() : localPlayer.getOffhandItem();
    }

    @Redirect(
            method = "evaluateWhichHandsToRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"
            )
    )
    private static boolean remoteplayer$evalTargetUsingItem263(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.isUsingItem();
        }
        return localPlayer.isUsingItem();
    }

    @Redirect(
            method = "evaluateWhichHandsToRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getUseItem()Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private static ItemStack remoteplayer$evalTargetUseItem263(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.getUseItem();
        }
        return localPlayer.getUseItem();
    }

    @Redirect(
            method = "evaluateWhichHandsToRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getUsedItemHand()Lnet/minecraft/world/InteractionHand;"
            )
    )
    private static InteractionHand remoteplayer$evalTargetUsedHand263(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.getUsedItemHand();
        }
        return localPlayer.getUsedItemHand();
    }
    *///?} elif >=26.2 {
    /*@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$tickTargetHandItems262(CallbackInfo ci) {
        remoteplayer$runTargetEquipTick(ci);
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackAnim(F)F"
            )
    )
    private float remoteplayer$useTargetAttackAnim262(LocalPlayer localPlayer, float partialTick) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.getAttackAnim(partialTick);
        }
        return localPlayer.getAttackAnim(partialTick);
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;swingingArm:Lnet/minecraft/world/InteractionHand;"
            )
    )
    private InteractionHand remoteplayer$useTargetSwingingArm262(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.swingingArm;
        }
        return localPlayer.swingingArm;
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;xBobO:F"
            )
    )
    private float remoteplayer$getXBobO262(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$xBobO : localPlayer.xBobO;
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;xBob:F"
            )
    )
    private float remoteplayer$getXBob262(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$xBob : localPlayer.xBob;
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;yBobO:F"
            )
    )
    private float remoteplayer$getYBobO262(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$yBobO : localPlayer.yBobO;
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;yBob:F"
            )
    )
    private float remoteplayer$getYBob262(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$yBob : localPlayer.yBob;
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getViewXRot(F)F"
            )
    )
    private float remoteplayer$getControllerViewXRot262(LocalPlayer localPlayer, float partialTick) {
        return ClientControlState.isControlling() ? ClientControlState.getControllerPitch() : localPlayer.getViewXRot(partialTick);
    }

    @Redirect(
            method = "submitHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getViewYRot(F)F"
            )
    )
    private float remoteplayer$getControllerViewYRot262(LocalPlayer localPlayer, float partialTick) {
        return ClientControlState.isControlling() ? ClientControlState.getControllerYaw() : localPlayer.getViewYRot(partialTick);
    }

    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private AbstractClientPlayer remoteplayer$renderTargetPlayerArmAndUseItem262(AbstractClientPlayer original) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof AbstractClientPlayer remoteTarget) {
            return remoteTarget;
        }
        return original;
    }

    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float remoteplayer$renderTargetPlayerPitch262(float originalPitch) {
        if (ClientControlState.isControlling()) {
            return ClientControlState.getControllerPitch();
        }
        return originalPitch;
    }
    *///?} else {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$tickTargetHandItemsWithVanillaEquipCurve(CallbackInfo ci) {
        remoteplayer$runTargetEquipTick(ci);
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackAnim(F)F"
            )
    )
    private float remoteplayer$useTargetAttackAnim(LocalPlayer localPlayer, float partialTick) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.getAttackAnim(partialTick);
        }
        return localPlayer.getAttackAnim(partialTick);
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;swingingArm:Lnet/minecraft/world/InteractionHand;"
            )
    )
    private InteractionHand remoteplayer$useTargetSwingingArm(LocalPlayer localPlayer) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity cam) {
            return cam.swingingArm;
        }
        return localPlayer.swingingArm;
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;xBobO:F"
            )
    )
    private float remoteplayer$getXBobO(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$xBobO : localPlayer.xBobO;
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;xBob:F"
            )
    )
    private float remoteplayer$getXBob(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$xBob : localPlayer.xBob;
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;yBobO:F"
            )
    )
    private float remoteplayer$getYBobO(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$yBobO : localPlayer.yBobO;
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;yBob:F"
            )
    )
    private float remoteplayer$getYBob(LocalPlayer localPlayer) {
        return ClientControlState.isControlling() ? this.remoteplayer$yBob : localPlayer.yBob;
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getViewXRot(F)F"
            )
    )
    private float remoteplayer$getControllerViewXRot(LocalPlayer localPlayer, float partialTick) {
        return ClientControlState.isControlling() ? ClientControlState.getControllerPitch() : localPlayer.getViewXRot(partialTick);
    }

    @Redirect(
            method = "renderHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getViewYRot(F)F"
            )
    )
    private float remoteplayer$getControllerViewYRot(LocalPlayer localPlayer, float partialTick) {
        return ClientControlState.isControlling() ? ClientControlState.getControllerYaw() : localPlayer.getViewYRot(partialTick);
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private AbstractClientPlayer remoteplayer$renderTargetPlayerArmAndUseItem(AbstractClientPlayer original) {
        if (ClientControlState.isControlling()
                && Minecraft.getInstance().getCameraEntity() instanceof AbstractClientPlayer remoteTarget) {
            return remoteTarget;
        }
        return original;
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float remoteplayer$renderTargetPlayerPitch(float originalPitch) {
        if (ClientControlState.isControlling()) {
            return ClientControlState.getControllerPitch();
        }
        return originalPitch;
    }
    //?}
}
