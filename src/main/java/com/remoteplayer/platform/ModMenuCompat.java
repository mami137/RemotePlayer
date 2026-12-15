package com.remoteplayer.platform;

//? if fabric {
import com.remoteplayer.client.gui.RemotePlayerConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Exposes RemotePlayer's MaLiLib-style configuration GUI to Mod Menu (ESC -> Mods -> RemotePlayer).
 */
public final class ModMenuCompat implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return RemotePlayerConfigScreen::new;
    }
}
//?}
