package com.remoteplayer.client.gui;

import com.remoteplayer.client.ClientScreenHooks;
import com.remoteplayer.config.ModConfig;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.item.TabletTier;
import com.remoteplayer.network.ModNetworking;
import com.remoteplayer.network.packet.UpdateConfigC2SPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
import net.minecraft.client.input.InputWithModifiers;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * MaLiLib-inspired sleek dark configuration screen for RemotePlayer.
 * Supports editing General & MK-I..MK-IV settings, per-row RESET buttons,
 * and prompts whether changes should retroactively update existing Control Tablets.
 */
public class RemotePlayerConfigScreen extends Screen {
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_GAP = 4;
    private static final int LIST_TOP = 50;
    private static final int FOOTER_HEIGHT = 32;

    private static final int COLOR_BG_TOP = 0xD8080B11;
    private static final int COLOR_LIST_BG = 0x9906080D;
    private static final int COLOR_HEADER_LINE = 0xFF2B3B54;
    private static final int COLOR_ACCENT = 0xFF38BDF8;
    private static final int COLOR_TEXT = 0xFFE2E8F0;
    private static final int COLOR_MUTED = 0xFF94A3B8;
    private static final int COLOR_TRUE = 0xFF4ADE80;
    private static final int COLOR_FALSE = 0xFFF87171;

    private enum Category {
        ALL("config.remoteplayer.tab.all", null),
        GENERAL("config.remoteplayer.tab.general", null),
        MK1("config.remoteplayer.tab.mk1", TabletTier.MK1),
        MK2("config.remoteplayer.tab.mk2", TabletTier.MK2),
        MK3("config.remoteplayer.tab.mk3", TabletTier.MK3),
        MK4("config.remoteplayer.tab.mk4", TabletTier.MK4);

        final String translationKey;
        @Nullable
        final TabletTier tier;

        Category(String translationKey, @Nullable TabletTier tier) {
            this.translationKey = translationKey;
            this.tier = tier;
        }
    }

    @Nullable
    private final Screen parent;
    private final ModConfig workingCopy;
    private final ModConfig defaults = new ModConfig();
    private final List<ConfigEntry> allEntries = new ArrayList<>();

    private Category selectedCategory = Category.ALL;
    private int scrollOffset = 0;
    private int rowsPerPage = 8;
    private boolean showingApplyModal = false;
    private boolean applyToExistingChecked = true;

