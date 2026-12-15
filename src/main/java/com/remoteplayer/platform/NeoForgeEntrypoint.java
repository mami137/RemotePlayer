package com.remoteplayer.platform;

//? if neoforge && >=1.20.5 {
/*import com.remoteplayer.RemotePlayerMod;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(RemotePlayerMod.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint(ModContainer container) {
        RemotePlayerMod.init();
        if (Platform.getEnvironment() == Env.CLIENT) {
            NeoForgeClientConfigBridge.register(container);
            RemotePlayerMod.initClient();
        }
    }
}
*///?} elif neoforge {
/*import com.remoteplayer.RemotePlayerMod;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.neoforged.fml.common.Mod;

@Mod(RemotePlayerMod.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint() {
        RemotePlayerMod.init();
        if (Platform.getEnvironment() == Env.CLIENT) {
            NeoForgeClientConfigBridge.register();
            RemotePlayerMod.initClient();
        }
    }
}
*///?}
