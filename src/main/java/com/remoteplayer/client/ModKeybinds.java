package com.remoteplayer.client;

import com.mojang.blaze3d.platform.InputConstants;
//? if >=1.21.9 {
import com.remoteplayer.RemotePlayerMod;
//?}
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
//? if <26.3 {
import org.lwjgl.glfw.GLFW;
//?}

/**
 * Registers configurable client keybinds for RemotePlayer.
 */
public final class ModKeybinds {
    //? if >=26.3 {
    /*private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(RemotePlayerMod.id("remoteplayer"));

    public static final KeyMapping DISCONNECT_KEY = new KeyMapping(
            "key.remoteplayer.disconnect",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_X,
            CATEGORY
    );

    public static final KeyMapping OPEN_CONFIG_KEY = new KeyMapping(
            "key.remoteplayer.open_config",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );
    *///?} elif >=1.21.9 {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(RemotePlayerMod.id("remoteplayer"));

    public static final KeyMapping DISCONNECT_KEY = new KeyMapping(
            "key.remoteplayer.disconnect",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            CATEGORY
    );

    public static final KeyMapping OPEN_CONFIG_KEY = new KeyMapping(
            "key.remoteplayer.open_config",
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );
    //?} else {
    /*public static final KeyMapping DISCONNECT_KEY = new KeyMapping(
            "key.remoteplayer.disconnect",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "key.categories.remoteplayer"
    );

    public static final KeyMapping OPEN_CONFIG_KEY = new KeyMapping(
            "key.remoteplayer.open_config",
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            "key.categories.remoteplayer"
    );
    *///?}

    private ModKeybinds() {
    }

    public static void register() {
        KeyMappingRegistry.register(DISCONNECT_KEY);
        KeyMappingRegistry.register(OPEN_CONFIG_KEY);
    }
}
