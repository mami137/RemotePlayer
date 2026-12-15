package com.remoteplayer.network.packet;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.network.ModPacket;
import com.remoteplayer.server.ControlSessionManager;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;

//? if >=1.20.5 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

/**
 * 1-hop C2S packet executing world and item interactions directly on the authoritative Server.
 */
public record DirectWorldActionC2SPacket(
        ActionType actionType,
        int actionSeq,
        boolean hasPos,
        double predX,
        double predY,
        double predZ,
        boolean predOnGround,
        boolean predFlying,
        float yRot,
        float xRot,
        int hotbarSlot,
        boolean sneaking,
        InteractionHand hand,
        BlockPos blockPos,
        Direction direction,
        BlockHitResult blockHitResult,
        int targetEntityId
) implements ModPacket {

    public enum ActionType {
        START_BREAK_BLOCK,
        FINISH_BREAK_BLOCK,
        ABORT_BREAK_BLOCK,
        CREATIVE_BREAK_BLOCK,
        USE_ON_BLOCK,
        USE_ITEM,
        RELEASE_USE_ITEM,
        ATTACK_ENTITY,
        INTERACT_ENTITY,
        PICK_BLOCK
    }

    //? if >=1.21.11 {
    public static final Identifier ID = RemotePlayerMod.id("direct_world_action");
    //?} else {
    /*public static final ResourceLocation ID = RemotePlayerMod.id("direct_world_action");
    *///?}

    //? if >=1.20.5 {
    public static final CustomPacketPayload.Type<DirectWorldActionC2SPacket> TYPE = new CustomPacketPayload.Type<>(ID);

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
        buf.writeEnum(actionType);
        buf.writeVarInt(actionSeq);
        buf.writeBoolean(hasPos);
        if (hasPos) {
            buf.writeDouble(predX);
            buf.writeDouble(predY);
            buf.writeDouble(predZ);
            buf.writeBoolean(predOnGround);
            buf.writeBoolean(predFlying);
        }
        buf.writeFloat(yRot);
        buf.writeFloat(xRot);
        buf.writeVarInt(hotbarSlot);
        buf.writeBoolean(sneaking);

        switch (actionType) {
            case START_BREAK_BLOCK, FINISH_BREAK_BLOCK, CREATIVE_BREAK_BLOCK -> {
                buf.writeBlockPos(blockPos);
                buf.writeEnum(direction);
            }
            case ABORT_BREAK_BLOCK -> buf.writeBlockPos(blockPos);
            case USE_ON_BLOCK -> {
                buf.writeEnum(hand);
                //? if >=26.3 {
                /*BlockHitResult.STREAM_CODEC.encode(buf, blockHitResult);
                *///?} else {
                buf.writeBlockHitResult(blockHitResult);
                //?}
            }
            case USE_ITEM, RELEASE_USE_ITEM -> buf.writeEnum(hand);
            case ATTACK_ENTITY -> buf.writeVarInt(targetEntityId);
            case INTERACT_ENTITY -> {
                buf.writeVarInt(targetEntityId);
                buf.writeEnum(hand);
            }
            case PICK_BLOCK -> {
                buf.writeBoolean(blockPos != null);
                if (blockPos != null) {
                    buf.writeBlockPos(blockPos);
                }
                buf.writeVarInt(targetEntityId);
            }
        }
    }

    public static DirectWorldActionC2SPacket decode(FriendlyByteBuf buf) {
        ActionType actionType = buf.readEnum(ActionType.class);
        int actionSeq = buf.readVarInt();
        boolean hasPos = buf.readBoolean();
        double predX = 0.0D;
        double predY = 0.0D;
        double predZ = 0.0D;
        boolean predOnGround = true;
        boolean predFlying = false;
        if (hasPos) {
            predX = buf.readDouble();
            predY = buf.readDouble();
            predZ = buf.readDouble();
            predOnGround = buf.readBoolean();
            predFlying = buf.readBoolean();
        }
        float yRot = buf.readFloat();
        float xRot = buf.readFloat();
        int hotbarSlot = buf.readVarInt();
        boolean sneaking = buf.readBoolean();

        InteractionHand hand = InteractionHand.MAIN_HAND;
        BlockPos blockPos = null;
        Direction direction = Direction.UP;
        BlockHitResult blockHitResult = null;
        int targetEntityId = -1;

        switch (actionType) {
            case START_BREAK_BLOCK, FINISH_BREAK_BLOCK, CREATIVE_BREAK_BLOCK -> {
                blockPos = buf.readBlockPos();
                direction = buf.readEnum(Direction.class);
            }
            case ABORT_BREAK_BLOCK -> blockPos = buf.readBlockPos();
            case USE_ON_BLOCK -> {
                hand = buf.readEnum(InteractionHand.class);
                //? if >=26.3 {
                /*blockHitResult = BlockHitResult.STREAM_CODEC.decode(buf);
                *///?} else {
                blockHitResult = buf.readBlockHitResult();
                //?}
            }
            case USE_ITEM, RELEASE_USE_ITEM -> hand = buf.readEnum(InteractionHand.class);
            case ATTACK_ENTITY -> targetEntityId = buf.readVarInt();
            case INTERACT_ENTITY -> {
                targetEntityId = buf.readVarInt();
                hand = buf.readEnum(InteractionHand.class);
            }
            case PICK_BLOCK -> {
                if (buf.readBoolean()) {
                    blockPos = buf.readBlockPos();
                }
                targetEntityId = buf.readVarInt();
            }
        }

        return new DirectWorldActionC2SPacket(
                actionType, actionSeq, hasPos, predX, predY, predZ, predOnGround, predFlying,
                yRot, xRot, hotbarSlot, sneaking, hand, blockPos, direction, blockHitResult, targetEntityId
        );
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer controller) {
            ControlSessionManager.handleDirectWorldAction(controller, this);
        }
    }
}
