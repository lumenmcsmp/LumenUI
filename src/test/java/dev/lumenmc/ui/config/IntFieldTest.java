package dev.lumenmc.ui.config;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntFieldTest {
    @Test
    void onlyValuesInRangeAreStored() {
        AtomicInteger value = new AtomicInteger(250);
        Entries.IntField field = new Entries.IntField(null, value::get, value::set, 250, 100, 5000);
        assertTrue(field.accept("1000"));
        assertEquals(1000, value.get());
        assertTrue(field.accept("5000"));
        assertFalse(field.accept("50000"));
        assertFalse(field.accept("abc"));
        assertEquals(5000, value.get());
    }
}
