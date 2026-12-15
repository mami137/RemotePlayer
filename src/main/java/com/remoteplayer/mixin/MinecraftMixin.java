package com.remoteplayer.mixin;

//? if >=26.3 {
/*import com.mojang.blaze3d.platform.InputConstants;
*///?} else {
import org.lwjgl.glfw.GLFW;
//?}
import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.client.ClientScreenHooks;
import com.remoteplayer.config.ModConfig;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.item.TabletTier;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.RemoteActionC2SPacket;
import com.remoteplayer.util.PlayerMessages;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts keybinds during remote control:
 * - Controller: allows camera/UI controls (F5, Chat, Command, Smooth Camera),
 *   forwards target actions (Inventory E, Drop Q/Ctrl+Q, Swap Offhand F, Hotbar 1-9, Attack/Use),
 *   and prevents the Controller's own body from acting locally.
 * - Target: locks local keybinds so only incoming remote actions execute.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Final
    public Options options;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$preventOwnBodyAttack(CallbackInfoReturnable<Boolean> cir) {
        if (ClientControlState.isControlling() || ClientControlState.isControlled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$preventVanillaMiningCancel(boolean leftClick, CallbackInfo ci) {
        // Prevent the Controller's own shielded body from swinging/mining locally while controlling,
        // and prevent vanilla from cancelling actions on the controlled Target!
        if (ClientControlState.isControlling() || ClientControlState.isControlled()) {
            ci.cancel();
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$showCooldownOnRightClick(CallbackInfo ci) {
        if (ClientControlState.isControlling() || ClientControlState.isControlled()) {
            return;
        }
        Minecraft self = (Minecraft) (Object) this;
        if (self.player == null || self.player.isShiftKeyDown()) {
            return;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = self.player.getItemInHand(hand);
            if (stack.getItem() instanceof ControlTabletItem tabletItem) {
                TabletTier tier = tabletItem.getTier();
                ModConfig.TierSettings settings = TabletDataStorage.resolveSettings(stack, tier);
                //? if >=1.21.2 {
                boolean onCd = self.player.getCooldowns().isOnCooldown(stack);
                float pct = self.player.getCooldowns().getCooldownPercent(stack, 0.0F);
                //?} else {
                /*boolean onCd = self.player.getCooldowns().isOnCooldown(tabletItem);
                float pct = self.player.getCooldowns().getCooldownPercent(tabletItem, 0.0F);
                *///?}
                if (onCd && settings.hasCooldown()) {
                    int totalSec = Math.max(1, Mth.ceil(pct * settings.cooldownSeconds));
                    int mins = totalSec / 60;
                    int secs = totalSec % 60;
                    String formatted = mins > 0 ? (mins + "m " + secs + "s") : (secs + "s");
                    PlayerMessages.sendOverlay(
                            self.player,
                            Component.translatable("message.remoteplayer.on_cooldown", formatted).withStyle(ChatFormatting.RED)
                    );
                    ci.cancel();
                    return;
                }
            }
        }
    }

    @Inject(method = "handleKeybinds", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$onHandleKeybinds(CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            Minecraft self = (Minecraft) (Object) this;

            // Allow F5 camera perspective cycling around the Target
            while (this.options.keyTogglePerspective.consumeClick()) {
                CameraType current = this.options.getCameraType();
                this.options.setCameraType(current.cycle());
                //? if >=26.2 {
                /*if (current.isFirstPerson() != this.options.getCameraType().isFirstPerson()) {
                    self.gameRenderer.checkEntityPostEffect(this.options.getCameraType().isFirstPerson() ? self.getCameraEntity() : null);
                }
                *///?} else {
                self.levelRenderer.needsUpdate();
                //?}
            }

            // Allow smooth camera toggle
            while (this.options.keySmoothCamera.consumeClick()) {
                this.options.smoothCamera = !this.options.smoothCamera;
            }

            // Allow Chat (T) and Command (/)
            while (this.options.keyChat.consumeClick()) {
                //? if >=1.21.9 {
                ClientScreenHooks.setScreen(self, new ChatScreen("", false));
                //?} else {
                /*ClientScreenHooks.setScreen(self, new ChatScreen(""));
                *///?}
            }
            while (this.options.keyCommand.consumeClick()) {
                //? if >=1.21.9 {
                ClientScreenHooks.setScreen(self, new ChatScreen("/", false));
                //?} else {
                /*ClientScreenHooks.setScreen(self, new ChatScreen("/"));
                *///?}
            }

            // Forward Target Inventory (E)
            while (this.options.keyInventory.consumeClick()) {
                ModNetworking.sendToServer(new RemoteActionC2SPacket(RemoteActionC2SPacket.Action.OPEN_INVENTORY));
            }

            // Forward Target Drop (Q / Ctrl+Q) + 0 ms optimistic stack update & arm swing
            while (this.options.keyDrop.consumeClick()) {
                //? if >=26.3 {
                /*boolean ctrlDown = InputConstants.isKeyDown(InputConstants.KEY_LCONTROL)
                        || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
                *///?} elif >=1.21.9 {
                long handle = self.getWindow().handle();
                boolean ctrlDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                        || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
                //?} else {
                /*long handle = self.getWindow().getWindow();
                boolean ctrlDown = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                        || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
                *///?}
                int seq = ClientControlState.predictDropItem(ctrlDown);
                ModNetworking.sendToServer(new RemoteActionC2SPacket(
                        ctrlDown ? RemoteActionC2SPacket.Action.DROP_STACK : RemoteActionC2SPacket.Action.DROP_ONE,
                        seq
                ));
            }

            // Forward Target Swap Offhand (F) + 0 ms optimistic local swap
            while (this.options.keySwapOffhand.consumeClick()) {
                int seq = ClientControlState.predictSwapOffhand();
                ModNetworking.sendToServer(new RemoteActionC2SPacket(RemoteActionC2SPacket.Action.SWAP_OFFHAND, seq));
            }

            // Allow Advancements (L) and Social Interactions (P)
            while (this.options.keyAdvancements.consumeClick()) {
                if (self.player != null) {
                    ClientScreenHooks.setScreen(self, new AdvancementsScreen(self.player.connection.getAdvancements()));
                }
            }
            while (this.options.keySocialInteractions.consumeClick()) {
                ClientScreenHooks.setScreen(self, new SocialInteractionsScreen());
            }

            // Capture hotbar 1-9, middle-click pick block, and 0 ms attack/use actions
            for (int slot = 0; slot < 9; slot++) {
                while (this.options.keyHotbarSlots[slot].consumeClick()) {
                    ClientControlState.setControllerHotbarSlot(slot);
                }
            }
            while (this.options.keyPickItem.consumeClick()) {
                ClientControlState.handleControllerPickBlock();
            }
            boolean attackClicked = false;
            while (this.options.keyAttack.consumeClick()) {
                if (!attackClicked) {
                    attackClicked = true;
                    ClientControlState.handleControllerAttackClick();
                }
            }
            boolean useClicked = false;
            while (this.options.keyUse.consumeClick()) {
                if (!useClicked) {
                    useClicked = true;
                    ClientControlState.handleControllerUseClick();
                }
            }
            ClientControlState.captureControllerActions(
                    this.options.keyAttack.isDown() || attackClicked,
                    this.options.keyUse.isDown() || useClicked,
                    attackClicked || useClicked
            );
            ci.cancel();
        } else if (ClientControlState.isControlled()) {
            // Drain local clicks and prevent manual interaction while controlled
            while (this.options.keyAttack.consumeClick()) {
                // consumed
            }
            while (this.options.keyUse.consumeClick()) {
                // consumed
            }
            while (this.options.keyInventory.consumeClick()) {
                // consumed
            }
            while (this.options.keyDrop.consumeClick()) {
                // consumed
            }
            while (this.options.keySwapOffhand.consumeClick()) {
                // consumed
            }
            while (this.options.keyPickItem.consumeClick()) {
                // consumed
            }
            for (int slot = 0; slot < 9; slot++) {
                while (this.options.keyHotbarSlots[slot].consumeClick()) {
                    // consumed
                }
            }
            ci.cancel();
        }
    }
}
