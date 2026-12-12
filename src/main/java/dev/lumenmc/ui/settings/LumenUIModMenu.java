package dev.lumenmc.ui.settings;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.lumenmc.ui.config.ModMenuSupport;
import dev.lumenmc.ui.hub.HubScreens;

/** Mod Menu entry for LumenUI itself: the Lumen hub (every Lumen mod's settings, the keys page, the screen buttons). */
public class LumenUIModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuSupport.factory(HubScreens::hub);
    }
}
