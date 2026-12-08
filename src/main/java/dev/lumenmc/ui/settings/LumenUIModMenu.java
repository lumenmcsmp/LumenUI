package dev.lumenmc.ui.settings;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.lumenmc.ui.config.ModMenuSupport;

/** Mod Menu entry for LumenUI itself: the "Screen buttons" screen. */
public class LumenUIModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuSupport.factory(ButtonsScreen::create);
    }
}
