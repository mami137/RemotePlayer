package com.remoteplayer.client;

import com.remoteplayer.client.gui.RemotePlayerConfigScreen;
import com.remoteplayer.client.gui.TabletScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.Nullable;

/**
 * Client-only screen opener & HUD state bridge across 1.20.1 - 26.3.
 * Called exclusively inside Env.CLIENT guards so dedicated servers never load client Screen classes.
 */
public final class ClientScreenHooks {
    private ClientScreenHooks() {
    }

    @Nullable
    public static Screen currentScreen(Minecraft mc) {
        //? if >=26.2 {
        /*return mc.gui.screen();
        *///?} else {
        return mc.screen;
        //?}
    }

    public static void setScreen(Minecraft mc, @Nullable Screen screen) {
        //? if >=26.2 {
        /*mc.gui.setScreen(screen);
        *///?} else {
        mc.setScreen(screen);
        //?}
    }

    public static boolean isHudHidden(Minecraft mc) {
        //? if >=26.2 {
        /*return mc.gui.hud.isHidden();
        *///?} else {
        return mc.options.hideGui;
        //?}
    }

    public static void openTabletScreen(InteractionHand hand) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            setScreen(minecraft, new TabletScreen(hand));
        }
    }

    public static void openConfigScreen(@Nullable Screen parent) {
        setScreen(Minecraft.getInstance(), new RemotePlayerConfigScreen(parent));
    }
}
