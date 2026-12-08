package dev.lumenmc.ui.overlay;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ButtonStoreBrokenFileTest {
    @Test
    void unreadableLinesAreBackedUpBeforeAnySave(@TempDir Path dir) throws Exception {
        Path file = dir.resolve(ButtonStore.FILE);
        Files.writeString(file, "a:b false 3 4\nc:d\tfalse\t1\t2\n"); // first line typed with spaces
        ButtonStore.Loaded loaded = ButtonStore.load(file);
        assertFalse(loaded.prefs().isEnabled("c:d"));
        assertTrue(loaded.writable());
        assertEquals(Files.readString(file), Files.readString(dir.resolve(ButtonStore.FILE + ".broken")));
    }

    @Test
    void notUtf8IsBackedUp(@TempDir Path dir) throws Exception {
        Path file = dir.resolve(ButtonStore.FILE);
        byte[] junk = {(byte) 0xC3, (byte) 0x28, '\n'};
        Files.write(file, junk);
        ButtonStore.load(file);
        assertArrayEquals(junk, Files.readAllBytes(dir.resolve(ButtonStore.FILE + ".broken")));
    }

    @Test
    void goodFileLeavesNoBackup(@TempDir Path dir) throws Exception {
        Path file = dir.resolve(ButtonStore.FILE);
        Files.writeString(file, "c:d\tfalse\t1\t2\r\n\n");
        assertTrue(ButtonStore.load(file).writable());
        assertFalse(Files.exists(dir.resolve(ButtonStore.FILE + ".broken")));
    }
}
