package com.remoteplayer.platform;

//? if fabric {
import com.remoteplayer.RemotePlayerMod;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RemotePlayerMod.initClient();
    }
}
//?}
