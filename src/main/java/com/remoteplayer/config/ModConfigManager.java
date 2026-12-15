package com.remoteplayer.config;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.data.TabletDataStorage;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.item.TabletTier;
import dev.architectury.platform.Platform;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
//?}
import net.minecraft.core.SectionPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Loads, saves, synchronizes, and resolves generation-aware Control Tablet configurations.
 */
public final class ModConfigManager {
    private static volatile ModConfig activeConfig = new ModConfig();
    private static volatile ModConfig localDiskConfig = new ModConfig();

    private ModConfigManager() {
    }

    private static Path configFile() {
        return Platform.getConfigFolder().resolve("remoteplayer.json");
    }

    public static void loadFromDisk() {
        Path path = configFile();
        if (Files.exists(path)) {
            try {
                String raw = Files.readString(path, StandardCharsets.UTF_8);
                ModConfig loaded = ModConfig.fromJson(raw);
                localDiskConfig = loaded;
                activeConfig = loaded.copy();
                return;
            } catch (Exception e) {
                RemotePlayerMod.LOGGER.warn("Failed to read remoteplayer.json, using defaults", e);
            }
        }
        localDiskConfig = new ModConfig();
        activeConfig = localDiskConfig.copy();
        saveToDisk(localDiskConfig);
    }

