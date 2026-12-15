package com.remoteplayer.network;

import dev.architectury.networking.NetworkManager;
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
 * Version-agnostic base interface for all RemotePlayer network packets.
 */
public interface ModPacket
        //? if >=1.20.5 {
        extends CustomPacketPayload
        //?}
{
    //? if >=1.21.11 {
    Identifier packetId();
    //?} else {
    /*ResourceLocation packetId();
    *///?}

    void encode(FriendlyByteBuf buf);

    void handle(NetworkManager.PacketContext context);
}
