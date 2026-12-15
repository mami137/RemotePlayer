package com.remoteplayer.platform;

//? if neoforge && >=1.20.5 {
/*import com.remoteplayer.client.gui.RemotePlayerConfigScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class NeoForgeClientConfigBridge {
    private NeoForgeClientConfigBridge() {
    }

    static void register(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, parent) -> new RemotePlayerConfigScreen(parent)
        );
    }
}
*///?} elif neoforge {
/*import com.remoteplayer.client.gui.RemotePlayerConfigScreen;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.ConfigScreenHandler;

final class NeoForgeClientConfigBridge {
    private NeoForgeClientConfigBridge() {
    }

    static void register() {
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new RemotePlayerConfigScreen(parent))
        );
    }
}
*///?}
