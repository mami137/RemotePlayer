package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.util.PlayerMessages;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * C2S packet sent when a player clicks the Unlink/Remove button for an entry in TabletScreen.
 */
public record UnlinkPlayerPacket(UUID targetUuid, boolean offhand) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("unlink_player");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("unlink_player");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<UnlinkPlayerPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeUUID(targetUuid);
        buf.writeBoolean(offhand);
    }

    public static UnlinkPlayerPacket decode(FriendlyByteBuf buf) {
        return new UnlinkPlayerPacket(buf.readUUID(), buf.readBoolean());
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        InteractionHand hand = offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ControlTabletItem)) {
            return;
        }

        if (TabletDataStorage.removePlayer(stack, targetUuid)) {
            PlayerMessages.sendOverlay(
                    player,
                    Component.translatable("message.remoteplayer.player_unlinked").withStyle(ChatFormatting.YELLOW)
            );
        }
    }
}
