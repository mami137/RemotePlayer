package com.remoteplayer.mixin;

import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Buffers stale incoming server block updates during 0 ms block prediction, deduplicates any
 * local/level-event sounds already predicted by the Controller, and mutes local world sounds on an
 * unfocused Controlled Target window so multi-instance testing on one PC never echoes audio.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "destroyBlockProgress", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$filterDelayedTargetCrackEcho(int breakerId, BlockPos pos, int progress, CallbackInfo ci) {
        if (ClientControlState.isControlling()
                && breakerId != ClientControlState.LOCAL_PREDICTED_BREAKER_ID
                && breakerId == ClientControlState.getPartnerEntityId()) {
            ci.cancel();
        }
    }

    //? if >=1.20.2 {
    @Inject(method = "setServerVerifiedBlockState", at = @At("HEAD"), cancellable = true)
    private void remoteplayer$bufferStaleBlockEchoDuringPrediction(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
        if (ClientControlState.shouldBufferServerBlockUpdate(pos, state)) {
            ci.cancel();
        }
    }
    //?}

    @Inject(
            method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void remoteplayer$filterPositionalLocalSound(
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay,
            CallbackInfo ci
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientControlState.isControlled() && !mc.isWindowActive()) {
            ci.cancel();
            return;
        }
        if (ClientControlState.isControlling() && ClientControlState.shouldSuppressServerSoundEcho(sound, x, y, z)) {
            ci.cancel();
        }
    }

    //? if >=1.20.5 {
    @Inject(
            method = "playLocalSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void remoteplayer$muteUnfocusedControlledEntityLocalSound(
            Entity entity,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            CallbackInfo ci
    ) {
        if (ClientControlState.isControlled() && !Minecraft.getInstance().isWindowActive()) {
            ci.cancel();
        }
    }
    //?}
}
