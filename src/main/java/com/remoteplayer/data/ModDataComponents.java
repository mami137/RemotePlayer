package com.remoteplayer.data;

//? if >=1.20.5 {
import com.remoteplayer.RemotePlayerMod;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;

public final class ModDataComponents {
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(RemotePlayerMod.MOD_ID, Registries.DATA_COMPONENT_TYPE);

    public static final RegistrySupplier<DataComponentType<TabletData>> LINKED_PLAYERS =
            DATA_COMPONENTS.register("linked_players", () ->
                    DataComponentType.<TabletData>builder()
                            .persistent(TabletData.CODEC)
                            .networkSynchronized(TabletData.STREAM_CODEC)
                            .build()
            );

    private ModDataComponents() {
    }

    public static void register() {
        DATA_COMPONENTS.register();
    }
}
//?}
