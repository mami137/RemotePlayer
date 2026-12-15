package com.remoteplayer.client.gui;

import net.minecraft.client.gui.Font;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * Cross-version 2D GUI drawing adapter bridging {@code GuiGraphics} (1.20.1 - 1.21.11)
 * and {@code GuiGraphicsExtractor} (26.1+).
 */
public final class GuiDraw {
    //? if >=26.1 {
    /*private final GuiGraphicsExtractor raw;

    private GuiDraw(GuiGraphicsExtractor raw) {
        this.raw = raw;
    }

    public static GuiDraw of(GuiGraphicsExtractor raw) {
        return new GuiDraw(raw);
    }

    public GuiGraphicsExtractor raw() {
        return this.raw;
    }
    *///?} else {
    private final GuiGraphics raw;

    private GuiDraw(GuiGraphics raw) {
        this.raw = raw;
    }

    public static GuiDraw of(GuiGraphics raw) {
        return new GuiDraw(raw);
    }

    public GuiGraphics raw() {
        return this.raw;
    }
    //?}

    public void fill(int x1, int y1, int x2, int y2, int color) {
        this.raw.fill(x1, y1, x2, y2, color);
    }

    public void drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        //? if >=26.1 {
        /*this.raw.text(font, text, x, y, color, shadow);
        *///?} else {
        this.raw.drawString(font, text, x, y, color, shadow);
        //?}
    }

    public void drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        //? if >=26.1 {
        /*this.raw.text(font, text, x, y, color, shadow);
        *///?} else {
        this.raw.drawString(font, text, x, y, color, shadow);
        //?}
    }

    public void drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        //? if >=26.1 {
        /*this.raw.text(font, text, x, y, color, shadow);
        *///?} else {
        this.raw.drawString(font, text, x, y, color, shadow);
        //?}
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        //? if >=26.1 {
        /*this.raw.centeredText(font, text, x, y, color);
        *///?} else {
        this.raw.drawCenteredString(font, text, x, y, color);
        //?}
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        //? if >=26.1 {
        /*this.raw.centeredText(font, text, x, y, color);
        *///?} else {
        this.raw.drawCenteredString(font, text, x, y, color);
        //?}
    }

    public void renderItem(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        /*this.raw.item(stack, x, y);
        *///?} else {
        this.raw.renderItem(stack, x, y);
        //?}
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        /*this.raw.fakeItem(stack, x, y);
        *///?} else {
        this.raw.renderFakeItem(stack, x, y);
        //?}
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
        //? if >=26.1 {
        /*this.raw.itemDecorations(font, stack, x, y);
        *///?} else {
        this.raw.renderItemDecorations(font, stack, x, y);
        //?}
    }
}
