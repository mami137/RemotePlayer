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
 * C2S packet for discrete player actions while remotely controlling a target:
 * opening the target's inventory (E), dropping items (Q / Ctrl+Q), and swapping offhand (F).
 */
public record RemoteActionC2SPacket(Action action, int actionSeq) implements ModPacket {
    public enum Action {
        OPEN_INVENTORY,
        DROP_ONE,
        DROP_STACK,
        SWAP_OFFHAND
    }

    public RemoteActionC2SPacket(Action action) {
        this(action, 0);
    }

    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("remote_action");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("remote_action");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<RemoteActionC2SPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeEnum(action);
        buf.writeVarInt(actionSeq);
    }

    public static RemoteActionC2SPacket decode(FriendlyByteBuf buf) {
        return new RemoteActionC2SPacket(buf.readEnum(Action.class), buf.readVarInt());
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer controller) {
            ControlSessionManager.handleRemoteAction(controller, action, actionSeq);
        }
    }
}
