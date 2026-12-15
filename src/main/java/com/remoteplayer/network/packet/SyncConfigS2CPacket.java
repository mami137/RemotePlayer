package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.config.ModConfig;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.network.ModPacket;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraft.network.FriendlyByteBuf;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * S2C packet broadcasting the authoritative server ModConfig (including generation history)
 * to connected clients on login and whenever settings are updated.
 */
public record SyncConfigS2CPacket(String configJson) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("sync_config");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("sync_config");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<SyncConfigS2CPacket> TYPE = new CustomPacketPayload.Type<>(ID);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?}

    @Override
    //? if >=1.21.11 {
    public Identifier packetId() {
        return ID;
    }
    //?} else {
    /*public ResourceLocation packetId() {
        return ID;
    }
    *///?}

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(configJson, 262144);
    }

    public static SyncConfigS2CPacket decode(FriendlyByteBuf buf) {
        return new SyncConfigS2CPacket(buf.readUtf(262144));
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ModConfigManager.applySyncedFromServer(ModConfig.fromJson(configJson)));
    }
}
