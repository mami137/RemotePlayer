package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Forces vanilla ServerEntity to broadcast position/rotation updates every single tick (20 Hz)
 * instead of every 3 ticks (6.6 Hz) for any actively controlled player or mob,
 * eliminating ~150 ms of server broadcast delay with zero rubberbanding.
 */
@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow
    @Final
    private Entity entity;

    @Shadow
    @Final
    private int updateInterval;

    @Redirect(
            method = "sendChanges",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/server/level/ServerEntity;updateInterval:I"
            )
    )
    private int remoteplayer$syncEveryTickWhenControlled(ServerEntity instance) {
        return ControlSessionManager.isAnyControlled(this.entity.getUUID()) ? 1 : this.updateInterval;
    }
}
