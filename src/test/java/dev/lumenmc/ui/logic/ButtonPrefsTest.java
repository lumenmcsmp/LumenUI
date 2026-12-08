package dev.lumenmc.ui.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ButtonPrefsTest {
    @Test
    void untouchedButtonIsShownAtOrigin() {
        ButtonPrefs p = new ButtonPrefs();
        assertTrue(p.isEnabled("a:b"));
        assertEquals(0, p.dx("a:b"));
        assertTrue(p.savedIds().isEmpty());
    }

    @Test
    void hideMoveAndResetKeepsVisibility() {
        ButtonPrefs p = new ButtonPrefs();
        p.setEnabled("a:b", false);
        p.setOffset("a:b", 5, -7);
        assertFalse(p.isEnabled("a:b"));
        p.resetPosition("a:b");
        assertEquals(0, p.dx("a:b"));
        assertFalse(p.isEnabled("a:b"));
        p.setEnabled("a:b", true);
        assertTrue(p.savedIds().isEmpty(), "back to default drops the entry");
    }

    @Test
    void roundTripAndBadLines() {
        ButtonPrefs p = new ButtonPrefs();
        p.setOffset("a:b", 3, 4);
        p.setEnabled("c:d", false);
        ButtonPrefs q = ButtonPrefs.parse(p.serialize() + "garbage\nx\ttrue\tNaN\t1\n");
        assertEquals(3, q.dx("a:b"));
        assertEquals(4, q.dy("a:b"));
        assertFalse(q.isEnabled("c:d"));
        assertEquals(2, q.savedIds().size());
    }

    @Test
    void resetAllClears() {
        ButtonPrefs p = new ButtonPrefs();
        p.setOffset("a:b", 1, 1);
        p.resetAll();
        assertTrue(p.savedIds().isEmpty());
    }
}
