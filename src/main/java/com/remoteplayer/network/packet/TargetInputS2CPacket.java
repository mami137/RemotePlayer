package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.network.InputState;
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
 * S2C packet relayed by the server to the Target client to override its inputs.
 */
public record TargetInputS2CPacket(InputState input) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("input_sync_s2c");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("input_sync_s2c");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<TargetInputS2CPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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

    public static TargetInputS2CPacket decode(FriendlyByteBuf buf) {
        return new TargetInputS2CPacket(InputState.decode(buf));
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientControlState.applyRemoteInput(input));
    }
}
