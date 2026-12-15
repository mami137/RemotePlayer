package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.ControlledChatC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
//? if >=1.20.5 {
import net.minecraft.util.StringUtil;
//?} else {
/*import net.minecraft.SharedConstants;
*///?}
import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts both normal chat messages AND slash commands (/...) sent while controlling a player or mob
 * so they execute from the controlled Target's identity and body rather than the Controller's.
 */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$sendChatAndCommandsAsControlledTarget(String chatText, boolean addToHistory, CallbackInfo ci) {
        if (!ClientControlState.isControlling() || !ModConfigManager.get().general.forwardChatAsTarget) {
            return;
        }
        //? if >=1.20.5 {
        String normalized = StringUtil.filterText(StringUtils.normalizeSpace(chatText.trim()));
        //?} else {
        /*String normalized = SharedConstants.filterText(StringUtils.normalizeSpace(chatText.trim()));
        *///?}
        if (normalized.isEmpty()) {
            ci.cancel();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (addToHistory) {
            //? if >=26.2 {
            /*mc.gui.hud.getChat().addRecentChat(normalized);
            *///?} else {
            mc.gui.getChat().addRecentChat(normalized);
            //?}
        }
        ModNetworking.sendToServer(new ControlledChatC2SPacket(normalized));
        ci.cancel();
    }
}
