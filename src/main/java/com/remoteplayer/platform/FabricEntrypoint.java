package com.remoteplayer.platform;

//? if fabric {
import com.remoteplayer.RemotePlayerMod;
import net.fabricmc.api.ModInitializer;

public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        RemotePlayerMod.init();
    }
}
//?}
