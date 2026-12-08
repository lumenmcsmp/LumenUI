package dev.lumenmc.ui.logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FeedbackLogicTest {
    @Test
    void gateDropsRepeatsInsideCooldownOnly() {
        ToastGate g = new ToastGate(1000);
        assertTrue(g.allow("a", 0));
        assertFalse(g.allow("a", 999));
        assertTrue(g.allow("b", 10), "other key");
        assertTrue(g.allow("a", 1000));
        assertTrue(g.allow("a", 500), "clock went backwards: let it through");
    }

    @Test
    void tabWrapsBothWays() {
        FocusRing r = new FocusRing(3, 1);
        assertEquals(1, r.tab(1));
        assertEquals(2, r.tab(1));
        assertEquals(0, r.tab(1));
        assertEquals(2, r.tab(-1));
    }

    @Test
    void emptyRingIsSafe() {
        FocusRing r = new FocusRing(0, 3);
        assertEquals(-1, r.tab(1));
        assertEquals(-1, r.arrow(1, 0));
        assertEquals(-1, r.index());
    }

    @Test
    void arrowsStopAtEdgesAndHandleShortLastRow() {
        FocusRing r = new FocusRing(7, 3); // rows: 0 1 2 / 3 4 5 / 6
        r.set(0);
        assertEquals(0, r.arrow(-1, 0));
        assertEquals(0, r.arrow(0, -1));
        assertEquals(1, r.arrow(1, 0));
        assertEquals(4, r.arrow(0, 1));
        assertEquals(6, r.arrow(0, 1), "short row: land on the last item");
        assertEquals(6, r.arrow(0, 1), "bottom edge");
        r.set(2);
        assertEquals(2, r.arrow(1, 0), "right edge");
    }

    @Test
    void scaleHelperPicksRoomyScales() {
        assertEquals(4, ScaleHelper.maxScaleFor(1920, 1080, 427, 240));
        assertEquals(1, ScaleHelper.maxScaleFor(300, 200, 427, 240), "never below 1");
        assertTrue(ScaleHelper.fits(1920, 1080, 4, 427, 240));
        assertFalse(ScaleHelper.fits(1920, 1080, 5, 427, 240));
        assertEquals(2, ScaleHelper.comfortable(1920, 1080, 427, 240));
        assertEquals(1, ScaleHelper.comfortable(854, 480, 427, 240));
        assertEquals(1, ScaleHelper.comfortable(500, 300, 427, 240));
    }
}
