package com.remoteplayer;

import com.remoteplayer.client.RemotePlayerClient;
import com.remoteplayer.config.ModConfigManager;
//? if >=1.20.5 {
import com.remoteplayer.data.ModDataComponents;
//?}
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.SyncConfigS2CPacket;
import com.remoteplayer.registry.ModItems;
import com.remoteplayer.server.ControlSessionManager;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RemotePlayerMod {
    public static final String MOD_ID = "remoteplayer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private RemotePlayerMod() {
    }

    public static void init() {
        LOGGER.info("Initializing RemotePlayer mod...");

        ModConfigManager.loadFromDisk();

        //? if >=1.20.5 {
        ModDataComponents.register();
        //?}
        ModItems.register();
        ModNetworking.register();
        ControlSessionManager.registerEvents();

        PlayerEvent.PLAYER_JOIN.register(player ->
                ModNetworking.sendToPlayer(player, new SyncConfigS2CPacket(ModConfigManager.get().toJson()))
        );
        PlayerEvent.CRAFT_ITEM.register((player, constructed, inventory) -> {
            if (constructed.getItem() instanceof ControlTabletItem tabletItem) {
                TabletDataStorage.setConfigGeneration(constructed, ModConfigManager.get().currentGeneration);
                TabletDataStorage.syncStackDurabilityComponent(constructed, tabletItem.getTier());
            }
        });
    }

    public static void initClient() {
        LOGGER.info("Initializing RemotePlayer client...");
        EnvExecutor.runInEnv(Env.CLIENT, () -> RemotePlayerClient::init);
    }

    //? if >=1.21.11 {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
    //?} elif >=1.21 {
    /*public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
    *///?} else {
    /*public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
    *///?}
}
