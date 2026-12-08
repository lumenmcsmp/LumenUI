package dev.lumenmc.ui.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import org.junit.jupiter.api.Test;

class ConfigRowsTest {
    private record Stub(String section, String searchText) implements ConfigEntry {
        @Override
        public boolean isDefault() {
            return true;
        }

        @Override
        public void reset() {
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            throw new UnsupportedOperationException();
        }
    }

    private static final List<Stub> ENTRIES = List.of(
            new Stub("Display", "Show beam"), new Stub("Display", "Show label"),
            new Stub("Keys", "Open list key"), new Stub("Keys", "Quick add key"), new Stub("", "Loose option"));

    private static int headers(List<ConfigRows.Row> rows) {
        return (int) rows.stream().filter(r -> r instanceof ConfigRows.Header).count();
    }

    @Test
    void blankQueryShowsEverythingWithOneHeaderPerSection() {
        List<ConfigRows.Row> rows = ConfigRows.flatten(ENTRIES, "");
        assertEquals(5 + 2, rows.size());
        assertEquals(2, headers(rows));
        assertEquals(new ConfigRows.Header("Display"), rows.get(0));
        assertEquals(new ConfigRows.Header("Keys"), rows.get(3));
    }

    @Test
    void entriesWithoutSectionGetNoHeader() {
        List<ConfigRows.Row> rows = ConfigRows.flatten(List.of(new Stub("", "a"), new Stub("", "b")), "");
        assertEquals(2, rows.size());
        assertEquals(0, headers(rows));
    }

    @Test
    void queryFiltersEntriesAndDropsEmptySections() {
        List<ConfigRows.Row> rows = ConfigRows.flatten(ENTRIES, "label");
        assertEquals(2, rows.size());
        assertEquals(new ConfigRows.Header("Display"), rows.get(0));
        assertEquals(new ConfigRows.Item(ENTRIES.get(1)), rows.get(1));
    }

    @Test
    void sectionNameMatchShowsTheWholeSection() {
        List<ConfigRows.Row> rows = ConfigRows.flatten(ENTRIES, "keys");
        assertEquals(3, rows.size());
        assertEquals(1, headers(rows));
    }

    @Test
    void noMatchGivesEmptyList() {
        assertTrue(ConfigRows.flatten(ENTRIES, "zzz").isEmpty());
    }

    @Test
    void placeStacksRowsAndTotalsHeight() {
        List<ConfigRows.Placed> placed = ConfigRows.place(ConfigRows.flatten(ENTRIES, "show"), 20, 24);
        assertEquals(3, placed.size());
        assertEquals(0, placed.get(0).y());
        assertEquals(20, placed.get(1).y());
        assertEquals(44, placed.get(2).y());
        assertEquals(20 + 24 * 2, ConfigRows.totalHeight(placed));
        assertEquals(0, ConfigRows.totalHeight(List.of()));
    }
}
