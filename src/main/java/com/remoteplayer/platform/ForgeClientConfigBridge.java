package com.remoteplayer.platform;

//? if forge {
/*import com.remoteplayer.client.gui.RemotePlayerConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

final class ForgeClientConfigBridge {
    private ForgeClientConfigBridge() {
    }

    static void register() {
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new RemotePlayerConfigScreen(parent))
        );
    }
}
*///?}