    public static void saveToDisk(ModConfig config) {
        try {
            config.sanitize();
            Path path = configFile();
            Files.createDirectories(path.getParent());
            Files.writeString(path, config.toJson(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            RemotePlayerMod.LOGGER.warn("Failed to write remoteplayer.json", e);
        }
    }

    public static ModConfig get() {
        return activeConfig;
    }

    public static void applySyncedFromServer(ModConfig serverConfig) {
        if (serverConfig == null) {
            return;
        }
        serverConfig.sanitize();
        // Keep the player's local HUD hint preference while adopting authoritative gameplay settings
        boolean localHudPref = localDiskConfig.general.showDisconnectHudHint;
        ModConfig merged = serverConfig.copy();
        merged.general.showDisconnectHudHint = localHudPref;
        activeConfig = merged;
    }

    public static void restoreLocalConfigOnDisconnect() {
        activeConfig = localDiskConfig.copy();
    }

    public static void updateClientOnlyHudPreference(boolean showHint) {
        localDiskConfig.general.showDisconnectHudHint = showHint;
        activeConfig.general.showDisconnectHudHint = showHint;
        saveToDisk(localDiskConfig);
    }

    /**
     * Applies a newly edited config on the authoritative Server (or local Singleplayer),
     * handling both "Apply to existing tablets" and "Only newly crafted tablets".
     */
    public static ModConfig applyEditedConfigOnServer(ModConfig incoming, boolean applyToExisting, MinecraftServer server) {
        incoming.sanitize();
        ModConfig current = activeConfig.copy();

        boolean tiersChanged = current.hasAnyTierDifference(incoming);
        int nextGen = current.currentGeneration;
        int nextGlobalOverride = current.globalOverrideGeneration;

        if (server != null && tiersChanged && !applyToExisting) {
            // Stamp any unstamped tablets in inventories, Ender chests, Shulker boxes, and loaded chests with current gen before advancing
            scanAndUpdateWorldTablets(server, false, current.currentGeneration, true);
        }

        if (tiersChanged) {
            // Archive current generation's tier settings before advancing so preserved tablets can look them up
            current.generationHistory.put(current.currentGeneration, current.snapshotCurrentTiers());
            nextGen = current.currentGeneration + 1;
            if (applyToExisting) {
                nextGlobalOverride = nextGen;
                // Prune obsolete history older than globalOverrideGeneration
                int cutoff = nextGlobalOverride;
                current.generationHistory.keySet().removeIf(gen -> gen < cutoff);
            }
        } else if (applyToExisting) {
            nextGlobalOverride = nextGen;
            int cutoff = nextGlobalOverride;
            current.generationHistory.keySet().removeIf(gen -> gen < cutoff);
        }

        incoming.currentGeneration = nextGen;
        incoming.globalOverrideGeneration = nextGlobalOverride;
        incoming.generationHistory = current.generationHistory;
        incoming.sanitize();

        activeConfig = incoming.copy();
        localDiskConfig = incoming.copy();
        saveToDisk(localDiskConfig);

        if (server != null) {
            scanAndUpdateWorldTablets(server, applyToExisting, activeConfig.currentGeneration, false);
        }
        return activeConfig;
    }

    private static void scanAndUpdateWorldTablets(
            MinecraftServer server,
            boolean forceUpgradeGeneration,
            int targetGen,
            boolean onlyIfUnstamped
    ) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean dirty = false;
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (refreshStackRecursive(inv.getItem(i), forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                    dirty = true;
                }
            }
            var ender = player.getEnderChestInventory();
            for (int i = 0; i < ender.getContainerSize(); i++) {
                if (refreshStackRecursive(ender.getItem(i), forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                    dirty = true;
                }
            }
            if (refreshStackRecursive(player.containerMenu.getCarried(), forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                dirty = true;
            }
            if (dirty) {
                player.inventoryMenu.broadcastChanges();
            }
        }

        // Also update loaded container BlockEntities (Chests, Barrels, Shulker Boxes, Hoppers, etc.) around players
        int radius = Math.min(16, server.getPlayerList().getViewDistance() + 2);
        for (ServerLevel level : server.getAllLevels()) {
            Set<Long> visitedChunks = new HashSet<>();
            for (ServerPlayer player : level.players()) {
                int pcx = SectionPos.blockToSectionCoord(player.getBlockX());
                int pcz = SectionPos.blockToSectionCoord(player.getBlockZ());
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        int cx = pcx + dx;
                        int cz = pcz + dz;
                        long key = (((long) cx) << 32) ^ (cz & 0xffffffffL);
                        if (!visitedChunks.add(key)) {
                            continue;
                        }
                        LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                        if (chunk == null) {
                            continue;
                        }
                        for (BlockEntity be : chunk.getBlockEntities().values()) {
                            if (be instanceof Container container) {
                                boolean beDirty = false;
                                for (int s = 0; s < container.getContainerSize(); s++) {
                                    if (refreshStackRecursive(container.getItem(s), forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                                        beDirty = true;
                                    }
                                }
                                if (beDirty) {
                                    be.setChanged();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean refreshStackRecursive(
            ItemStack stack,
            boolean forceUpgradeGeneration,
            int targetGen,
            boolean onlyIfUnstamped
    ) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ControlTabletItem tabletItem) {
            if (onlyIfUnstamped) {
                if (TabletDataStorage.get(stack).configGen() <= 0) {
                    TabletDataStorage.setConfigGeneration(stack, targetGen);
                    return true;
                }
                return false;
            }
            if (forceUpgradeGeneration) {
                TabletDataStorage.setConfigGeneration(stack, targetGen);
            }
            TabletDataStorage.syncStackDurabilityComponent(stack, tabletItem.getTier());
            return true;
        }

        //? if >=26.3 {
        /*ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            List<ItemStack> copied = new ArrayList<>();
            boolean innerChanged = false;
            for (ItemStack inner : contents.itemCopies().toList()) {
                ItemStack mutable = inner.copy();
                if (refreshStackRecursive(mutable, forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                    innerChanged = true;
                }
                copied.add(mutable);
            }
            if (innerChanged) {
                stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(copied));
                return true;
            }
        }
        *///?} elif >=26.1 {
        /*ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            List<ItemStack> copied = new ArrayList<>();
            boolean innerChanged = false;
            for (ItemStack inner : contents.allItemsCopyStream().toList()) {
                ItemStack mutable = inner.copy();
                if (refreshStackRecursive(mutable, forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                    innerChanged = true;
                }
                copied.add(mutable);
            }
            if (innerChanged) {
                stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(copied));
                return true;
            }
        }
        *///?} elif >=1.20.5 {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            List<ItemStack> copied = new ArrayList<>();
            boolean innerChanged = false;
            for (ItemStack inner : contents.stream().toList()) {
                ItemStack mutable = inner.copy();
                if (refreshStackRecursive(mutable, forceUpgradeGeneration, targetGen, onlyIfUnstamped)) {
                    innerChanged = true;
                }
                copied.add(mutable);
            }
            if (innerChanged) {
                stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(copied));
                return true;
            }
        }
        //?}
        return false;
    }

    /**
     * Resolves the exact TierSettings for a specific Control Tablet ItemStack,
     * respecting whether the tablet was preserved at an older generation or upgraded globally.
     */
    public static ModConfig.TierSettings resolveForStack(TabletTier tier, int stackStampedGen) {
        ModConfig cfg = activeConfig;
        int normalizedStackGen = stackStampedGen <= 0 ? 1 : stackStampedGen;
        int effectiveGen = Math.max(normalizedStackGen, cfg.globalOverrideGeneration);

        if (effectiveGen >= cfg.currentGeneration) {
            return cfg.getTier(tier);
        }

        ModConfig.AllTiersSnapshot historical = cfg.generationHistory.get(effectiveGen);
        if (historical != null && historical.get(tier) != null) {
            return historical.get(tier);
        }
        return cfg.getTier(tier);
    }
}
