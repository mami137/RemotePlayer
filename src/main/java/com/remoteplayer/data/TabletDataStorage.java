package com.remoteplayer.data;

import com.remoteplayer.config.ModConfig;
import com.remoteplayer.config.ModConfigManager;
import com.remoteplayer.item.TabletTier;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Version-agnostic per-item storage abstraction for linked player/mob data and config generation stamps.
 */
public final class TabletDataStorage {
    //? if <1.20.5 {
    /*private static final String NBT_KEY = "RemotePlayerTabletData";
    *///?}

    public enum Status {
        ADDED,
        ALREADY_LINKED,
        FULL
    }

    public record AddResult(Status status, String assignedName) {
    }

    private TabletDataStorage() {
    }

    public static TabletData get(ItemStack stack) {
        if (stack.isEmpty()) {
            return TabletData.EMPTY;
        }
        //? if >=1.20.5 {
        return stack.getOrDefault(ModDataComponents.LINKED_PLAYERS.get(), TabletData.EMPTY);
        //?} else {
        /*CompoundTag root = stack.getTag();
        if (root == null || !root.contains(NBT_KEY)) {
            return TabletData.EMPTY;
        }
        return TabletData.fromNbt(root.getCompound(NBT_KEY));
        *///?}
    }

    public static void set(ItemStack stack, TabletData data) {
        if (stack.isEmpty()) {
            return;
        }
        TabletData safeData = data != null ? data : TabletData.EMPTY;
        //? if >=1.20.5 {
        stack.set(ModDataComponents.LINKED_PLAYERS.get(), safeData);
        //?} else {
        /*stack.getOrCreateTag().put(NBT_KEY, safeData.toNbt());
        *///?}
    }

    public static void setConfigGeneration(ItemStack stack, int generation) {
        if (stack.isEmpty()) {
            return;
        }
        TabletData current = get(stack);
        if (current.configGen() != generation) {
            set(stack, current.withConfigGen(generation));
        }
    }

    public static ModConfig.TierSettings resolveSettings(ItemStack stack, TabletTier tier) {
        int gen = stack.isEmpty() ? ModConfigManager.get().currentGeneration : get(stack).configGen();
        return ModConfigManager.resolveForStack(tier, gen);
    }

    public static void syncStackDurabilityComponent(ItemStack stack, TabletTier tier) {
        if (stack.isEmpty()) {
            return;
        }
        //? if >=1.20.5 {
        ModConfig.TierSettings settings = resolveSettings(stack, tier);
        if (settings.hasDurability()) {
            int desiredMax = settings.maxDurability;
            Integer currentMax = stack.get(DataComponents.MAX_DAMAGE);
            if (currentMax == null || currentMax != desiredMax) {
                stack.set(DataComponents.MAX_DAMAGE, desiredMax);
                int dmg = stack.getDamageValue();
                if (dmg >= desiredMax) {
                    stack.setDamageValue(Math.max(0, desiredMax - 1));
                }
            }
        } else {
            if (stack.has(DataComponents.MAX_DAMAGE)) {
                stack.remove(DataComponents.MAX_DAMAGE);
            }
            if (stack.getDamageValue() > 0) {
                stack.setDamageValue(0);
            }
        }
        //?}
    }

    public static AddResult addPlayer(ItemStack stack, UUID uuid, String username, boolean mob, String entityTypeId, int maxTargets) {
        TabletData current = get(stack);
        if (current.contains(uuid)) {
            return new AddResult(Status.ALREADY_LINKED, username);
        }
        if (maxTargets > 0 && current.size() >= maxTargets) {
            return new AddResult(Status.FULL, username);
        }
        TabletData.AddOutcome outcome = current.withAdded(uuid, username, mob, entityTypeId);
        if (!outcome.added()) {
            return new AddResult(Status.ALREADY_LINKED, username);
        }
        set(stack, outcome.data());
        return new AddResult(Status.ADDED, outcome.assignedName());
    }

    public static boolean removePlayer(ItemStack stack, UUID uuid) {
        TabletData current = get(stack);
        if (!current.contains(uuid)) {
            return false;
        }
        set(stack, current.withRemoved(uuid));
        return true;
    }
}
