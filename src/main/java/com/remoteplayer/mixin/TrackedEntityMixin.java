package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Redirects vanilla entity-tracking distance checks to the controlled Target entity's position
 * so the Target and all surrounding entities stay synced smoothly at unlimited distance.
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class TrackedEntityMixin {
    @Redirect(
            method = "updatePlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;position()Lnet/minecraft/world/phys/Vec3;"
            )
    )
    private Vec3 remoteplayer$redirectTrackerPosition(ServerPlayer player) {
        Entity controlled = ControlSessionManager.getControlledEntity(player);
        return controlled != null ? controlled.position() : player.position();
    }
}
