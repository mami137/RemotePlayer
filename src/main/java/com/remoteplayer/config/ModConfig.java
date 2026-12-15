package com.remoteplayer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.remoteplayer.item.TabletTier;

import java.util.HashMap;
import java.util.Map;

/**
 * Full customizable configuration model for RemotePlayer, including generation history
 * so changes can either apply retroactively to all existing tablets or only to newly crafted ones.
 */
public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public int currentGeneration = 1;
    public int globalOverrideGeneration = 1;

    public GeneralSettings general = new GeneralSettings();
    public TierSettings mk1 = TierSettings.defaultFor(TabletTier.MK1);
    public TierSettings mk2 = TierSettings.defaultFor(TabletTier.MK2);
    public TierSettings mk3 = TierSettings.defaultFor(TabletTier.MK3);
    public TierSettings mk4 = TierSettings.defaultFor(TabletTier.MK4);

    // Historical snapshots keyed by generation number for tablets preserved when applyToExisting == false
    public Map<Integer, AllTiersSnapshot> generationHistory = new HashMap<>();

    public static final class GeneralSettings {
        public boolean allowControllingPlayers = true;
        public boolean allowControllingMobs = true;
        public boolean allowMobSpecialAbilities = true;
        public boolean forwardChatAsTarget = true;
        public double shieldRadius = 3.8D;
        public boolean shieldBlockProtection = true;
        public boolean shieldRepelEntities = true;
        public boolean showDisconnectHudHint = true;

        public GeneralSettings copy() {
            GeneralSettings c = new GeneralSettings();
            c.allowControllingPlayers = this.allowControllingPlayers;
            c.allowControllingMobs = this.allowControllingMobs;
            c.allowMobSpecialAbilities = this.allowMobSpecialAbilities;
            c.forwardChatAsTarget = this.forwardChatAsTarget;
            c.shieldRadius = this.shieldRadius;
            c.shieldBlockProtection = this.shieldBlockProtection;
            c.shieldRepelEntities = this.shieldRepelEntities;
            c.showDisconnectHudHint = this.showDisconnectHudHint;
            return c;
        }
    }

    public static final class TierSettings {
        public int maxTargets;
        public int durationSeconds;
        public int cooldownSeconds;
        public int maxDurability;
        public boolean allowSelfInventoryTransfer;
        public int shieldDurationSeconds;

        public TierSettings() {
        }

        public TierSettings(
                int maxTargets,
                int durationSeconds,
                int cooldownSeconds,
                int maxDurability,
                boolean allowSelfInventoryTransfer,
                int shieldDurationSeconds
        ) {
            this.maxTargets = maxTargets;
            this.durationSeconds = durationSeconds;
            this.cooldownSeconds = cooldownSeconds;
            this.maxDurability = maxDurability;
            this.allowSelfInventoryTransfer = allowSelfInventoryTransfer;
            this.shieldDurationSeconds = shieldDurationSeconds;
        }

        public static TierSettings defaultFor(TabletTier tier) {
            return new TierSettings(
                    tier.maxTargets(),
                    tier.durationSeconds(),
                    tier.cooldownSeconds(),
                    tier.maxDurability(),
                    tier.canAccessInventory(),
                    tier == TabletTier.MK3 ? 10 : (tier == TabletTier.MK4 ? -1 : 0)
            );
        }

        public TierSettings copy() {
            return new TierSettings(
                    maxTargets,
                    durationSeconds,
                    cooldownSeconds,
                    maxDurability,
                    allowSelfInventoryTransfer,
                    shieldDurationSeconds
            );
        }

        public void sanitize() {
            if (maxTargets == 0 || maxTargets < -1) {
                maxTargets = -1;
            }
            if (durationSeconds == 0 || durationSeconds < -1) {
                durationSeconds = -1;
            }
            if (cooldownSeconds < 0) {
                cooldownSeconds = 0;
            }
            if (maxDurability < 0) {
                maxDurability = 0;
            }
            if (shieldDurationSeconds < -1) {
                shieldDurationSeconds = -1;
            }
        }

        public boolean hasTargetLimit() {
            return maxTargets > 0;
        }

        public boolean hasDurationLimit() {
            return durationSeconds > 0;
        }

        public int durationTicks() {
            return durationSeconds > 0 ? durationSeconds * 20 : -1;
        }

        public boolean hasCooldown() {
            return cooldownSeconds > 0;
        }

        public int cooldownTicks() {
            return Math.max(0, cooldownSeconds) * 20;
        }

        public String formattedCooldown() {
            int mins = cooldownSeconds / 60;
            int secs = cooldownSeconds % 60;
            if (mins > 0 && secs > 0) {
                return mins + "m " + secs + "s";
            } else if (mins > 0) {
                return mins + "m";
            }
            return secs + "s";
        }

        public boolean hasDurability() {
            return maxDurability > 0;
        }

        public int shieldTicks() {
            if (shieldDurationSeconds < 0) {
                return -1;
            }
            return shieldDurationSeconds * 20;
        }

        public boolean equalsValues(TierSettings other) {
            if (other == null) {
                return false;
            }
            return maxTargets == other.maxTargets
                    && durationSeconds == other.durationSeconds
                    && cooldownSeconds == other.cooldownSeconds
                    && maxDurability == other.maxDurability
                    && allowSelfInventoryTransfer == other.allowSelfInventoryTransfer
                    && shieldDurationSeconds == other.shieldDurationSeconds;
        }
    }

    public static final class AllTiersSnapshot {
        public TierSettings mk1;
        public TierSettings mk2;
        public TierSettings mk3;
        public TierSettings mk4;

        public AllTiersSnapshot() {
        }

        public AllTiersSnapshot(TierSettings mk1, TierSettings mk2, TierSettings mk3, TierSettings mk4) {
            this.mk1 = mk1.copy();
            this.mk2 = mk2.copy();
            this.mk3 = mk3.copy();
            this.mk4 = mk4.copy();
        }

        public TierSettings get(TabletTier tier) {
            return switch (tier) {
                case MK1 -> mk1;
                case MK2 -> mk2;
                case MK3 -> mk3;
                case MK4 -> mk4;
            };
        }
    }

    public TierSettings getTier(TabletTier tier) {
        return switch (tier) {
            case MK1 -> mk1;
            case MK2 -> mk2;
            case MK3 -> mk3;
            case MK4 -> mk4;
        };
    }

    public AllTiersSnapshot snapshotCurrentTiers() {
        return new AllTiersSnapshot(mk1, mk2, mk3, mk4);
    }

    public boolean hasAnyTierDifference(ModConfig other) {
        return !mk1.equalsValues(other.mk1)
                || !mk2.equalsValues(other.mk2)
                || !mk3.equalsValues(other.mk3)
                || !mk4.equalsValues(other.mk4);
    }

    public void sanitize() {
        if (currentGeneration < 1) {
            currentGeneration = 1;
        }
        if (globalOverrideGeneration < 1 || globalOverrideGeneration > currentGeneration) {
            globalOverrideGeneration = currentGeneration;
        }
        if (general == null) {
            general = new GeneralSettings();
        }
        general.shieldRadius = Math.max(1.5D, Math.min(12.0D, general.shieldRadius));
        if (mk1 == null) mk1 = TierSettings.defaultFor(TabletTier.MK1);
        if (mk2 == null) mk2 = TierSettings.defaultFor(TabletTier.MK2);
        if (mk3 == null) mk3 = TierSettings.defaultFor(TabletTier.MK3);
        if (mk4 == null) mk4 = TierSettings.defaultFor(TabletTier.MK4);
        mk1.sanitize();
        mk2.sanitize();
        mk3.sanitize();
        mk4.sanitize();
        if (generationHistory == null) {
            generationHistory = new HashMap<>();
        }
    }

    public ModConfig copy() {
        return fromJson(toJson());
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static ModConfig fromJson(String json) {
        try {
            ModConfig parsed = GSON.fromJson(json, ModConfig.class);
            if (parsed != null) {
                parsed.sanitize();
                return parsed;
            }
        } catch (Exception ignored) {
        }
        return new ModConfig();
    }
}
