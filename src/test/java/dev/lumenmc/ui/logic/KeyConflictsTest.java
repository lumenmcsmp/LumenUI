package dev.lumenmc.ui.logic;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KeyConflictsTest {
    private final Map<String, String> all = Map.of(
            "key.a", "key.keyboard.k", "key.b", "key.keyboard.k", "key.c", "key.keyboard.l",
            "key.d", "key.keyboard.unknown", "key.e", "key.keyboard.unknown");

    @Test void findsOthersOnTheSameKey() {
        assertEquals(List.of("key.b"), KeyConflicts.with("key.a", "key.keyboard.k", all));
    }

    @Test void aKeyNeverConflictsWithItself() {
        assertTrue(KeyConflicts.with("key.c", "key.keyboard.l", all).isEmpty());
    }

    @Test void unboundNeverConflicts() {
        assertTrue(KeyConflicts.with("key.d", "key.keyboard.unknown", all).isEmpty());
        assertTrue(KeyConflicts.with("key.d", null, all).isEmpty());
        assertTrue(KeyConflicts.isUnbound(""));
    }
}
