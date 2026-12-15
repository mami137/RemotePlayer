package com.remoteplayer.network;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.network.packet.ControlledChatC2SPacket;
import com.remoteplayer.network.packet.ControllerInputC2SPacket;
import com.remoteplayer.network.packet.DirectWorldActionC2SPacket;
import com.remoteplayer.network.packet.DisconnectControlPacket;
import com.remoteplayer.network.packet.RemoteActionC2SPacket;
import com.remoteplayer.network.packet.StartControlPacket;
import com.remoteplayer.network.packet.SyncConfigS2CPacket;
import com.remoteplayer.network.packet.SyncControlStatePacket;
import com.remoteplayer.network.packet.TargetHotbarSyncS2CPacket;
import com.remoteplayer.network.packet.TargetInputS2CPacket;
import com.remoteplayer.network.packet.TargetTelemetryPacket;
import com.remoteplayer.network.packet.UnlinkPlayerPacket;
import com.remoteplayer.network.packet.UpdateConfigC2SPacket;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Function;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else {
/*import io.netty.buffer.Unpooled;
*///?}

/**
 * Cross-platform C2S & S2C networking pipeline powered by Architectury NetworkManager.
 */
public final class ModNetworking {
    private ModNetworking() {
    }

    public static void register() {
        RemotePlayerMod.LOGGER.debug("Registering RemotePlayer network channels...");

        //? if >=1.20.5 {
        registerC2S(StartControlPacket.ID, StartControlPacket.TYPE, StartControlPacket::decode);
        registerC2S(UnlinkPlayerPacket.ID, UnlinkPlayerPacket.TYPE, UnlinkPlayerPacket::decode);
        registerC2S(ControlledChatC2SPacket.ID, ControlledChatC2SPacket.TYPE, ControlledChatC2SPacket::decode);
        registerC2S(ControllerInputC2SPacket.ID, ControllerInputC2SPacket.TYPE, ControllerInputC2SPacket::decode);
        registerC2S(DirectWorldActionC2SPacket.ID, DirectWorldActionC2SPacket.TYPE, DirectWorldActionC2SPacket::decode);
        registerC2S(DisconnectControlPacket.ID, DisconnectControlPacket.TYPE, DisconnectControlPacket::decode);
        registerC2S(RemoteActionC2SPacket.ID, RemoteActionC2SPacket.TYPE, RemoteActionC2SPacket::decode);
        registerC2S(UpdateConfigC2SPacket.ID, UpdateConfigC2SPacket.TYPE, UpdateConfigC2SPacket::decode);

        registerS2C(SyncConfigS2CPacket.ID, SyncConfigS2CPacket.TYPE, SyncConfigS2CPacket::decode);
        registerS2C(SyncControlStatePacket.ID, SyncControlStatePacket.TYPE, SyncControlStatePacket::decode);
        registerS2C(TargetTelemetryPacket.ID, TargetTelemetryPacket.TYPE, TargetTelemetryPacket::decode);
        registerS2C(TargetInputS2CPacket.ID, TargetInputS2CPacket.TYPE, TargetInputS2CPacket::decode);
        registerS2C(TargetHotbarSyncS2CPacket.ID, TargetHotbarSyncS2CPacket.TYPE, TargetHotbarSyncS2CPacket::decode);
        //?} else {
        /*registerC2S(StartControlPacket.ID, StartControlPacket::decode);
        registerC2S(UnlinkPlayerPacket.ID, UnlinkPlayerPacket::decode);
        registerC2S(ControlledChatC2SPacket.ID, ControlledChatC2SPacket::decode);
        registerC2S(ControllerInputC2SPacket.ID, ControllerInputC2SPacket::decode);
        registerC2S(DirectWorldActionC2SPacket.ID, DirectWorldActionC2SPacket::decode);
        registerC2S(DisconnectControlPacket.ID, DisconnectControlPacket::decode);
        registerC2S(RemoteActionC2SPacket.ID, RemoteActionC2SPacket::decode);
        registerC2S(UpdateConfigC2SPacket.ID, UpdateConfigC2SPacket::decode);

        registerS2C(SyncConfigS2CPacket.ID, SyncConfigS2CPacket::decode);
        registerS2C(SyncControlStatePacket.ID, SyncControlStatePacket::decode);
        registerS2C(TargetTelemetryPacket.ID, TargetTelemetryPacket::decode);
        registerS2C(TargetInputS2CPacket.ID, TargetInputS2CPacket::decode);
        registerS2C(TargetHotbarSyncS2CPacket.ID, TargetHotbarSyncS2CPacket::decode);
        *///?}
    }

    public static <T extends ModPacket> void registerC2S(
            //? if >=1.21.11 {
            Identifier id,
            //?} else {
            /*ResourceLocation id,
            *///?}
            //? if >=1.20.5 {
            CustomPacketPayload.Type<T> type,
            //?}
            Function<FriendlyByteBuf, T> decoder
    ) {
        //? if >=1.20.5 {
        StreamCodec<RegistryFriendlyByteBuf, T> codec = StreamCodec.of(
                (buf, packet) -> packet.encode(buf),
                decoder::apply
        );
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, type, codec, (packet, context) ->
                context.queue(() -> packet.handle(context))
        );
        //?} else {
        /*NetworkManager.registerReceiver(NetworkManager.Side.C2S, id, (buf, context) -> {
            T packet = decoder.apply(buf);
            context.queue(() -> packet.handle(context));
        });
        *///?}
    }

    public static <T extends ModPacket> void registerS2C(
            //? if >=1.21.11 {
            Identifier id,
            //?} else {
            /*ResourceLocation id,
            *///?}
            //? if >=1.20.5 {
            CustomPacketPayload.Type<T> type,
            //?}
            Function<FriendlyByteBuf, T> decoder
    ) {
        //? if >=1.20.5 {
        StreamCodec<RegistryFriendlyByteBuf, T> codec = StreamCodec.of(
                (buf, packet) -> packet.encode(buf),
                decoder::apply
        );
        if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.Side.S2C, type, codec, (packet, context) ->
                    context.queue(() -> packet.handle(context))
            );
        } else {
            NetworkManager.registerS2CPayloadType(type, codec);
        }
        //?} else {
        /*if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.Side.S2C, id, (buf, context) -> {
                T packet = decoder.apply(buf);
                context.queue(() -> packet.handle(context));
            });
        }
        *///?}
    }

    public static void sendToServer(ModPacket packet) {
        //? if >=1.20.5 {
        NetworkManager.sendToServer(packet);
        //?} else {
        /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        packet.encode(buf);
        NetworkManager.sendToServer(packet.packetId(), buf);
        *///?}
    }

    public static void sendToPlayer(ServerPlayer player, ModPacket packet) {
        //? if >=1.20.5 {
        NetworkManager.sendToPlayer(player, packet);
        //?} else {
        /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        packet.encode(buf);
        NetworkManager.sendToPlayer(player, packet.packetId(), buf);
        *///?}
    }
}
