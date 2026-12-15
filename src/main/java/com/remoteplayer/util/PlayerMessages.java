package com.remoteplayer.util;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Version-agnostic actionbar / overlay message helper (MC 1.20.1 through 26.3+).
 */
public final class PlayerMessages {
    private PlayerMessages() {
    }

    public static void sendOverlay(Player player, Component message) {
        //? if >=26.1 {
        /*player.sendOverlayMessage(message);
        *///?} else {
        player.displayClientMessage(message, true);
        //?}
    }
}
