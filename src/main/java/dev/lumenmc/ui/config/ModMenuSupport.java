package dev.lumenmc.ui.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Function;

/**
 * One-liner for a mod's Mod Menu entrypoint. Only touch this class from inside a {@code ModMenuApi} implementation:
 * it references Mod Menu classes, which are optional at runtime.
 *
 * <pre>{@code
 * public class ModMenuIntegration implements ModMenuApi {
 *     public ConfigScreenFactory<?> getModConfigScreenFactory() {
 *         return ModMenuSupport.factory(parent -> MyConfigScreens.create(parent));
 *     }
 * }
 * }</pre>
 */
public final class ModMenuSupport {
    private ModMenuSupport() {
    }

    public static ConfigScreenFactory<?> factory(Function<Screen, Screen> screen) {
        return screen::apply;
    }
}
