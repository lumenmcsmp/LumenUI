package dev.lumenmc.ui.theme;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ThemeRegistryTest {
    @AfterEach
    void reset() {
        ThemeRegistry.select("dark");
    }

    @Test
    void shipsDarkAndLightWithDarkCurrent() {
        assertEquals("dark", ThemeRegistry.current().id());
        assertTrue(ThemeRegistry.all().stream().anyMatch(t -> t.id().equals("light")));
    }

    @Test
    void selectUnknownKeepsCurrent() {
        assertFalse(ThemeRegistry.select("nope"));
        assertEquals("dark", ThemeRegistry.current().id());
    }

    @Test
    void registeredThemeCanBeSelectedAndCycleWraps() {
        Theme custom = Theme.DARK.withPalette("custom-test", Palette.DARK.withAccent(0xFFFF00FF));
        ThemeRegistry.register(custom);
        assertTrue(ThemeRegistry.select("custom-test"));
        assertEquals(0xFFFF00FF, ThemeRegistry.current().palette().accent());
        // custom was registered last, so cycling wraps back to the first theme.
        assertEquals("dark", ThemeRegistry.cycle().id());
    }

    @Test
    void themeRejectsInvertedWidths() {
        assertThrows(IllegalArgumentException.class,
                () -> new Theme("bad", Palette.DARK, 20, 4, 10, 22, 100, 200));
    }

    @Test
    void withMaxContentWidthLowersMinToo() {
        Theme t = Theme.DARK.withMaxContentWidth(100);
        assertEquals(100, t.maxContentWidth());
        assertEquals(100, t.minContentWidth());
    }
}
