package com.remoteplayer.client.gui;

import com.remoteplayer.config.ModConfig;
import com.remoteplayer.data.LinkedPlayer;
import com.remoteplayer.data.TabletData;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.item.TabletTier;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.StartControlPacket;
import com.remoteplayer.network.packet.UnlinkPlayerPacket;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
//?}
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
import net.minecraft.client.input.InputWithModifiers;
//?}
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
//? if <1.21.2 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Modern dark-themed Control Tablet UI centered on the screen.
 * Supports unlimited linked players & mobs with clean pagination and mouse-wheel scrolling.
 */
public class TabletScreen extends Screen {
    private static final int TABLET_WIDTH = 286;
    private static final int HEADER_HEIGHT = 34;
    private static final int ROW_HEIGHT = 22;
    private static final int ROW_GAP = 4;
    private static final int ROWS_PER_PAGE = 8;
    private static final int PADDING = 12;
    private static final int UNLINK_BTN_WIDTH = 22;
    private static final int UNLINK_BTN_GAP = 4;
    private static final int FOOTER_HEIGHT = 24;

    private static final int COLOR_BACKDROP = 0x9906080D;
    private static final int COLOR_BEZEL = 0xFF0E131D;
    private static final int COLOR_BEZEL_BORDER = 0xFF2B3B54;
    private static final int COLOR_SCREEN_BG = 0xFF131A26;
    private static final int COLOR_HEADER_BG = 0xFF182233;
    private static final int COLOR_ACCENT = 0xFF38BDF8;
    private static final int COLOR_TEXT_PRIMARY = 0xFFE2E8F0;
    private static final int COLOR_TEXT_MUTED = 0xFF94A3B8;
    private static final int COLOR_ONLINE = 0xFF22C55E;
    private static final int COLOR_OFFLINE = 0xFFEF4444;
    private static final int COLOR_MOB = 0xFFA855F7;

    private final InteractionHand hand;
    private int panelLeft;
    private int panelTop;
    private int panelHeight;
    private int currentPage = 0;
    private int totalPages = 1;
    private TabletData currentData = TabletData.EMPTY;
    private TabletTier currentTier = TabletTier.MK4;
    private ModConfig.TierSettings currentTierSettings = ModConfig.TierSettings.defaultFor(TabletTier.MK4);

    public TabletScreen(InteractionHand hand) {
        super(Component.translatable("screen.remoteplayer.tablet.title"));
        this.hand = hand;
    }

    @Override
    protected void init() {
        super.init();
        refreshEntries();
    }

