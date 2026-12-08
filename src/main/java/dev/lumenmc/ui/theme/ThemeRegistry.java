package dev.lumenmc.ui.theme;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Global theme registry. Mods can register their own themes; the current theme is read by every component when it
 * draws, so switching it takes effect on the next frame.
 */
public final class ThemeRegistry {
    private static final Map<String, Theme> THEMES = new LinkedHashMap<>();
    private static Theme current = Theme.DARK;

    static {
        register(Theme.DARK);
        register(Theme.LIGHT);
    }

    private ThemeRegistry() {
    }

    /** Adds a theme, or replaces the one with the same id. */
    public static synchronized void register(Theme theme) {
        THEMES.put(theme.id(), theme);
        if (current != null && current.id().equals(theme.id())) current = theme;
    }

    public static synchronized Theme current() {
        return current;
    }

    /** Selects a theme by id. Unknown ids leave the current theme untouched and return false. */
    public static synchronized boolean select(String id) {
        Theme t = THEMES.get(id);
        if (t == null) return false;
        current = t;
        return true;
    }

    public static synchronized List<Theme> all() {
        return new ArrayList<>(THEMES.values());
    }

    /** Switches to the theme after the current one (wraps around) and returns it. */
    public static synchronized Theme cycle() {
        List<Theme> all = all();
        int i = all.indexOf(current);
        current = all.get((i + 1) % all.size());
        return current;
    }
}
