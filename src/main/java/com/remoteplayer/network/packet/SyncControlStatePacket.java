package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.client.ClientControlState;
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

import java.util.UUID;

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * S2C packet synchronizing active remote control state to both Controller and Target clients.
 */
public record SyncControlStatePacket(
        Role role,
        UUID partnerUuid,
        String partnerName,
        int partnerEntityId,
        float initialYaw,
        float initialPitch,
        int initialHotbarSlot
) implements ModPacket {
    public enum Role {
        NONE,
        CONTROLLER,
        TARGET
    }

    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("sync_control_state");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("sync_control_state");
    *///?}
    private static final UUID ZERO_UUID = new UUID(0L, 0L);

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<SyncControlStatePacket> TYPE = new CustomPacketPayload.Type<>(ID);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?}

    public static SyncControlStatePacket inactive() {
        return new SyncControlStatePacket(Role.NONE, ZERO_UUID, "", -1, 0f, 0f, 0);
    }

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
        buf.writeEnum(role);
        buf.writeUUID(partnerUuid);
        buf.writeUtf(partnerName, 64);
        buf.writeVarInt(partnerEntityId);
        buf.writeFloat(initialYaw);
        buf.writeFloat(initialPitch);
        buf.writeVarInt(initialHotbarSlot);
    }

    public static SyncControlStatePacket decode(FriendlyByteBuf buf) {
        return new SyncControlStatePacket(
                buf.readEnum(Role.class),
                buf.readUUID(),
                buf.readUtf(64),
                buf.readVarInt(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readVarInt()
        );
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientControlState.applySyncPacket(this));
    }
}
