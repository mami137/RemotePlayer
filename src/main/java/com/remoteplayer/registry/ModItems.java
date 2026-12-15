package com.remoteplayer.registry;

import com.remoteplayer.RemotePlayerMod;
import com.remoteplayer.item.ControlTabletItem;
import com.remoteplayer.item.TabletTier;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
//? if >=1.21.2 {
import net.minecraft.resources.ResourceKey;
//?}
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(RemotePlayerMod.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> CONTROL_TABLET_MK1 = registerTablet(TabletTier.MK1);
    public static final RegistrySupplier<Item> CONTROL_TABLET_MK2 = registerTablet(TabletTier.MK2);
    public static final RegistrySupplier<Item> CONTROL_TABLET_MK3 = registerTablet(TabletTier.MK3);
    public static final RegistrySupplier<Item> CONTROL_TABLET_MK4 = registerTablet(TabletTier.MK4);

    private ModItems() {
    }

    private static RegistrySupplier<Item> registerTablet(TabletTier tier) {
        return ITEMS.register(tier.itemId(), () -> new ControlTabletItem(tier, createTabletProperties(tier)));
    }

    private static Item.Properties createTabletProperties(TabletTier tier) {
        Item.Properties properties = new Item.Properties().stacksTo(1);
        if (tier.hasDurability()) {
            properties.durability(tier.maxDurability());
        }

        //? if >=1.21.2 {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, RemotePlayerMod.id(tier.itemId()));
        properties.setId(itemKey);
        //?}

        return properties;
    }

    public static void register() {
        ITEMS.register();
        CreativeTabRegistry.append(
                CreativeModeTabs.TOOLS_AND_UTILITIES,
                CONTROL_TABLET_MK1,
                CONTROL_TABLET_MK2,
                CONTROL_TABLET_MK3,
                CONTROL_TABLET_MK4
        );
    }
}
