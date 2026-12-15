package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.util.PlayerMessages;
import com.remoteplayer.config.ModConfig;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.ModPacket;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * C2S packet sent when a Singleplayer owner or Server Operator saves changes in RemotePlayerConfigScreen.
 */
public record UpdateConfigC2SPacket(String configJson, boolean applyToExisting) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("update_config");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("update_config");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<UpdateConfigC2SPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeBoolean(applyToExisting);
    }

    public static UpdateConfigC2SPacket decode(FriendlyByteBuf buf) {
        return new UpdateConfigC2SPacket(buf.readUtf(262144), buf.readBoolean());
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer sender)) {
            return;
        }
        MinecraftServer server = sender.level().getServer();
        if (server == null) {
            return;
        }

        //? if >=1.21.9 {
        boolean authorized = !server.isDedicatedServer() || server.getPlayerList().isOp(sender.nameAndId());
        //?} else {
        /*boolean authorized = !server.isDedicatedServer() || sender.hasPermissions(2);
        *///?}

        if (!authorized) {
            PlayerMessages.sendOverlay(
                    sender,
                    Component.translatable("message.remoteplayer.config_no_permission").withStyle(ChatFormatting.RED)
            );
            return;
        }

        ModConfig updated = ModConfigManager.applyEditedConfigOnServer(
                ModConfig.fromJson(configJson),
                applyToExisting,
                server
        );
        SyncConfigS2CPacket broadcast = new SyncConfigS2CPacket(updated.toJson());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ModNetworking.sendToPlayer(player, broadcast);
        }

        PlayerMessages.sendOverlay(
                sender,
                Component.translatable("message.remoteplayer.config_saved").withStyle(ChatFormatting.GREEN)
        );
    }
}
