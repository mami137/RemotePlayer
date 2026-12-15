package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
//? if >=1.21.2 {
import net.minecraft.world.level.ServerExplosion;
//?} else {
/*import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
*///?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Prevents TNT, Creeper, Wither, Ghast, and Crystal explosions from breaking
 * any blocks inside an active RemotePlayer protective shield dome.
 */
//? if >=1.21.2 {
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "interactWithBlocks", at = @At("HEAD"))
    private void remoteplayer$protectShieldedBlocks(List<BlockPos> blocks, CallbackInfo ci) {
        blocks.removeIf(pos -> ControlSessionManager.isBlockProtectedByShield(this.level, pos));
    }
}
//?} else {
/*@Mixin(Explosion.class)
public abstract class ServerExplosionMixin {
    @Shadow
    @Final
    private Level level;

    @Shadow
    @Final
    private ObjectArrayList<BlockPos> toBlow;

    @Inject(method = "finalizeExplosion", at = @At("HEAD"))
    private void remoteplayer$protectShieldedBlocks(boolean spawnParticles, CallbackInfo ci) {
        if (this.level instanceof ServerLevel serverLevel) {
            this.toBlow.removeIf(pos -> ControlSessionManager.isBlockProtectedByShield(serverLevel, pos));
        }
    }
}
*///?}
