package dev.lumenmc.ui.hub;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The Lumen hub: one screen that lists the settings of every Lumen mod that is installed. A mod shows up by itself when
 * it has a Mod Menu config screen (the one-liner {@code ModMenuSupport.factory}); a mod without Mod Menu support can call
 * {@link #register}. Only mods whose id starts with {@code lumen} are listed.
 */
public final class LumenHub {
    private LumenHub() {
    }

    /** One mod in the hub. {@code factory} builds its settings screen (null parent is allowed: it is only read for search). */
    public record Entry(String modId, Component name, Component summary, Function<Screen, Screen> factory) {
    }

    private static final Map<String, Entry> REGISTERED = new LinkedHashMap<>();

    /** Adds (or replaces) a mod in the hub. Call it from the mod's client initializer. */
    public static void register(String modId, Component name, Component summary, Function<Screen, Screen> factory) {
        REGISTERED.put(modId, new Entry(modId, name, summary, factory));
    }

    /** Registered mods plus every Lumen mod that exposes a Mod Menu screen, sorted by name. Safe without Mod Menu installed. */
    public static List<Entry> entries() {
        Map<String, Entry> all = new LinkedHashMap<>(REGISTERED);
        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            try {
                for (var c : FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class)) {
                    ModContainer mod = c.getProvider();
                    String id = mod.getMetadata().getId();
                    if (!isLumen(id) || all.containsKey(id)) continue;
                    ConfigScreenFactory<?> f = c.getEntrypoint().getModConfigScreenFactory();
                    if (f == null) continue;
                    String desc = mod.getMetadata().getDescription();
                    all.put(id, new Entry(id, Component.literal(mod.getMetadata().getName()), Component.literal(firstLine(desc)), f::create));
                }
            } catch (Throwable ignored) {
                // a broken Mod Menu entrypoint must never stop the hub from opening
            }
        }
        List<Entry> out = new ArrayList<>(all.values());
        out.sort((a, b) -> a.name().getString().compareToIgnoreCase(b.name().getString()));
        return out;
    }

    public static boolean isLumen(@Nullable String id) {
        return id != null && id.startsWith("lumen");
    }

    private static String firstLine(String s) {
        if (s == null) return "";
        int n = s.indexOf('\n');
        return (n < 0 ? s : s.substring(0, n)).trim();
    }
}
