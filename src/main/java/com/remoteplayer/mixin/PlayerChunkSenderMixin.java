package com.remoteplayer.mixin;

//? if >=1.20.2 {
import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prioritizes sending chunks closest to the controlled Target entity first rather than sorting
 * by distance to the Controller's stationary body.
 */
@Mixin(PlayerChunkSender.class)
public abstract class PlayerChunkSenderMixin {
    @Redirect(
            method = "sendNextChunks",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"
            )
    )
    private ChunkPos remoteplayer$prioritizeChunksNearControlledTarget(ServerPlayer player) {
        Entity controlled = ControlSessionManager.getControlledEntity(player);
        return controlled != null ? controlled.chunkPosition() : player.chunkPosition();
    }
}
//?}
