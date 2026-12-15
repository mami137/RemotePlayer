package com.remoteplayer.client.gui;

import com.remoteplayer.client.ClientControlState;
import com.remoteplayer.client.ClientScreenHooks;
import com.remoteplayer.client.ModKeybinds;
import com.remoteplayer.config.ModConfigManager;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.client.Minecraft;
//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Renders a complete vanilla-authentic bottom HUD while controlling a player or mob:
 * - Target Hotbar + Offhand Slot + Item Cooldown overlays
 * - Target Health + Golden Absorption Hearts
 * - Target Armor Bar
 * - Target Hunger + Underwater Oxygen Bubbles
 * - Top-center Disconnect Keybind Hint
 */
public final class ControlHudOverlay {
    //? if >=1.21.11 {
    private static Identifier mcId(String path) {
        return Identifier.withDefaultNamespace(path);
    }

    private static final Identifier HEART_CONTAINER = mcId("hud/heart/container");
    private static final Identifier HEART_FULL = mcId("hud/heart/full");
    private static final Identifier HEART_HALF = mcId("hud/heart/half");
    private static final Identifier HEART_ABSORBING_FULL = mcId("hud/heart/absorbing_full");
    private static final Identifier HEART_ABSORBING_HALF = mcId("hud/heart/absorbing_half");
    private static final Identifier ARMOR_EMPTY = mcId("hud/armor_empty");
    private static final Identifier ARMOR_HALF = mcId("hud/armor_half");
    private static final Identifier ARMOR_FULL = mcId("hud/armor_full");
    private static final Identifier AIR_FULL = mcId("hud/air");
    private static final Identifier AIR_EMPTY = mcId("hud/air_empty");
    private static final Identifier FOOD_EMPTY = mcId("hud/food_empty");
    private static final Identifier FOOD_FULL = mcId("hud/food_full");
    private static final Identifier FOOD_HALF = mcId("hud/food_half");
    private static final Identifier XP_BAR_BG = mcId("hud/experience_bar_background");
    private static final Identifier HOTBAR = mcId("hud/hotbar");
    private static final Identifier HOTBAR_SELECTION = mcId("hud/hotbar_selection");
    private static final Identifier HOTBAR_OFFHAND_LEFT = mcId("hud/hotbar_offhand_left");
    //?} elif >=1.21 {
    /*private static ResourceLocation mcId(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    private static final ResourceLocation HEART_CONTAINER = mcId("hud/heart/container");
    private static final ResourceLocation HEART_FULL = mcId("hud/heart/full");
    private static final ResourceLocation HEART_HALF = mcId("hud/heart/half");
    private static final ResourceLocation HEART_ABSORBING_FULL = mcId("hud/heart/absorbing_full");
    private static final ResourceLocation HEART_ABSORBING_HALF = mcId("hud/heart/absorbing_half");
    private static final ResourceLocation ARMOR_EMPTY = mcId("hud/armor_empty");
    private static final ResourceLocation ARMOR_HALF = mcId("hud/armor_half");
    private static final ResourceLocation ARMOR_FULL = mcId("hud/armor_full");
    private static final ResourceLocation AIR_FULL = mcId("hud/air");
    private static final ResourceLocation AIR_EMPTY = mcId("hud/air_empty");
    private static final ResourceLocation FOOD_EMPTY = mcId("hud/food_empty");
    private static final ResourceLocation FOOD_FULL = mcId("hud/food_full");
    private static final ResourceLocation FOOD_HALF = mcId("hud/food_half");
    private static final ResourceLocation XP_BAR_BG = mcId("hud/experience_bar_background");
    private static final ResourceLocation HOTBAR = mcId("hud/hotbar");
    private static final ResourceLocation HOTBAR_SELECTION = mcId("hud/hotbar_selection");
    private static final ResourceLocation HOTBAR_OFFHAND_LEFT = mcId("hud/hotbar_offhand_left");
    *///?} else {
    /*private static ResourceLocation mcId(String path) {
        return new ResourceLocation("minecraft", path);
    }

    private static final ResourceLocation HEART_CONTAINER = mcId("hud/heart/container");
    private static final ResourceLocation HEART_FULL = mcId("hud/heart/full");
    private static final ResourceLocation HEART_HALF = mcId("hud/heart/half");
    private static final ResourceLocation HEART_ABSORBING_FULL = mcId("hud/heart/absorbing_full");
    private static final ResourceLocation HEART_ABSORBING_HALF = mcId("hud/heart/absorbing_half");
    private static final ResourceLocation ARMOR_EMPTY = mcId("hud/armor_empty");
    private static final ResourceLocation ARMOR_HALF = mcId("hud/armor_half");
    private static final ResourceLocation ARMOR_FULL = mcId("hud/armor_full");
    private static final ResourceLocation AIR_FULL = mcId("hud/air");
    private static final ResourceLocation AIR_EMPTY = mcId("hud/air_empty");
    private static final ResourceLocation FOOD_EMPTY = mcId("hud/food_empty");
    private static final ResourceLocation FOOD_FULL = mcId("hud/food_full");
    private static final ResourceLocation FOOD_HALF = mcId("hud/food_half");
    private static final ResourceLocation XP_BAR_BG = mcId("hud/experience_bar_background");
    private static final ResourceLocation HOTBAR = mcId("hud/hotbar");
    private static final ResourceLocation HOTBAR_SELECTION = mcId("hud/hotbar_selection");
    private static final ResourceLocation HOTBAR_OFFHAND_LEFT = mcId("hud/hotbar_offhand_left");
    private static final ResourceLocation GUI_ICONS_1201 = mcId("textures/gui/icons.png");
    private static final ResourceLocation GUI_WIDGETS_1201 = mcId("textures/gui/widgets.png");
    *///?}

