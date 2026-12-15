package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Routes positional world sounds and level events (block place/break, doors, chests, explosions, mobs)
 * to each Controller based on the controlled entity's position instead of the Controller's AFK body.
 *
 * Vanilla "except" semantics are strictly preserved: the player who caused a sound (e.g. the controlled
 * Target's body) never receives it back from the server. The Controller still receives it, and its client
 * (ClientPacketListenerMixin) drops only the exact sounds it already predicted at 0 ms, so predicted
 * actions are heard exactly once while non-predicted ones (doors, levers, flint and steel...) stay audible.
 */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Shadow
    @Final
    private List<ServerPlayer> players;

    @Inject(method = "broadcast", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$routeBroadcastToControlledEars(
            @Nullable Player except,
            double x,
            double y,
            double z,
            double distance,
            ResourceKey<Level> dimension,
            Packet<?> packet,
            CallbackInfo ci
    ) {
        if (!ControlSessionManager.hasAnyActiveSessions()) {
            return;
        }

        double maxDistSq = distance * distance;
        for (int i = 0; i < this.players.size(); i++) {
            ServerPlayer listener = this.players.get(i);
            if (listener == except) {
                continue;
            }

            Entity controlled = ControlSessionManager.getControlledEntity(listener);
            Entity earEntity = controlled != null ? controlled : listener;

            if (earEntity.level().dimension() != dimension) {
                continue;
            }
            double dx = x - earEntity.getX();
            double dy = y - earEntity.getY();
            double dz = z - earEntity.getZ();
            if (dx * dx + dy * dy + dz * dz < maxDistSq) {
                listener.connection.send(packet);
            }
        }
        ci.cancel();
    }
}
