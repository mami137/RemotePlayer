package com.remoteplayer.platform;

//? if forge {
/*import com.remoteplayer.RemotePlayerMod;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RemotePlayerMod.MOD_ID)
public final class ForgeEntrypoint {
    public ForgeEntrypoint() {
        EventBuses.registerModEventBus(RemotePlayerMod.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());
        RemotePlayerMod.init();
        if (Platform.getEnvironment() == Env.CLIENT) {
            ForgeClientConfigBridge.register();
            RemotePlayerMod.initClient();
        }
    }
}
*///?}
