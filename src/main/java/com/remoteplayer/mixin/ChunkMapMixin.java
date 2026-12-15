package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.EntityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Redirects both ChunkMap chunk-loading tickets (DistanceManager SectionPos in move / updatePlayerPos)
 * and ChunkTrackingView centers (updateChunkTracking) to the controlled Target entity so chunks
 * generate, simulate, and stream seamlessly at unlimited distance for both Players and Mobs.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Redirect(
            method = {"move", "updatePlayerPos"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/SectionPos;of(Lnet/minecraft/world/level/entity/EntityAccess;)Lnet/minecraft/core/SectionPos;"
            )
    )
    private SectionPos remoteplayer$redirectTicketSectionPos(EntityAccess entityAccess) {
        if (entityAccess instanceof ServerPlayer player) {
            Entity controlled = ControlSessionManager.getControlledEntity(player);
            if (controlled != null) {
                return SectionPos.of(controlled);
            }
        }
        return SectionPos.of(entityAccess);
    }

    //? if >=1.20.2 {
    @Redirect(
            method = "updateChunkTracking",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"
            )
    )
    private ChunkPos remoteplayer$redirectChunkCenter(ServerPlayer player) {
        Entity controlled = ControlSessionManager.getControlledEntity(player);
        return controlled != null ? controlled.chunkPosition() : player.chunkPosition();
    }
    //?}
}
