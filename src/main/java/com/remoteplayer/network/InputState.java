package com.remoteplayer.network;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Snapshot of controller inputs and client-predicted kinematics (including flight state)
 * transmitted to keep Controller, Server, and Target locked with 0 ms local latency.
 */
public record InputState(
        float forwardImpulse,
        float leftImpulse,
        boolean jump,
        boolean shift,
        boolean sprint,
        float yRot,
        float xRot,
        int selectedHotbarSlot,
        boolean attackHeld,
        boolean useHeld,
        boolean pickBlock,
        boolean hasPrediction,
        double predX,
        double predY,
        double predZ,
        float predVx,
        float predVy,
        float predVz,
        boolean predOnGround,
        boolean predFlying
) {
    public static final InputState EMPTY = new InputState(
            0f, 0f, false, false, false, 0f, 0f, 0, false, false, false
    );

    public InputState(
            float forwardImpulse,
            float leftImpulse,
            boolean jump,
            boolean shift,
            boolean sprint,
            float yRot,
            float xRot,
            int selectedHotbarSlot,
            boolean attackHeld,
            boolean useHeld,
            boolean pickBlock
    ) {
        this(
                forwardImpulse, leftImpulse, jump, shift, sprint,
                yRot, xRot, selectedHotbarSlot, attackHeld, useHeld, pickBlock,
                false, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F, 0.0F, false, false
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(forwardImpulse);
        buf.writeFloat(leftImpulse);
        buf.writeBoolean(jump);
        buf.writeBoolean(shift);
        buf.writeBoolean(sprint);
        buf.writeFloat(yRot);
        buf.writeFloat(xRot);
        buf.writeVarInt(selectedHotbarSlot);
        buf.writeBoolean(attackHeld);
        buf.writeBoolean(useHeld);
        buf.writeBoolean(pickBlock);
        buf.writeBoolean(hasPrediction);
        if (hasPrediction) {
            buf.writeDouble(predX);
            buf.writeDouble(predY);
            buf.writeDouble(predZ);
            buf.writeFloat(predVx);
            buf.writeFloat(predVy);
            buf.writeFloat(predVz);
            buf.writeBoolean(predOnGround);
            buf.writeBoolean(predFlying);
        }
    }

    public static InputState decode(FriendlyByteBuf buf) {
        float forwardImpulse = buf.readFloat();
        float leftImpulse = buf.readFloat();
        boolean jump = buf.readBoolean();
        boolean shift = buf.readBoolean();
        boolean sprint = buf.readBoolean();
        float yRot = buf.readFloat();
        float xRot = buf.readFloat();
        int selectedHotbarSlot = buf.readVarInt();
        boolean attackHeld = buf.readBoolean();
        boolean useHeld = buf.readBoolean();
        boolean pickBlock = buf.readBoolean();
        boolean hasPrediction = buf.readBoolean();
        if (hasPrediction) {
            return new InputState(
                    forwardImpulse, leftImpulse, jump, shift, sprint,
                    yRot, xRot, selectedHotbarSlot, attackHeld, useHeld, pickBlock,
                    true,
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readBoolean(),
                    buf.readBoolean()
            );
        }
        return new InputState(
                forwardImpulse, leftImpulse, jump, shift, sprint,
                yRot, xRot, selectedHotbarSlot, attackHeld, useHeld, pickBlock
        );
    }
}
