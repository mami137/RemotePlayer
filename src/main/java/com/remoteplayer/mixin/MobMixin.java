package com.remoteplayer.mixin;

import com.remoteplayer.server.ControlSessionManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses all vanilla Mob AI (GoalSelector, TargetSelector, MoveControl, Wither side-heads,
 * Evoker auto-Vex summoning, Warden Brain, etc.) while the mob is actively controlled by a player,
 * while keeping physics, gravity, collisions, and damage intact.
 */
@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
    protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$cancelAiWhileControlled(CallbackInfo ci) {
        if (ControlSessionManager.isMobControlled(this.getUUID())) {
            ci.cancel();
        }
    }
}
