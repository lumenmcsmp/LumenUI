package dev.lumenmc.ui.demo;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.lumenmc.ui.config.ModMenuSupport;

/** Shows the Mod Menu one-liner: the demo's config button in Mod Menu opens the ConfigBuilder screen. */
public class DemoModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuSupport.factory(DemoConfig::screen);
    }
}
