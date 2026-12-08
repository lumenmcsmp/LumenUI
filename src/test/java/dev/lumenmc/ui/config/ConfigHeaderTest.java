package dev.lumenmc.ui.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigHeaderTest {
    @Test
    void wrappedHeadersPushTheRowsDown() {
        List<ConfigRows.Row> rows = List.of(new ConfigRows.Header("a long hint"));
        var placed = ConfigRows.place(rows, h -> ConfigRows.headerHeight(20, 3, 10), 24);
        assertEquals(40, ConfigRows.totalHeight(placed));
        assertEquals(20, ConfigRows.headerHeight(20, 1, 10));
    }
}
