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
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * S2C packet synchronizing the controlled Target player's 9 hotbar items, offhand item,
 * active slot, and acknowledged client action sequence (preventing stale echoes during fast block placement).
 */
public record TargetHotbarSyncS2CPacket(
        List<ItemStack> hotbar,
        ItemStack offhand,
        int selectedSlot,
        int ackActionSeq
) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("target_hotbar_sync");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("target_hotbar_sync");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<TargetHotbarSyncS2CPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeVarInt(selectedSlot);
        buf.writeVarInt(ackActionSeq);
        //? if >=1.20.5 {
        RegistryFriendlyByteBuf regBuf = (RegistryFriendlyByteBuf) buf;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = i < hotbar.size() ? hotbar.get(i) : ItemStack.EMPTY;
            ItemStack.OPTIONAL_STREAM_CODEC.encode(regBuf, stack);
        }
        ItemStack.OPTIONAL_STREAM_CODEC.encode(regBuf, offhand);
        //?} else {
        /*for (int i = 0; i < 9; i++) {
            ItemStack stack = i < hotbar.size() ? hotbar.get(i) : ItemStack.EMPTY;
            buf.writeItem(stack);
        }
        buf.writeItem(offhand);
        *///?}
    }

    public static TargetHotbarSyncS2CPacket decode(FriendlyByteBuf buf) {
        int slot = buf.readVarInt();
        int ackSeq = buf.readVarInt();
        List<ItemStack> items = new ArrayList<>(9);
        ItemStack off;
        //? if >=1.20.5 {
        RegistryFriendlyByteBuf regBuf = (RegistryFriendlyByteBuf) buf;
        for (int i = 0; i < 9; i++) {
            items.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(regBuf));
        }
        off = ItemStack.OPTIONAL_STREAM_CODEC.decode(regBuf);
        //?} else {
        /*for (int i = 0; i < 9; i++) {
            items.add(buf.readItem());
        }
        off = buf.readItem();
        *///?}
        return new TargetHotbarSyncS2CPacket(items, off, slot, ackSeq);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ClientControlState.applyHotbarSync(this));
    }
}
