package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.network.ModPacket;
import com.remoteplayer.server.ControlSessionManager;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * C2S packet sent when the Controller presses the disconnect keybind (default X).
 */
public record DisconnectControlPacket() implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("disconnect_control");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("disconnect_control");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<DisconnectControlPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        // No payload fields required
    }

    public static DisconnectControlPacket decode(FriendlyByteBuf buf) {
        return new DisconnectControlPacket();
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer player) {
            ControlSessionManager.stopSessionFor(player.getUUID(), player.level().getServer(), "message.remoteplayer.disconnected");
        }
    }
}
