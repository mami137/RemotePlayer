package com.remoteplayer.mixin;

//? if >=1.21.9 {
import com.remoteplayer.client.ClientControlState;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//?}
//? if >=26.2 {
/*import net.minecraft.client.renderer.extract.LevelExtractor;
*///?} else {
import net.minecraft.client.renderer.LevelRenderer;
//?}
import org.spongepowered.asm.mixin.Mixin;

/**
 * Allows the Controller's own LocalPlayer body to render visibly in the world
 * when viewing through another player or mob's camera (1.21.9+ / 26.x).
 */
//? if >=26.2 {
/*@Mixin(LevelExtractor.class)
*///?} else {
@Mixin(LevelRenderer.class)
//?}
public abstract class LevelRendererMixin {
    //? if >=1.21.11 {
    @Redirect(
            method = "extractVisibleEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Camera;entity()Lnet/minecraft/world/entity/Entity;",
                    ordinal = 3
            )
    )
    private Entity remoteplayer$allowLocalPlayerRender(Camera camera) {
        if (ClientControlState.isControlling()) {
            return Minecraft.getInstance().player;
        }
        return camera.entity();
    }
    //?} elif >=1.21.9 {
    /*@Redirect(
            method = "extractVisibleEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Camera;getEntity()Lnet/minecraft/world/entity/Entity;",
                    ordinal = 3
            )
    )
    private Entity remoteplayer$allowLocalPlayerRender(Camera camera) {
        if (ClientControlState.isControlling()) {
            return Minecraft.getInstance().player;
        }
        return camera.getEntity();
    }
    *///?}
}
