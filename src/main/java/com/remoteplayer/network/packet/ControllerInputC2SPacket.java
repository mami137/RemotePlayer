package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.network.InputState;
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
 * C2S packet sent every tick from the Controller client to the server containing captured inputs.
 */
public record ControllerInputC2SPacket(InputState input) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("input_sync_c2s");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("input_sync_c2s");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<ControllerInputC2SPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        input.encode(buf);
    }

    public static ControllerInputC2SPacket decode(FriendlyByteBuf buf) {
        return new ControllerInputC2SPacket(InputState.decode(buf));
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer controller) {
            ControlSessionManager.relayInput(controller, input);
        }
    }
}