    private ControlHudOverlay() {
    }

    public static void register() {
        //? if >=1.21 {
        ClientGuiEvent.RENDER_HUD.register((guiGraphics, deltaTracker) -> renderHud(GuiDraw.of(guiGraphics)));
        //?} else {
        /*ClientGuiEvent.RENDER_HUD.register((guiGraphics, partialTick) -> renderHud(GuiDraw.of(guiGraphics)));
        *///?}
    }

    private static void renderHud(GuiDraw g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || ClientScreenHooks.isHudHidden(mc)) {
            return;
        }

        if (ClientControlState.isControlling()) {
            renderVanillaTargetBars(g, mc);
            if (ModConfigManager.get().general.showDisconnectHudHint) {
                renderDisconnectHintBanner(g, mc);
            }
        } else if (ClientControlState.isControlled()) {
            renderTargetWarningBanner(g, mc);
        }
    }

    private static void renderVanillaTargetBars(GuiDraw g, Minecraft mc) {
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int leftX = screenWidth / 2 - 91;
        int rightX = screenWidth / 2 + 91;
        int barsY = screenHeight - 39;
        int xpY = screenHeight - 29;
        int hotbarY = screenHeight - 22;

        float health = Math.max(0f, ClientControlState.getTargetHealth());
        float maxHealth = Math.max(1f, ClientControlState.getTargetMaxHealth());
        float absorption = Math.max(0f, ClientControlState.getTargetAbsorption());
        int armor = ClientControlState.getTargetArmor();
        int air = ClientControlState.getTargetAirSupply();
        int maxAir = Math.max(1, ClientControlState.getTargetMaxAirSupply());
        int food = ClientControlState.getTargetFoodLevel();
        boolean isMob = food < 0;

        // 1. Hotbar (182x22) + Offhand Slot at bottom center
        drawSprite(g, HOTBAR, leftX, hotbarY, 182, 22);
        if (isMob) {
            g.fill(leftX + 1, hotbarY + 1, leftX + 181, hotbarY + 21, 0x88101014);
            for (int slot = 0; slot < 9; slot++) {
                int sx = leftX + 3 + slot * 20;
                int sy = hotbarY + 3;
                drawRedCross(g, sx + 3, sy + 3, 10);
            }
        } else {
            int selectedSlot = ClientControlState.getControllerHotbarSlot();
            drawSprite(g, HOTBAR_SELECTION, leftX - 1 + selectedSlot * 20, hotbarY - 1, 24, 23);
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = ClientControlState.getTargetHotbarItem(slot);
                if (!stack.isEmpty()) {
                    int sx = leftX + 3 + slot * 20;
                    int sy = hotbarY + 3;
                    renderSlotItemWithCooldown(g, mc, stack, sx, sy);
                }
            }

            ItemStack offhand = ClientControlState.getTargetOffHandItem();
            if (!offhand.isEmpty()) {
                drawSprite(g, HOTBAR_OFFHAND_LEFT, leftX - 29, hotbarY - 1, 29, 24);
                renderSlotItemWithCooldown(g, mc, offhand, leftX - 26, hotbarY + 3);
            }
        }

        if (!isMob && ClientControlState.isTargetCreative()) {
            return;
        }

        // 2. Experience Bar background
        drawSprite(g, XP_BAR_BG, leftX, xpY, 182, 5);

        // 3. Health + Golden Absorption Hearts + Armor Bar on bottom-left
        int heartRows = 1;
        if (maxHealth <= 40f) {
            int normalHearts = Mth.ceil(maxHealth / 2.0f);
            int absorbHearts = Mth.ceil(absorption / 2.0f);
            int totalHearts = normalHearts + absorbHearts;
            heartRows = Math.max(1, Mth.ceil(totalHearts / 10.0f));
            int healthPoints = Mth.ceil(health);
            int absorbPoints = Mth.ceil(absorption);

            for (int i = totalHearts - 1; i >= 0; i--) {
                int row = i / 10;
                int col = i % 10;
                int hx = leftX + col * 8;
                int hy = barsY - row * 10;

                drawSprite(g, HEART_CONTAINER, hx, hy, 9, 9);
                if (i >= normalHearts) {
                    int absIdx = (i - normalHearts) * 2;
                    if (absIdx + 1 < absorbPoints) {
                        drawSprite(g, HEART_ABSORBING_FULL, hx, hy, 9, 9);
                    } else if (absIdx + 1 == absorbPoints) {
                        drawSprite(g, HEART_ABSORBING_HALF, hx, hy, 9, 9);
                    }
                } else {
                    int heartValue = (i + 1) * 2;
                    if (healthPoints >= heartValue) {
                        drawSprite(g, HEART_FULL, hx, hy, 9, 9);
                    } else if (healthPoints == heartValue - 1) {
                        drawSprite(g, HEART_HALF, hx, hy, 9, 9);
                    }
                }
            }
        } else {
            int scaledPoints = Mth.ceil((health / maxHealth) * 20.0f);
            for (int i = 0; i < 10; i++) {
                int hx = leftX + i * 8;
                drawSprite(g, HEART_CONTAINER, hx, barsY, 9, 9);
                int heartValue = (i + 1) * 2;
                if (scaledPoints >= heartValue) {
                    drawSprite(g, HEART_FULL, hx, barsY, 9, 9);
                } else if (scaledPoints == heartValue - 1) {
                    drawSprite(g, HEART_HALF, hx, barsY, 9, 9);
                }
            }
            String hpLabel = String.format("%.0f/%.0f", health, maxHealth);
            g.drawString(mc.font, hpLabel, leftX, barsY - 10, 0xFFFF5555, true);
            heartRows = 2;
        }

        if (armor > 0) {
            int armorY = barsY - heartRows * 10;
            for (int i = 0; i < 10; i++) {
                int ax = leftX + i * 8;
                int val = i * 2 + 1;
                if (val < armor) {
                    drawSprite(g, ARMOR_FULL, ax, armorY, 9, 9);
                } else if (val == armor) {
                    drawSprite(g, ARMOR_HALF, ax, armorY, 9, 9);
                } else {
                    drawSprite(g, ARMOR_EMPTY, ax, armorY, 9, 9);
                }
            }
        }

        // 4. Hunger (Drumsticks) + Underwater Oxygen Bubbles on bottom-right
        if (!isMob) {
            for (int i = 0; i < 10; i++) {
                int fx = rightX - i * 8 - 9;
                drawSprite(g, FOOD_EMPTY, fx, barsY, 9, 9);
                int foodValue = i * 2 + 1;
                if (food > foodValue) {
                    drawSprite(g, FOOD_FULL, fx, barsY, 9, 9);
                } else if (food == foodValue) {
                    drawSprite(g, FOOD_HALF, fx, barsY, 9, 9);
                }
            }

            if (air < maxAir) {
                int airY = barsY - 10;
                int fullBubbles = Mth.ceil(((double) Math.max(0, air - 2) * 10.0D) / (double) maxAir);
                int totalBubbles = Mth.ceil(((double) Math.max(0, air) * 10.0D) / (double) maxAir);
                for (int i = 0; i < totalBubbles; i++) {
                    int bx = rightX - i * 8 - 9;
                    drawSprite(g, i < fullBubbles ? AIR_FULL : AIR_EMPTY, bx, airY, 9, 9);
                }
            }
        } else {
            int foodLeft = rightX - 81;
            for (int i = 0; i < 10; i++) {
                int fx = rightX - i * 8 - 9;
                drawSprite(g, FOOD_EMPTY, fx, barsY, 9, 9);
            }
            g.fill(foodLeft, barsY, rightX, barsY + 9, 0x66101014);
            g.fill(foodLeft + 1, barsY + 4, rightX - 1, barsY + 5, 0xDDE03131);
            drawRedCross(g, foodLeft + 36, barsY, 9);
        }
    }

    private static void renderSlotItemWithCooldown(GuiDraw g, Minecraft mc, ItemStack stack, int sx, int sy) {
        g.renderItem(stack, sx, sy);
        g.renderItemDecorations(mc.font, stack, sx, sy);
        float cdPct = ClientControlState.getLocalItemCooldownPercent(stack.getItem());
        if (cdPct > 0.0F) {
            int cdTop = sy + Mth.floor(16.0F * (1.0F - cdPct));
            int cdBottom = cdTop + Mth.ceil(16.0F * cdPct);
            g.fill(sx, cdTop, sx + 16, cdBottom, 0x7FFFFFFF);
        }
    }

    private static void drawRedCross(GuiDraw g, int x, int y, int size) {
        int color = 0xE6EF4444;
        for (int i = 0; i < size; i++) {
            g.fill(x + i, y + i, x + i + 2, y + i + 1, color);
            g.fill(x + (size - 1 - i), y + i, x + (size - 1 - i) + 2, y + i + 1, color);
        }
    }

    //? if >=1.21.11 {
    private static void drawSprite(GuiDraw g, Identifier sprite, int x, int y, int w, int h) {
        g.raw().blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
    }
    //?} elif >=1.21.6 {
    /*private static void drawSprite(GuiDraw g, ResourceLocation sprite, int x, int y, int w, int h) {
        g.raw().blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
    }
    *///?} elif >=1.21.2 {
    /*private static void drawSprite(GuiDraw g, ResourceLocation sprite, int x, int y, int w, int h) {
        g.raw().blitSprite(RenderType::guiTextured, sprite, x, y, w, h);
    }
    *///?} elif >=1.20.2 {
    /*private static void drawSprite(GuiDraw g, ResourceLocation sprite, int x, int y, int w, int h) {
        g.raw().blitSprite(sprite, x, y, w, h);
    }
    *///?} else {
    /*private static void drawSprite(GuiDraw g, ResourceLocation sprite, int x, int y, int w, int h) {
        if (sprite == HOTBAR) {
            g.raw().blit(GUI_WIDGETS_1201, x, y, 0, 0, 182, 22);
        } else if (sprite == HOTBAR_SELECTION) {
            g.raw().blit(GUI_WIDGETS_1201, x, y, 0, 22, 24, 24);
        } else if (sprite == HOTBAR_OFFHAND_LEFT) {
            g.raw().blit(GUI_WIDGETS_1201, x, y, 24, 22, 29, 24);
        } else if (sprite == XP_BAR_BG) {
            g.raw().blit(GUI_ICONS_1201, x, y, 0, 64, 182, 5);
        } else if (sprite == HEART_CONTAINER) {
            g.raw().blit(GUI_ICONS_1201, x, y, 16, 0, 9, 9);
        } else if (sprite == HEART_FULL) {
            g.raw().blit(GUI_ICONS_1201, x, y, 52, 0, 9, 9);
        } else if (sprite == HEART_HALF) {
            g.raw().blit(GUI_ICONS_1201, x, y, 61, 0, 9, 9);
        } else if (sprite == HEART_ABSORBING_FULL) {
            g.raw().blit(GUI_ICONS_1201, x, y, 160, 0, 9, 9);
        } else if (sprite == HEART_ABSORBING_HALF) {
            g.raw().blit(GUI_ICONS_1201, x, y, 169, 0, 9, 9);
        } else if (sprite == ARMOR_EMPTY) {
            g.raw().blit(GUI_ICONS_1201, x, y, 16, 9, 9, 9);
        } else if (sprite == ARMOR_HALF) {
            g.raw().blit(GUI_ICONS_1201, x, y, 25, 9, 9, 9);
        } else if (sprite == ARMOR_FULL) {
            g.raw().blit(GUI_ICONS_1201, x, y, 34, 9, 9, 9);
        } else if (sprite == FOOD_EMPTY) {
            g.raw().blit(GUI_ICONS_1201, x, y, 16, 27, 9, 9);
        } else if (sprite == FOOD_FULL) {
            g.raw().blit(GUI_ICONS_1201, x, y, 52, 27, 9, 9);
        } else if (sprite == FOOD_HALF) {
            g.raw().blit(GUI_ICONS_1201, x, y, 61, 27, 9, 9);
        } else if (sprite == AIR_FULL) {
            g.raw().blit(GUI_ICONS_1201, x, y, 16, 18, 9, 9);
        } else if (sprite == AIR_EMPTY) {
            g.raw().blit(GUI_ICONS_1201, x, y, 25, 18, 9, 9);
        }
    }
    *///?}

    private static void renderDisconnectHintBanner(GuiDraw g, Minecraft mc) {
        String boundKey = ModKeybinds.DISCONNECT_KEY.getTranslatedKeyMessage().getString();
        Component hint = Component.translatable("hud.remoteplayer.disconnect_hint", boundKey);
        int textWidth = mc.font.width(hint);
        int boxWidth = textWidth + 14;
        int boxX = (mc.getWindow().getGuiScaledWidth() - boxWidth) / 2;
        int boxY = 8;

        g.fill(boxX - 1, boxY - 1, boxX + boxWidth + 1, boxY + 15, 0xAA38BDF8);
        g.fill(boxX, boxY, boxX + boxWidth, boxY + 14, 0xB80B111D);
        g.drawString(mc.font, hint, boxX + 7, boxY + 3, 0xFFE2E8F0, false);
    }

    private static void renderTargetWarningBanner(GuiDraw g, Minecraft mc) {
        Component warning = Component.translatable("hud.remoteplayer.being_controlled", ClientControlState.getPartnerName());
        int textWidth = mc.font.width(warning);
        int boxWidth = textWidth + 16;
        int boxX = (mc.getWindow().getGuiScaledWidth() - boxWidth) / 2;
        int boxY = 10;

        g.fill(boxX - 1, boxY - 1, boxX + boxWidth + 1, boxY + 17, 0xFFEF4444);
        g.fill(boxX, boxY, boxX + boxWidth, boxY + 16, 0xCC0D131F);
        g.drawString(mc.font, warning, boxX + 8, boxY + 4, 0xFFFCA5A5, false);
    }
}
