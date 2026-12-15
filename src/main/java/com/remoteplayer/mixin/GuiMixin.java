package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
//? if >=1.21 {
import net.minecraft.client.DeltaTracker;
//?}
//? if >=26.2 {
/*import net.minecraft.client.gui.Hud;
*///?} else {
import net.minecraft.client.gui.Gui;
//?}
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the Controller's own vanilla hotbar, XP bar, health, armor, food, and air while remotely controlling
 * so ControlHudOverlay can render the Target's unified HUD cleanly without overlap on Fabric, NeoForge, and Forge.
 */
//? if >=26.2 {
/*@Mixin(Hud.class)
*///?} else {
@Mixin(Gui.class)
//?}
public abstract class GuiMixin {
    //? if >=26.1 && neoforge {
    /*@Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideOwnHealth26Neo(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHotbar", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoHotbar26(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoHotbarDeco26(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractExperienceLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoXpLevel26(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHealthLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoHealth26(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractArmorLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoArmor26(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractFoodLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoFood26(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractAirLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoAir26(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    *///?} elif >=26.1 {
    /*@Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHealth26(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHotbar26(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    *///?} elif neoforge && >=1.21 {
    /*@Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHealthWhileControllingNeo(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideNeoHotbar(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideNeoXpLevel(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHealthLevel", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideNeoHealth(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderArmorLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoArmor(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderFoodLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoFood(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderAirLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoAir(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    *///?} elif neoforge && >=1.20.5 {
    /*@Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHealthWhileControllingNeo206(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideNeoHotbar206(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideNeoXpBar206(GuiGraphics guiGraphics, int xPos, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHealthLevel", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideNeoHealth206(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderArmorLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoArmor206(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderFoodLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoFood206(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderAirLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void remoteplayer$hideNeoAir206(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    *///?} elif >=1.21 {
    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHealthWhileControlling(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbarAndDecorations", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHotbarWhileControlling(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    //?} elif >=1.20.5 {
    /*@Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHealthWhileControlling205(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbarAndDecorations", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHotbarWhileControlling(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    *///?} else {
    /*@Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHealthWhileControlling1201(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnHotbarWhileControlling(float partialTick, GuiGraphics guiGraphics, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$hideOwnXpBarWhileControlling(GuiGraphics guiGraphics, int xPos, CallbackInfo ci) {
        if (ClientControlState.isControlling()) {
            ci.cancel();
        }
    }
    *///?}
}
