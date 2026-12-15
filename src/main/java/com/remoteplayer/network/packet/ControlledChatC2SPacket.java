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
 * Sends a chat message authored while remotely controlling a target so the server
 * broadcasts it under the controlled Target's identity without breaking cryptographic chat chains.
 */
public record ControlledChatC2SPacket(String message) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("controlled_chat");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("controlled_chat");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<ControlledChatC2SPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeUtf(message, 32500);
    }

    public static ControlledChatC2SPacket decode(FriendlyByteBuf buf) {
        return new ControlledChatC2SPacket(buf.readUtf(32500));
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer controller) {
            ControlSessionManager.handleControlledChat(controller, message);
        }
    }
}
