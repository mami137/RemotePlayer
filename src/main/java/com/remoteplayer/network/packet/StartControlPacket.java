package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.util.PlayerMessages;
import com.remoteplayer.data.TabletData;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.item.TabletTier;
import com.remoteplayer.network.ModPacket;
import com.remoteplayer.server.ControlSessionManager;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * C2S packet sent when a player selects a linked player or mob from TabletScreen.
 */
public record StartControlPacket(UUID targetUuid) implements ModPacket {
    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("start_control");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("start_control");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<StartControlPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
    }

    public static StartControlPacket decode(FriendlyByteBuf buf) {
        return new StartControlPacket(buf.readUUID());
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer controller)) {
            return;
        }
        if (controller.getUUID().equals(targetUuid)) {
            return;
        }

        // Strictly verify the held physical Control Tablet contains this target
        ItemStack tabletStack = findHeldTabletWithTarget(controller, targetUuid);
        if (tabletStack.isEmpty() || !(tabletStack.getItem() instanceof ControlTabletItem tabletItem)) {
            PlayerMessages.sendOverlay(
                    controller,
                    Component.translatable("message.remoteplayer.target_not_linked").withStyle(ChatFormatting.RED)
            );
            return;
        }

        TabletTier tier = tabletItem.getTier();

        ServerPlayer targetPlayer = controller.level().getServer().getPlayerList().getPlayer(targetUuid);
        if (targetPlayer != null) {
            ControlSessionManager.startSession(controller, targetPlayer, tier, tabletStack);
            return;
        }

        if (controller.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(targetUuid);
            if (entity instanceof LivingEntity livingTarget && !(entity instanceof ServerPlayer)) {
                ControlSessionManager.startMobSession(controller, livingTarget, tier, tabletStack);
                return;
            }
        }

        PlayerMessages.sendOverlay(
                controller,
                Component.translatable("message.remoteplayer.target_offline").withStyle(ChatFormatting.RED)
        );
    }

    private static ItemStack findHeldTabletWithTarget(ServerPlayer player, UUID targetUuid) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof ControlTabletItem) {
                TabletData data = TabletDataStorage.get(stack);
                if (data.contains(targetUuid)) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
