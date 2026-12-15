package com.remoteplayer.client;

import com.remoteplayer.client.gui.ControlHudOverlay;

/**
 * Isolated client-only initialization entry point so dedicated servers never load client classes.
 */
public final class RemotePlayerClient {
    private RemotePlayerClient() {
    }

    public static void init() {
        ModKeybinds.register();
        ClientControlState.registerEvents();
        ControlHudOverlay.register();
    }
}