    @Override
    public void tick() {
        super.tick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            TabletData latest = TabletDataStorage.get(mc.player.getItemInHand(this.hand));
            if (!latest.equals(this.currentData)) {
                refreshEntries();
            }
        }
    }

    private void refreshEntries() {
        clearWidgets();

        Minecraft mc = Minecraft.getInstance();
        ItemStack stack = mc.player != null ? mc.player.getItemInHand(hand) : ItemStack.EMPTY;
        this.currentData = TabletDataStorage.get(stack);
        if (stack.getItem() instanceof ControlTabletItem tabletItem) {
            this.currentTier = tabletItem.getTier();
            this.currentTierSettings = TabletDataStorage.resolveSettings(stack, this.currentTier);
        }

        List<LinkedPlayer> allEntries = currentData.players();
        this.totalPages = Math.max(1, (allEntries.size() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
        if (this.currentPage >= this.totalPages) {
            this.currentPage = this.totalPages - 1;
        }
        if (this.currentPage < 0) {
            this.currentPage = 0;
        }

        int startIdx = this.currentPage * ROWS_PER_PAGE;
        int endIdx = Math.min(allEntries.size(), startIdx + ROWS_PER_PAGE);
        int pageCount = endIdx - startIdx;

        boolean hasPagination = this.totalPages > 1;
        int maxTextWidth = TABLET_WIDTH - (PADDING * 2) - 8;
        int emptyHeight = 54;
        if (allEntries.isEmpty() && this.font != null) {
            int titleLines = this.font.split(Component.translatable("screen.remoteplayer.tablet.empty_title"), maxTextWidth).size();
            int hintLines = this.font.split(Component.translatable("screen.remoteplayer.tablet.empty_hint"), maxTextWidth).size();
            emptyHeight = Math.max(54, titleLines * 11 + 6 + hintLines * 11 + 16);
        }
        int contentHeight = allEntries.isEmpty()
                ? emptyHeight
                : Math.max(1, pageCount) * ROW_HEIGHT + Math.max(0, pageCount - 1) * ROW_GAP;

        this.panelHeight = HEADER_HEIGHT + PADDING * 2 + contentHeight + (hasPagination ? FOOTER_HEIGHT : 0) + 14;
        this.panelLeft = (this.width - TABLET_WIDTH) / 2;
        this.panelTop = (this.height - this.panelHeight) / 2;

        int listStartY = this.panelTop + HEADER_HEIGHT + PADDING;
        int entryWidth = TABLET_WIDTH - (PADDING * 2) - UNLINK_BTN_WIDTH - UNLINK_BTN_GAP;

        for (int i = startIdx; i < endIdx; i++) {
            LinkedPlayer linked = allEntries.get(i);
            int rowIndex = i - startIdx;
            int rowY = listStartY + rowIndex * (ROW_HEIGHT + ROW_GAP);
            int slotNumber = i + 1;

            PlayerInfo onlineInfo = linked.mob() ? null : lookupPlayerInfo(linked.uuid());
            boolean isSelectable = linked.mob() || onlineInfo != null;

            PlayerEntryButton selectBtn = new PlayerEntryButton(
                    this.panelLeft + PADDING,
                    rowY,
                    entryWidth,
                    ROW_HEIGHT,
                    slotNumber,
                    linked,
                    onlineInfo,
                    isSelectable,
                    () -> {
                        ModNetworking.sendToServer(new StartControlPacket(linked.uuid()));
                        this.onClose();
                    }
            );
            selectBtn.active = isSelectable;
            addRenderableWidget(selectBtn);

            UnlinkButton unlinkBtn = new UnlinkButton(
                    this.panelLeft + PADDING + entryWidth + UNLINK_BTN_GAP,
                    rowY,
                    UNLINK_BTN_WIDTH,
                    ROW_HEIGHT,
                    () -> {
                        ModNetworking.sendToServer(new UnlinkPlayerPacket(linked.uuid(), this.hand == InteractionHand.OFF_HAND));
                        if (mc.player != null) {
                            TabletDataStorage.removePlayer(mc.player.getItemInHand(this.hand), linked.uuid());
                        }
                        refreshEntries();
                    }
            );
            addRenderableWidget(unlinkBtn);
        }

        if (hasPagination) {
            int footerY = this.panelTop + this.panelHeight - FOOTER_HEIGHT - 8;
            int navBtnW = 28;
            int navBtnH = 18;

            NavButton prevBtn = new NavButton(
                    this.panelLeft + PADDING,
                    footerY,
                    navBtnW,
                    navBtnH,
                    "<",
                    this.currentPage > 0,
                    () -> {
                        if (this.currentPage > 0) {
                            this.currentPage--;
                            refreshEntries();
                        }
                    }
            );
            addRenderableWidget(prevBtn);

            NavButton nextBtn = new NavButton(
                    this.panelLeft + TABLET_WIDTH - PADDING - navBtnW,
                    footerY,
                    navBtnW,
                    navBtnH,
                    ">",
                    this.currentPage < this.totalPages - 1,
                    () -> {
                        if (this.currentPage < this.totalPages - 1) {
                            this.currentPage++;
                            refreshEntries();
                        }
                    }
            );
            addRenderableWidget(nextBtn);
        }
    }

    //? if >=1.20.2 {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (handlePageScroll(scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    //?} else {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (handlePageScroll(scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollY);
    }
    *///?}

    private boolean handlePageScroll(double scrollY) {
        if (this.totalPages > 1) {
            if (scrollY < 0 && this.currentPage < this.totalPages - 1) {
                this.currentPage++;
                refreshEntries();
                return true;
            } else if (scrollY > 0 && this.currentPage > 0) {
                this.currentPage--;
                refreshEntries();
                return true;
            }
        }
        return false;
    }

    @Nullable
    private PlayerInfo lookupPlayerInfo(java.util.UUID uuid) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null ? connection.getPlayerInfo(uuid) : null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    //? if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, COLOR_BACKDROP);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderTabletFrame(GuiDraw.of(guiGraphics));
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} elif >=1.20.2 {
    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, COLOR_BACKDROP);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        renderTabletFrame(GuiDraw.of(guiGraphics));
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} else {
    /*@Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, COLOR_BACKDROP);
        renderTabletFrame(GuiDraw.of(guiGraphics));
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}

    private void renderTabletFrame(GuiDraw g) {
        int left = this.panelLeft;
        int top = this.panelTop;
        int right = left + TABLET_WIDTH;
        int bottom = top + this.panelHeight;

        int themeAccent = this.currentTier.accentColor();
        int themeBorder = this.currentTier.borderColor();

        g.fill(left - 3, top - 3, right + 3, bottom + 3, themeBorder);
        g.fill(left - 2, top - 2, right + 2, bottom + 2, COLOR_BEZEL);
        g.fill(left, top, right, bottom, COLOR_SCREEN_BG);

        g.fill(left, top, right, top + HEADER_HEIGHT, COLOR_HEADER_BG);
        g.fill(left, top + HEADER_HEIGHT - 1, right, top + HEADER_HEIGHT, themeAccent);

        String countLabel = this.currentTierSettings.hasTargetLimit()
                ? (currentData.size() + " / " + this.currentTierSettings.maxTargets)
                : String.valueOf(currentData.size());
        int countWidth = this.font.width(countLabel);

        g.fill(left + PADDING, top + 13, left + PADDING + 6, top + 19, themeAccent);
        String headerRaw = Component.translatable("screen.remoteplayer.tablet.header").getString();
        int maxHeaderWidth = Math.max(40, (right - PADDING - countWidth - 8) - (left + PADDING + 12));
        String headerFit = this.font.width(headerRaw) > maxHeaderWidth
                ? this.font.plainSubstrByWidth(headerRaw, Math.max(10, maxHeaderWidth - this.font.width("..."))) + "..."
                : headerRaw;
        g.drawString(
                this.font,
                headerFit,
                left + PADDING + 12,
                top + 12,
                COLOR_TEXT_PRIMARY,
                false
        );

        g.drawString(
                this.font,
                countLabel,
                right - PADDING - countWidth,
                top + 12,
                COLOR_TEXT_MUTED,
                false
        );

        if (currentData.players().isEmpty()) {
            int maxTextWidth = TABLET_WIDTH - (PADDING * 2) - 8;
            List<FormattedCharSequence> titleLines = this.font.split(
                    Component.translatable("screen.remoteplayer.tablet.empty_title"),
                    maxTextWidth
            );
            List<FormattedCharSequence> hintLines = this.font.split(
                    Component.translatable("screen.remoteplayer.tablet.empty_hint"),
                    maxTextWidth
            );
            int totalTextH = titleLines.size() * 11 + 4 + hintLines.size() * 11;
            int availTop = top + HEADER_HEIGHT + 6;
            int availBottom = bottom - 10;
            int curY = availTop + Math.max(4, (availBottom - availTop - totalTextH) / 2);
            int centerX = left + TABLET_WIDTH / 2;

            for (FormattedCharSequence line : titleLines) {
                g.drawString(this.font, line, centerX - this.font.width(line) / 2, curY, COLOR_TEXT_PRIMARY, false);
                curY += 11;
            }
            curY += 4;
            for (FormattedCharSequence line : hintLines) {
                g.drawString(this.font, line, centerX - this.font.width(line) / 2, curY, COLOR_TEXT_MUTED, false);
                curY += 11;
            }
        }

        if (this.totalPages > 1) {
            int footerY = bottom - FOOTER_HEIGHT - 3;
            String pageText = (this.currentPage + 1) + " / " + this.totalPages;
            g.drawCenteredString(this.font, pageText, left + TABLET_WIDTH / 2, footerY, COLOR_TEXT_MUTED);
        }

        int barWidth = 48;
        int barLeft = left + (TABLET_WIDTH - barWidth) / 2;
        g.fill(barLeft, bottom - 7, barLeft + barWidth, bottom - 5, COLOR_BEZEL_BORDER);
    }

    private static final class PlayerEntryButton extends AbstractButton {
        private final int slotNumber;
        private final LinkedPlayer player;
        @Nullable
        private final PlayerInfo playerInfo;
        private final boolean online;
        private final Runnable onPressAction;

        private PlayerEntryButton(
                int x,
                int y,
                int width,
                int height,
                int slotNumber,
                LinkedPlayer player,
                @Nullable PlayerInfo playerInfo,
                boolean online,
                Runnable onPressAction
        ) {
            super(x, y, width, height, Component.literal(player.username()));
            this.slotNumber = slotNumber;
            this.player = player;
            this.playerInfo = playerInfo;
            this.online = online;
            this.onPressAction = onPressAction;
        }

        //? if >=1.21.9 {
        @Override
        public void onPress(InputWithModifiers input) {
            if (this.online) {
                this.onPressAction.run();
            }
        }
        //?} else {
        /*@Override
        public void onPress() {
            if (this.online) {
                this.onPressAction.run();
            }
        }
        *///?}

        //? if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            drawEntry(GuiDraw.of(g));
        }
        *///?} elif >=1.21.11 {
        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawEntry(GuiDraw.of(g));
        }
        //?} else {
        /*@Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawEntry(GuiDraw.of(g));
        }
        *///?}

        private void drawEntry(GuiDraw g) {
            Minecraft mc = Minecraft.getInstance();
            boolean hovered = this.isHoveredOrFocused() && this.online;

            int bg = !this.online ? 0xFF171D29 : (hovered ? 0xFF23324A : 0xFF1B2536);
            int border = !this.online ? 0xFF242D3D : (hovered ? COLOR_ACCENT : 0xFF2E3F5B);

            g.fill(getX(), getY(), getX() + width, getY() + height, border);
            g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, bg);

            String numText = String.valueOf(slotNumber);
            int badgeW = Math.max(height - 6, mc.font.width(numText) + 6);
            int badgeX = getX() + 4;
            int badgeY = getY() + 3;
            int badgeH = height - 6;
            g.fill(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, hovered ? COLOR_ACCENT : 0xFF253247);
            int numX = badgeX + (badgeW - mc.font.width(numText)) / 2;
            int numY = getY() + (height - 8) / 2;
            g.drawString(mc.font, numText, numX, numY, hovered ? 0xFF0B111C : COLOR_TEXT_PRIMARY, false);

            int headX = badgeX + badgeW + 6;
            int headY = getY() + (height - 14) / 2;
            if (this.player.mob()) {
                ItemStack mobIcon = resolveMobIcon(this.player.entityTypeId());
                if (!mobIcon.isEmpty()) {
                    g.renderFakeItem(mobIcon, headX - 1, headY - 1);
                } else {
                    g.fill(headX, headY, headX + 14, headY + 14, 0xFF3B1D5E);
                    g.drawString(mc.font, "M", headX + 4, headY + 3, 0xFFE9D5FF, false);
                }
            } else if (this.playerInfo != null) {
                //? if >=26.1 {
                /*PlayerFaceExtractor.extractRenderState(g.raw(), this.playerInfo.getSkin(), headX, headY, 14);
                *///?} elif >=1.21.2 {
                PlayerFaceRenderer.draw(g.raw(), this.playerInfo.getSkin(), headX, headY, 14);
                //?} elif >=1.20.2 {
                /*ResourceLocation skin = this.playerInfo.getSkin().texture();
                PlayerFaceRenderer.draw(g.raw(), skin, headX, headY, 14);
                *///?} else {
                /*ResourceLocation skin = this.playerInfo.getSkinLocation();
                PlayerFaceRenderer.draw(g.raw(), skin, headX, headY, 14);
                *///?}
            } else {
                g.fill(headX, headY, headX + 14, headY + 14, 0xFF2A3242);
                g.drawString(mc.font, "?", headX + 5, headY + 3, COLOR_TEXT_MUTED, false);
            }

            int nameX = headX + 19;
            int textY = getY() + (height - 8) / 2;
            //? if >=1.21.9 {
            String displayName = this.playerInfo != null
                    ? this.playerInfo.getProfile().name()
                    : this.player.username();
            //?} else {
            /*String displayName = this.playerInfo != null
                    ? this.playerInfo.getProfile().getName()
                    : this.player.username();
            *///?}
            Component statusText = Component.translatable(
                    this.player.mob()
                            ? "screen.remoteplayer.tablet.mob"
                            : (this.online ? "screen.remoteplayer.tablet.online" : "screen.remoteplayer.tablet.offline")
            );
            int statusWidth = mc.font.width(statusText);
            int statusX = getX() + width - statusWidth - 8;
            int dotX = statusX - 8;
            int dotY = getY() + (height - 4) / 2;
            int statusColor = this.player.mob() ? COLOR_MOB : (this.online ? COLOR_ONLINE : COLOR_OFFLINE);

            int maxNameW = Math.max(24, dotX - nameX - 6);
            String fitName = mc.font.width(displayName) > maxNameW
                    ? mc.font.plainSubstrByWidth(displayName, Math.max(8, maxNameW - mc.font.width("..."))) + "..."
                    : displayName;
            g.drawString(
                    mc.font,
                    fitName,
                    nameX,
                    textY,
                    this.online ? COLOR_TEXT_PRIMARY : COLOR_TEXT_MUTED,
                    false
            );

            g.fill(dotX, dotY, dotX + 4, dotY + 4, statusColor);
            g.drawString(mc.font, statusText, statusX, textY, statusColor, false);
        }

        private static ItemStack resolveMobIcon(String entityTypeId) {
            if (entityTypeId == null || entityTypeId.isEmpty()) {
                return ItemStack.EMPTY;
            }
            return switch (entityTypeId) {
                case "minecraft:creeper" -> new ItemStack(Items.CREEPER_HEAD);
                case "minecraft:zombie", "minecraft:husk", "minecraft:drowned", "minecraft:giant" -> new ItemStack(Items.ZOMBIE_HEAD);
                case "minecraft:skeleton", "minecraft:stray", "minecraft:bogged" -> new ItemStack(Items.SKELETON_SKULL);
                case "minecraft:wither_skeleton", "minecraft:wither" -> new ItemStack(Items.WITHER_SKELETON_SKULL);
                case "minecraft:ender_dragon" -> new ItemStack(Items.DRAGON_HEAD);
                case "minecraft:piglin", "minecraft:piglin_brute", "minecraft:zombified_piglin" -> new ItemStack(Items.PIGLIN_HEAD);
                case "minecraft:iron_golem" -> new ItemStack(Items.CARVED_PUMPKIN);
                case "minecraft:snow_golem" -> new ItemStack(Items.SNOW_BLOCK);
                //? if >=26.2 {
                /*default -> {
                    net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(entityTypeId);
                    yield id == null
                            ? ItemStack.EMPTY
                            : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                            .flatMap(SpawnEggItem::byId)
                            .map(net.minecraft.core.Holder::value)
                            .map(ItemStack::new)
                            .orElse(ItemStack.EMPTY);
                }
                *///?} elif >=26.1 {
                /*default -> EntityType.byString(entityTypeId)
                        .flatMap(SpawnEggItem::byId)
                        .map(net.minecraft.core.Holder::value)
                        .map(ItemStack::new)
                        .orElse(ItemStack.EMPTY);
                *///?} else {
                default -> EntityType.byString(entityTypeId)
                        .map(SpawnEggItem::byId)
                        .map(ItemStack::new)
                        .orElse(ItemStack.EMPTY);
                //?}
            };
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    private static final class UnlinkButton extends AbstractButton {
        private final Runnable onPressAction;

        private UnlinkButton(int x, int y, int width, int height, Runnable onPressAction) {
            super(x, y, width, height, Component.literal("×"));
            this.onPressAction = onPressAction;
        }

        //? if >=1.21.9 {
        @Override
        public void onPress(InputWithModifiers input) {
            this.onPressAction.run();
        }
        //?} else {
        /*@Override
        public void onPress() {
            this.onPressAction.run();
        }
        *///?}

        //? if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            drawUnlink(GuiDraw.of(g));
        }
        *///?} elif >=1.21.11 {
        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawUnlink(GuiDraw.of(g));
        }
        //?} else {
        /*@Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawUnlink(GuiDraw.of(g));
        }
        *///?}

        private void drawUnlink(GuiDraw g) {
            Minecraft mc = Minecraft.getInstance();
            boolean hovered = this.isHoveredOrFocused();
            int bg = hovered ? 0xFF5C1E26 : 0xFF281922;
            int border = hovered ? 0xFFEF4444 : 0xFF4A2530;

            g.fill(getX(), getY(), getX() + width, getY() + height, border);
            g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, bg);

            String symbol = "×";
            int textX = getX() + (width - mc.font.width(symbol)) / 2;
            int textY = getY() + (height - 8) / 2;
            g.drawString(mc.font, symbol, textX, textY, hovered ? 0xFFFFFFFF : 0xFFFCA5A5, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    private static final class NavButton extends AbstractButton {
        private final String label;
        private final Runnable onPressAction;

        private NavButton(int x, int y, int width, int height, String label, boolean enabled, Runnable onPressAction) {
            super(x, y, width, height, Component.literal(label));
            this.label = label;
            this.active = enabled;
            this.onPressAction = onPressAction;
        }

        //? if >=1.21.9 {
        @Override
        public void onPress(InputWithModifiers input) {
            if (this.active) {
                this.onPressAction.run();
            }
        }
        //?} else {
        /*@Override
        public void onPress() {
            if (this.active) {
                this.onPressAction.run();
            }
        }
        *///?}

        //? if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            drawNav(GuiDraw.of(g));
        }
        *///?} elif >=1.21.11 {
        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawNav(GuiDraw.of(g));
        }
        //?} else {
        /*@Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawNav(GuiDraw.of(g));
        }
        *///?}

        private void drawNav(GuiDraw g) {
            Minecraft mc = Minecraft.getInstance();
            boolean hovered = this.isHoveredOrFocused() && this.active;
            int bg = !this.active ? 0xFF141A24 : (hovered ? 0xFF23324A : 0xFF1B2536);
            int border = !this.active ? 0xFF222A38 : (hovered ? COLOR_ACCENT : 0xFF2E3F5B);

            g.fill(getX(), getY(), getX() + width, getY() + height, border);
            g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, bg);

            int textX = getX() + (width - mc.font.width(label)) / 2;
            int textY = getY() + (height - 8) / 2;
            g.drawString(mc.font, label, textX, textY, this.active ? COLOR_TEXT_PRIMARY : COLOR_TEXT_MUTED, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }
}