    public RemotePlayerConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("config.remoteplayer.title"));
        this.parent = parent;
        this.workingCopy = ModConfigManager.get().copy();
        buildEntries();
    }

    private void buildEntries() {
        allEntries.clear();

        // --- General Settings ---
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.allow_players",
                "config.remoteplayer.general.allow_players.desc",
                () -> workingCopy.general.allowControllingPlayers,
                v -> workingCopy.general.allowControllingPlayers = v,
                defaults.general.allowControllingPlayers
        ));
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.allow_mobs",
                "config.remoteplayer.general.allow_mobs.desc",
                () -> workingCopy.general.allowControllingMobs,
                v -> workingCopy.general.allowControllingMobs = v,
                defaults.general.allowControllingMobs
        ));
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.allow_mob_abilities",
                "config.remoteplayer.general.allow_mob_abilities.desc",
                () -> workingCopy.general.allowMobSpecialAbilities,
                v -> workingCopy.general.allowMobSpecialAbilities = v,
                defaults.general.allowMobSpecialAbilities
        ));
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.forward_chat",
                "config.remoteplayer.general.forward_chat.desc",
                () -> workingCopy.general.forwardChatAsTarget,
                v -> workingCopy.general.forwardChatAsTarget = v,
                defaults.general.forwardChatAsTarget
        ));
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.show_disconnect_hint",
                "config.remoteplayer.general.show_disconnect_hint.desc",
                () -> workingCopy.general.showDisconnectHudHint,
                v -> workingCopy.general.showDisconnectHudHint = v,
                defaults.general.showDisconnectHudHint
        ));
        allEntries.add(ConfigEntry.doubleEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.shield_radius",
                "config.remoteplayer.general.shield_radius.desc",
                () -> workingCopy.general.shieldRadius,
                v -> workingCopy.general.shieldRadius = Mth.clamp(v, 1.5D, 12.0D),
                defaults.general.shieldRadius,
                1.5D,
                12.0D
        ));
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.shield_block_protection",
                "config.remoteplayer.general.shield_block_protection.desc",
                () -> workingCopy.general.shieldBlockProtection,
                v -> workingCopy.general.shieldBlockProtection = v,
                defaults.general.shieldBlockProtection
        ));
        allEntries.add(ConfigEntry.boolEntry(
                Category.GENERAL,
                "",
                "config.remoteplayer.general.shield_repel",
                "config.remoteplayer.general.shield_repel.desc",
                () -> workingCopy.general.shieldRepelEntities,
                v -> workingCopy.general.shieldRepelEntities = v,
                defaults.general.shieldRepelEntities
        ));

        // --- Tier Settings (MK-I .. MK-IV) ---
        addTierEntries(Category.MK1, "[MK-I] ", workingCopy.mk1, defaults.mk1);
        addTierEntries(Category.MK2, "[MK-II] ", workingCopy.mk2, defaults.mk2);
        addTierEntries(Category.MK3, "[MK-III] ", workingCopy.mk3, defaults.mk3);
        addTierEntries(Category.MK4, "[MK-IV] ", workingCopy.mk4, defaults.mk4);
    }

    private void addTierEntries(
            Category category,
            String allTabPrefix,
            ModConfig.TierSettings target,
            ModConfig.TierSettings def
    ) {
        allEntries.add(ConfigEntry.intEntry(
                category,
                allTabPrefix,
                "config.remoteplayer.tier.max_targets",
                "config.remoteplayer.tier.max_targets.desc",
                () -> target.maxTargets,
                v -> target.maxTargets = (v <= 0 ? -1 : v),
                def.maxTargets,
                -1,
                9999
        ));
        allEntries.add(ConfigEntry.intEntry(
                category,
                allTabPrefix,
                "config.remoteplayer.tier.duration",
                "config.remoteplayer.tier.duration.desc",
                () -> target.durationSeconds,
                v -> target.durationSeconds = (v <= 0 ? -1 : v),
                def.durationSeconds,
                -1,
                86400
        ));
        allEntries.add(ConfigEntry.intEntry(
                category,
                allTabPrefix,
                "config.remoteplayer.tier.cooldown",
                "config.remoteplayer.tier.cooldown.desc",
                () -> target.cooldownSeconds,
                v -> target.cooldownSeconds = Math.max(0, v),
                def.cooldownSeconds,
                0,
                86400
        ));
        allEntries.add(ConfigEntry.intEntry(
                category,
                allTabPrefix,
                "config.remoteplayer.tier.durability",
                "config.remoteplayer.tier.durability.desc",
                () -> target.maxDurability,
                v -> target.maxDurability = Math.max(0, v),
                def.maxDurability,
                0,
                99999
        ));
        allEntries.add(ConfigEntry.boolEntry(
                category,
                allTabPrefix,
                "config.remoteplayer.tier.inventory_transfer",
                "config.remoteplayer.tier.inventory_transfer.desc",
                () -> target.allowSelfInventoryTransfer,
                v -> target.allowSelfInventoryTransfer = v,
                def.allowSelfInventoryTransfer
        ));
        allEntries.add(ConfigEntry.intEntry(
                category,
                allTabPrefix,
                "config.remoteplayer.tier.shield_duration",
                "config.remoteplayer.tier.shield_duration.desc",
                () -> target.shieldDurationSeconds,
                v -> target.shieldDurationSeconds = Math.max(-1, v),
                def.shieldDurationSeconds,
                -1,
                86400
        ));
    }

    private List<ConfigEntry> visibleEntries() {
        if (selectedCategory == Category.ALL) {
            return allEntries;
        }
        List<ConfigEntry> filtered = new ArrayList<>();
        for (ConfigEntry entry : allEntries) {
            if (entry.category == selectedCategory) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    @Override
    protected void init() {
        super.init();
        rebuildUi();
    }

    private void rebuildUi() {
        clearWidgets();

        if (showingApplyModal) {
            buildModalWidgets();
            return;
        }

        // 1. Category Tabs across top
        int tabX = 12;
        int tabY = 24;
        int tabH = 18;
        for (Category cat : Category.values()) {
            Component label = Component.translatable(cat.translationKey);
            int tabW = Math.max(38, this.font.width(label) + 14);
            boolean isSelected = (cat == this.selectedCategory);
            int accent = cat.tier != null ? cat.tier.accentColor() : COLOR_ACCENT;

            StyledButton tabBtn = new StyledButton(
                    tabX,
                    tabY,
                    tabW,
                    tabH,
                    label,
                    isSelected ? 0xFF1E2D42 : 0xFF111622,
                    isSelected ? accent : 0xFF2B3648,
                    isSelected ? 0xFFFFFFFF : COLOR_MUTED,
                    () -> {
                        this.selectedCategory = cat;
                        this.scrollOffset = 0;
                        rebuildUi();
                    }
            );
            addRenderableWidget(tabBtn);
            tabX += tabW + 4;
        }

        // 2. Scrollable Option Rows
        int listBottom = this.height - FOOTER_HEIGHT - 6;
        int availableH = Math.max(ROW_HEIGHT, listBottom - LIST_TOP);
        this.rowsPerPage = Math.max(1, (availableH + ROW_GAP) / (ROW_HEIGHT + ROW_GAP));

        List<ConfigEntry> entries = visibleEntries();
        int maxScroll = Math.max(0, entries.size() - this.rowsPerPage);
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0, maxScroll);

        int leftMargin = 14;
        int rightMargin = 18;
        int resetW = 54;
        int resetX = this.width - rightMargin - resetW;
        int controlW = Math.min(180, Math.max(96, this.width / 3));
        int controlX = resetX - 6 - controlW;
        int labelW = Math.max(80, controlX - leftMargin - 8);

        int endIdx = Math.min(entries.size(), this.scrollOffset + this.rowsPerPage);
        for (int i = this.scrollOffset; i < endIdx; i++) {
            ConfigEntry entry = entries.get(i);
            int rowIdx = i - this.scrollOffset;
            int rowY = LIST_TOP + rowIdx * (ROW_HEIGHT + ROW_GAP);

            String prefix = (selectedCategory == Category.ALL) ? entry.allTabPrefix : "";
            Component rowLabel = Component.literal(prefix).append(Component.translatable(entry.labelKey));
            Component tooltipText = Component.translatable(entry.descKey)
                    .append(Component.literal("\n"))
                    .append(Component.translatable("config.remoteplayer.default_value", entry.defaultDisplayString())
                            .withStyle(ChatFormatting.GRAY));

            LabelHoverWidget labelWidget = new LabelHoverWidget(leftMargin, rowY, labelW, ROW_HEIGHT, rowLabel);
            labelWidget.setTooltip(Tooltip.create(tooltipText));
            addRenderableWidget(labelWidget);

            // Reset button created first so value Responders can update its active state dynamically
            final StyledButton[] resetBtnHolder = new StyledButton[1];
            StyledButton resetBtn = new StyledButton(
                    resetX,
                    rowY,
                    resetW,
                    ROW_HEIGHT,
                    Component.translatable("config.remoteplayer.reset"),
                    0xFF182030,
                    0xFF334155,
                    COLOR_TEXT,
                    () -> {
                        entry.resetToDefault();
                        rebuildUi();
                    }
            );
            resetBtn.active = !entry.isDefault();
            resetBtnHolder[0] = resetBtn;

            if (entry.kind == EntryKind.BOOLEAN) {
                StyledButton boolBtn = new StyledButton(
                        controlX,
                        rowY,
                        controlW,
                        ROW_HEIGHT,
                        Component.literal(String.valueOf(entry.boolGetter.getAsBoolean())),
                        0xFF141B28,
                        0xFF334155,
                        entry.boolGetter.getAsBoolean() ? COLOR_TRUE : COLOR_FALSE,
                        () -> {
                            entry.boolSetter.accept(!entry.boolGetter.getAsBoolean());
                            rebuildUi();
                        }
                );
                boolBtn.setTooltip(Tooltip.create(tooltipText));
                addRenderableWidget(boolBtn);
            } else {
                EditBox box = new EditBox(
                        this.font,
                        controlX + 1,
                        rowY + 1,
                        controlW - 2,
                        ROW_HEIGHT - 2,
                        rowLabel
                );
                box.setMaxLength(16);
                box.setValue(entry.currentDisplayString());
                box.setTooltip(Tooltip.create(tooltipText));
                box.setResponder(text -> {
                    boolean valid = entry.tryParseAndSet(text);
                    box.setTextColor(valid ? 0xFFE2E8F0 : 0xFFF87171);
                    if (resetBtnHolder[0] != null) {
                        resetBtnHolder[0].active = !entry.isDefault();
                    }
                });
                addRenderableWidget(box);
            }

            addRenderableWidget(resetBtn);
        }

        // 3. Footer Action Buttons (Reset All, Cancel, Save & Apply)
        int footerY = this.height - 25;
        int btnW = 96;
        int btnH = 20;

        StyledButton resetAllBtn = new StyledButton(
                14,
                footerY,
                btnW,
                btnH,
                Component.translatable("config.remoteplayer.reset_all"),
                0xFF281922,
                0xFF6B2D39,
                0xFFFCA5A5,
                () -> {
                    for (ConfigEntry entry : allEntries) {
                        entry.resetToDefault();
                    }
                    rebuildUi();
                }
        );
        addRenderableWidget(resetAllBtn);

        StyledButton cancelBtn = new StyledButton(
                this.width - 14 - btnW * 2 - 6,
                footerY,
                btnW,
                btnH,
                Component.translatable("config.remoteplayer.cancel"),
                0xFF161E2B,
                0xFF334155,
                COLOR_TEXT,
                this::onClose
        );
        addRenderableWidget(cancelBtn);

        StyledButton saveBtn = new StyledButton(
                this.width - 14 - btnW,
                footerY,
                btnW + 6,
                btnH,
                Component.translatable("config.remoteplayer.save"),
                0xFF123226,
                0xFF22C55E,
                0xFF86EFAC,
                this::onSaveClicked
        );
        addRenderableWidget(saveBtn);
    }

    private void onSaveClicked() {
        workingCopy.sanitize();
        ModConfig currentActive = ModConfigManager.get();
        if (currentActive.hasAnyTierDifference(workingCopy)) {
            this.showingApplyModal = true;
            rebuildUi();
        } else {
            commitAndClose(false);
        }
    }

    private void buildModalWidgets() {
        int modalW = Math.min(340, this.width - 28);
        int modalH = 136;
        int modalX = (this.width - modalW) / 2;
        int modalY = (this.height - modalH) / 2;

        String checkMark = this.applyToExistingChecked ? "[✓] " : "[ ] ";
        Component checkLabel = Component.literal(checkMark)
                .withStyle(this.applyToExistingChecked ? ChatFormatting.GREEN : ChatFormatting.GRAY)
                .append(Component.translatable("config.remoteplayer.modal.checkbox").withStyle(ChatFormatting.WHITE));

        StyledButton checkboxBtn = new StyledButton(
                modalX + 14,
                modalY + 34,
                modalW - 28,
                22,
                checkLabel,
                this.applyToExistingChecked ? 0xFF132A23 : 0xFF171F2E,
                this.applyToExistingChecked ? 0xFF22C55E : 0xFF3B4B66,
                COLOR_TEXT,
                () -> {
                    this.applyToExistingChecked = !this.applyToExistingChecked;
                    rebuildUi();
                }
        );
        addRenderableWidget(checkboxBtn);

        int btnW = (modalW - 36) / 2;
        int btnY = modalY + modalH - 28;

        StyledButton backBtn = new StyledButton(
                modalX + 14,
                btnY,
                btnW,
                20,
                Component.translatable("config.remoteplayer.modal.back"),
                0xFF161E2B,
                0xFF334155,
                COLOR_TEXT,
                () -> {
                    this.showingApplyModal = false;
                    rebuildUi();
                }
        );
        addRenderableWidget(backBtn);

        StyledButton confirmBtn = new StyledButton(
                modalX + 22 + btnW,
                btnY,
                btnW,
                20,
                Component.translatable("config.remoteplayer.modal.confirm"),
                0xFF123226,
                0xFF22C55E,
                0xFF86EFAC,
                () -> commitAndClose(this.applyToExistingChecked)
        );
        addRenderableWidget(confirmBtn);
    }

    private void commitAndClose(boolean applyToExisting) {
        workingCopy.sanitize();
        ModConfigManager.updateClientOnlyHudPreference(workingCopy.general.showDisconnectHudHint);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.getConnection() != null) {
            ModNetworking.sendToServer(new UpdateConfigC2SPacket(workingCopy.toJson(), applyToExisting));
        } else {
            ModConfigManager.applyEditedConfigOnServer(workingCopy, applyToExisting, null);
        }
        this.onClose();
    }

    @Override
    public void onClose() {
        ClientScreenHooks.setScreen(Minecraft.getInstance(), this.parent);
    }

    //? if >=1.20.2 {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (handleWheelScroll(scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    //?} else {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (handleWheelScroll(scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollY);
    }
    *///?}

    private boolean handleWheelScroll(double scrollY) {
        if (!this.showingApplyModal) {
            List<ConfigEntry> entries = visibleEntries();
            int maxScroll = Math.max(0, entries.size() - this.rowsPerPage);
            if (maxScroll > 0) {
                if (scrollY < 0 && this.scrollOffset < maxScroll) {
                    this.scrollOffset++;
                    rebuildUi();
                    return true;
                } else if (scrollY > 0 && this.scrollOffset > 0) {
                    this.scrollOffset--;
                    rebuildUi();
                    return true;
                }
            }
        }
        return false;
    }

    //? if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, COLOR_BG_TOP);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        renderScreenChrome(GuiDraw.of(g));
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }
    *///?} elif >=1.20.2 {
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, COLOR_BG_TOP);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        renderScreenChrome(GuiDraw.of(g));
        super.render(g, mouseX, mouseY, partialTick);
    }
    //?} else {
    /*@Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, COLOR_BG_TOP);
        renderScreenChrome(GuiDraw.of(g));
        super.render(g, mouseX, mouseY, partialTick);
    }
    *///?}

    private void renderScreenChrome(GuiDraw g) {
        // Header title & divider
        g.drawString(this.font, this.title, 12, 8, COLOR_TEXT, true);
        g.fill(10, LIST_TOP - 5, this.width - 10, LIST_TOP - 4, COLOR_HEADER_LINE);

        int listBottom = this.height - FOOTER_HEIGHT - 4;
        g.fill(10, LIST_TOP - 4, this.width - 10, listBottom, COLOR_LIST_BG);
        g.fill(10, listBottom, this.width - 10, listBottom + 1, COLOR_HEADER_LINE);

        // Right-hand MaLiLib scrollbar
        List<ConfigEntry> entries = visibleEntries();
        if (entries.size() > this.rowsPerPage) {
            int barX = this.width - 9;
            int barTop = LIST_TOP;
            int barBottom = listBottom - 2;
            int trackH = Math.max(12, barBottom - barTop);
            g.fill(barX, barTop, barX + 4, barBottom, 0xFF1A2230);

            int maxScroll = entries.size() - this.rowsPerPage;
            int thumbH = Math.max(16, (trackH * this.rowsPerPage) / entries.size());
            int thumbY = barTop + ((trackH - thumbH) * this.scrollOffset) / Math.max(1, maxScroll);
            g.fill(barX, thumbY, barX + 4, thumbY + thumbH, 0xFFE2E8F0);
        }

        if (this.showingApplyModal) {
            renderModalBackdropAndBox(g);
        }
    }

    private void renderModalBackdropAndBox(GuiDraw g) {
        g.fill(0, 0, this.width, this.height, 0xB004060A);

        int modalW = Math.min(340, this.width - 28);
        int modalH = 136;
        int modalX = (this.width - modalW) / 2;
        int modalY = (this.height - modalH) / 2;

        g.fill(modalX - 2, modalY - 2, modalX + modalW + 2, modalY + modalH + 2, COLOR_ACCENT);
        g.fill(modalX, modalY, modalX + modalW, modalY + modalH, 0xFF0F1623);
        g.fill(modalX, modalY, modalX + modalW, modalY + 26, 0xFF182234);

        g.drawCenteredString(
                this.font,
                Component.translatable("config.remoteplayer.modal.title"),
                modalX + modalW / 2,
                modalY + 9,
                COLOR_TEXT
        );

        Component detail = Component.translatable(
                this.applyToExistingChecked
                        ? "config.remoteplayer.modal.desc_checked"
                        : "config.remoteplayer.modal.desc_unchecked"
        );
        List<FormattedCharSequence> lines = this.font.split(detail, modalW - 28);
        int lineY = modalY + 64;
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            g.drawString(this.font, lines.get(i), modalX + 14, lineY + i * 11, COLOR_MUTED, false);
        }
    }

    private enum EntryKind {
        BOOLEAN,
        INT,
        DOUBLE
    }

    private static final class ConfigEntry {
        final Category category;
        final String allTabPrefix;
        final String labelKey;
        final String descKey;
        final EntryKind kind;

        BooleanSupplier boolGetter;
        Consumer<Boolean> boolSetter;
        boolean defaultBool;

        IntSupplier intGetter;
        IntConsumer intSetter;
        int defaultInt;
        int minInt;
        int maxInt;

        DoubleSupplier doubleGetter;
        DoubleConsumer doubleSetter;
        double defaultDouble;
        double minDouble;
        double maxDouble;

        private ConfigEntry(Category category, String allTabPrefix, String labelKey, String descKey, EntryKind kind) {
            this.category = category;
            this.allTabPrefix = allTabPrefix;
            this.labelKey = labelKey;
            this.descKey = descKey;
            this.kind = kind;
        }

        static ConfigEntry boolEntry(
                Category category,
                String prefix,
                String labelKey,
                String descKey,
                BooleanSupplier getter,
                Consumer<Boolean> setter,
                boolean def
        ) {
            ConfigEntry e = new ConfigEntry(category, prefix, labelKey, descKey, EntryKind.BOOLEAN);
            e.boolGetter = getter;
            e.boolSetter = setter;
            e.defaultBool = def;
            return e;
        }

        static ConfigEntry intEntry(
                Category category,
                String prefix,
                String labelKey,
                String descKey,
                IntSupplier getter,
                IntConsumer setter,
                int def,
                int min,
                int max
        ) {
            ConfigEntry e = new ConfigEntry(category, prefix, labelKey, descKey, EntryKind.INT);
            e.intGetter = getter;
            e.intSetter = setter;
            e.defaultInt = def;
            e.minInt = min;
            e.maxInt = max;
            return e;
        }

        static ConfigEntry doubleEntry(
                Category category,
                String prefix,
                String labelKey,
                String descKey,
                DoubleSupplier getter,
                DoubleConsumer setter,
                double def,
                double min,
                double max
        ) {
            ConfigEntry e = new ConfigEntry(category, prefix, labelKey, descKey, EntryKind.DOUBLE);
            e.doubleGetter = getter;
            e.doubleSetter = setter;
            e.defaultDouble = def;
            e.minDouble = min;
            e.maxDouble = max;
            return e;
        }

        boolean isDefault() {
            return switch (kind) {
                case BOOLEAN -> boolGetter.getAsBoolean() == defaultBool;
                case INT -> intGetter.getAsInt() == defaultInt;
                case DOUBLE -> Math.abs(doubleGetter.getAsDouble() - defaultDouble) < 1.0E-4D;
            };
        }

        void resetToDefault() {
            switch (kind) {
                case BOOLEAN -> boolSetter.accept(defaultBool);
                case INT -> intSetter.accept(defaultInt);
                case DOUBLE -> doubleSetter.accept(defaultDouble);
            }
        }

        String currentDisplayString() {
            return switch (kind) {
                case BOOLEAN -> String.valueOf(boolGetter.getAsBoolean());
                case INT -> String.valueOf(intGetter.getAsInt());
                case DOUBLE -> String.format(Locale.ROOT, "%.2f", doubleGetter.getAsDouble());
            };
        }

        String defaultDisplayString() {
            return switch (kind) {
                case BOOLEAN -> String.valueOf(defaultBool);
                case INT -> String.valueOf(defaultInt);
                case DOUBLE -> String.format(Locale.ROOT, "%.2f", defaultDouble);
            };
        }

        boolean tryParseAndSet(String raw) {
            if (raw == null) {
                return false;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty() || trimmed.equals("-")) {
                return false;
            }
            try {
                if (kind == EntryKind.INT) {
                    int parsed = Integer.parseInt(trimmed);
                    if (parsed < minInt || parsed > maxInt) {
                        return false;
                    }
                    intSetter.accept(parsed);
                    return true;
                } else if (kind == EntryKind.DOUBLE) {
                    double parsed = Double.parseDouble(trimmed.replace(',', '.'));
                    if (Double.isNaN(parsed) || parsed < minDouble || parsed > maxDouble) {
                        return false;
                    }
                    doubleSetter.accept(parsed);
                    return true;
                }
            } catch (NumberFormatException ignored) {
            }
            return false;
        }
    }

    private static final class LabelHoverWidget extends AbstractButton {
        private LabelHoverWidget(int x, int y, int width, int height, Component label) {
            super(x, y, width, height, label);
        }

        //? if >=1.21.9 {
        @Override
        public void onPress(InputWithModifiers input) {
            // Non-clickable label widget used for rendering & hover tooltips
        }
        //?} else {
        /*@Override
        public void onPress() {
        }
        *///?}

        //? if >=26.1 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            drawLabel(GuiDraw.of(g));
        }
        *///?} elif >=1.21.11 {
        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawLabel(GuiDraw.of(g));
        }
        //?} else {
        /*@Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawLabel(GuiDraw.of(g));
        }
        *///?}

        private void drawLabel(GuiDraw g) {
            Minecraft mc = Minecraft.getInstance();
            int color = this.isHovered() ? 0xFFFFFFFF : COLOR_TEXT;
            g.drawString(mc.font, this.getMessage(), getX() + 2, getY() + (height - 8) / 2, color, false);
        }

        @Override
        public void playDownSound(net.minecraft.client.sounds.SoundManager handler) {
            // Silent label
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    private static final class StyledButton extends AbstractButton {
        private final int bgColor;
        private final int borderColor;
        private final int textColor;
        private final Runnable onPressAction;

        private StyledButton(
                int x,
                int y,
                int width,
                int height,
                Component message,
                int bgColor,
                int borderColor,
                int textColor,
                Runnable onPressAction
        ) {
            super(x, y, width, height, message);
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            this.textColor = textColor;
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
            drawStyled(GuiDraw.of(g));
        }
        *///?} elif >=1.21.11 {
        @Override
        protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawStyled(GuiDraw.of(g));
        }
        //?} else {
        /*@Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            drawStyled(GuiDraw.of(g));
        }
        *///?}

        private void drawStyled(GuiDraw g) {
            Minecraft mc = Minecraft.getInstance();
            boolean hovered = this.isHoveredOrFocused() && this.active;
            int bg = !this.active ? 0xFF10141D : (hovered ? brighten(bgColor) : bgColor);
            int border = !this.active ? 0xFF202836 : (hovered ? COLOR_ACCENT : borderColor);
            int txt = !this.active ? 0xFF566378 : textColor;

            g.fill(getX(), getY(), getX() + width, getY() + height, border);
            g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, bg);

            int textW = mc.font.width(this.getMessage());
            int textX = getX() + (width - textW) / 2;
            int textY = getY() + (height - 8) / 2;
            g.drawString(mc.font, this.getMessage(), textX, textY, txt, false);
        }

        private static int brighten(int argb) {
            int a = (argb >>> 24) & 0xFF;
            int r = Math.min(255, ((argb >>> 16) & 0xFF) + 18);
            int gr = Math.min(255, ((argb >>> 8) & 0xFF) + 22);
            int b = Math.min(255, (argb & 0xFF) + 28);
            return (a << 24) | (r << 16) | (gr << 8) | b;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }
}
