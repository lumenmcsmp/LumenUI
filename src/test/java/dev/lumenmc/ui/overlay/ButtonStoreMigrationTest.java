package dev.lumenmc.ui.overlay;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ButtonStoreMigrationTest {
    @Test
    void copiesLegacyFileOnceAndKeepsTheOld(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("leivurui-buttons.txt"), "a:b hide\n");
        assertTrue(ButtonStore.migrateLegacy(dir));
        assertEquals("a:b hide\n", Files.readString(dir.resolve("lumenui-buttons.txt")));
        assertTrue(Files.exists(dir.resolve("leivurui-buttons.txt")), "old file stays");
        Files.writeString(dir.resolve("lumenui-buttons.txt"), "new\n");
        assertFalse(ButtonStore.migrateLegacy(dir), "never overwrites the new file");
        assertEquals("new\n", Files.readString(dir.resolve("lumenui-buttons.txt")));
    }

    @Test
    void nothingToMigrate(@TempDir Path dir) {
        assertFalse(ButtonStore.migrateLegacy(dir));
        assertFalse(Files.exists(dir.resolve("lumenui-buttons.txt")));
    }
}
