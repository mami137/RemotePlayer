package com.remoteplayer.util;

//? if >=26.3 {
/*import net.minecraft.world.item.component.SwingAnimation;
*///?}
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
//? if >=26.2 {
/*import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.parrot.Parrot;
*///?} else {
import net.minecraft.world.entity.animal.FlyingAnimal;
//?}

/**
 * Cross-version entity helpers bridging 1.20.1 - 26.3 entity APIs
 * (arm swing components, velocity sync flags, and flying animal classification).
 */
public final class EntityCompat {
    private EntityCompat() {
    }

    public static void swing(LivingEntity entity, InteractionHand hand, boolean broadcastToSelf) {
        //? if >=26.3 {
        /*entity.swing(hand, SwingAnimation.DEFAULT, broadcastToSelf);
        *///?} else {
        entity.swing(hand, broadcastToSelf);
        //?}
    }

    public static void swing(LivingEntity entity, InteractionHand hand) {
        //? if >=26.3 {
        /*entity.swing(hand, SwingAnimation.DEFAULT, false);
        *///?} else {
        entity.swing(hand);
        //?}
    }

    public static void markVelocityChanged(Entity entity) {
        //? if >=26.3 {
        /*entity.syncVelocity = true;
        *///?} else {
        entity.hurtMarked = true;
        //?}
    }

    public static boolean isFlyingAnimal(LivingEntity entity) {
        //? if >=26.2 {
        /*return entity instanceof Bee || entity instanceof Parrot || entity instanceof HappyGhast;
        *///?} else {
        return entity instanceof FlyingAnimal;
        //?}
    }
}
