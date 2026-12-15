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

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * S2C packet streaming live Target telemetry (XYZ, Health, Absorption, Armor, Air, Hunger,
 * Creative/Flight state, and authoritative teleport sequence).
 */
public record TargetTelemetryPacket(
        double x,
        double y,
        double z,
        float health,
        float maxHealth,
        float absorption,
        int armorValue,
        int airSupply,
        int maxAirSupply,
        int foodLevel,
        int targetEntityId,
        boolean creative,
        boolean flying,
        boolean mayfly,
        int teleportSeq
) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("target_telemetry");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("target_telemetry");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<TargetTelemetryPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeFloat(health);
        buf.writeFloat(maxHealth);
        buf.writeFloat(absorption);
        buf.writeVarInt(armorValue);
        buf.writeVarInt(airSupply);
        buf.writeVarInt(maxAirSupply);
        buf.writeVarInt(foodLevel);
        buf.writeVarInt(targetEntityId);
        buf.writeBoolean(creative);
        buf.writeBoolean(flying);
        buf.writeBoolean(mayfly);
        buf.writeVarInt(teleportSeq);
    }

    public static TargetTelemetryPacket decode(FriendlyByteBuf buf) {
        return new TargetTelemetryPacket(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readVarInt()
        );
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientControlState.applyTelemetry(this));
    }
}
