package com.remoteplayer.item;

/**
 * Defines the 4 progression tiers of the Control Tablet:
 * - MK1 (White/Clear):  Max 1 target,  20s duration, 4m 30s cooldown, 7 durability, no self-transfer, no shield
 * - MK2 (Blue):         Max 3 targets, 25s duration, 4m cooldown,     10 durability, no self-transfer, no shield
 * - MK3 (Red):          Max 5 targets, 30s duration, 3m cooldown,     15 durability, full transfer, 10s blue shield
 * - MK4 (Combined):     Unlimited targets, unlimited duration, no cooldown, unlimited durability, full transfer, unlimited blue shield
 */
public enum TabletTier {
    MK1("control_tablet_mk1", 1, 20, 4 * 60 + 30, 7, false, 0, 0xFFE2E8F0, 0xFF94A3B8),
    MK2("control_tablet_mk2", 3, 25, 4 * 60, 10, false, 0, 0xFF3B82F6, 0xFF1D4ED8),
    MK3("control_tablet_mk3", 5, 30, 3 * 60, 15, true, 10, 0xFFEF4444, 0xFFB91C1C),
    MK4("control_tablet_mk4", -1, -1, 0, 0, true, -1, 0xFF22D3EE, 0xFFA855F7);

    private final String itemId;
    private final int maxTargets;
    private final int durationSeconds;
    private final int cooldownSeconds;
    private final int maxDurability;
    private final boolean canAccessInventory;
    private final int shieldDurationSeconds;
    private final int accentColor;
    private final int borderColor;

    TabletTier(
            String itemId,
            int maxTargets,
            int durationSeconds,
            int cooldownSeconds,
            int maxDurability,
            boolean canAccessInventory,
            int shieldDurationSeconds,
            int accentColor,
            int borderColor
    ) {
        this.itemId = itemId;
        this.maxTargets = maxTargets;
        this.durationSeconds = durationSeconds;
        this.cooldownSeconds = cooldownSeconds;
        this.maxDurability = maxDurability;
        this.canAccessInventory = canAccessInventory;
        this.shieldDurationSeconds = shieldDurationSeconds;
        this.accentColor = accentColor;
        this.borderColor = borderColor;
    }

    public String itemId() {
        return itemId;
    }

    public int maxTargets() {
        return maxTargets;
    }

    public boolean hasTargetLimit() {
        return maxTargets > 0;
    }

    public int durationSeconds() {
        return durationSeconds;
    }

    public int durationTicks() {
        return durationSeconds > 0 ? durationSeconds * 20 : -1;
    }

    public boolean hasDurationLimit() {
        return durationSeconds > 0;
    }

    public int cooldownSeconds() {
        return cooldownSeconds;
    }

    public int cooldownTicks() {
        return cooldownSeconds * 20;
    }

    public boolean hasCooldown() {
        return cooldownSeconds > 0;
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

    public int maxDurability() {
        return maxDurability;
    }

    public boolean hasDurability() {
        return maxDurability > 0;
    }

    public boolean canAccessInventory() {
        return canAccessInventory;
    }

    public int shieldTicks() {
        if (shieldDurationSeconds < 0) {
            return -1; // unlimited
        }
        return shieldDurationSeconds * 20;
    }

    public boolean hasShield() {
        return shieldDurationSeconds != 0;
    }

    public int accentColor() {
        return accentColor;
    }

    public int borderColor() {
        return borderColor;
    }
}
