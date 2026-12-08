package dev.lumenmc.ui.logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LogicTest {
    @Test
    void linearSliderSnapsAndClamps() {
        SliderMapping m = SliderMapping.linear(0, 10000, 100);
        assertEquals(0, m.value(0));
        assertEquals(10000, m.value(1));
        assertEquals(5000, m.value(0.5));
        assertEquals(10000, m.value(5), "position clamps");
        assertEquals(0.5, m.pos(5000));
        assertEquals(1, m.pos(99999));
        assertEquals(1200, m.value(0.1234));
    }

    @Test
    void invertedSliderFlipsEnds() {
        SliderMapping m = SliderMapping.inverted(0, 500, 1);
        assertEquals(500, m.value(0));
        assertEquals(0, m.value(1));
        assertEquals(0.0, m.pos(500));
        assertEquals(1.0, m.pos(0));
    }

    @Test
    void centeredSliderPutsMidInTheMiddle() {
        // The OpenWaypoints size slider: 0.1x .. 1x .. 4x.
        SliderMapping m = SliderMapping.centered(0.1, 1.0, 4.0, 0.05);
        assertEquals(0.1, m.value(0));
        assertEquals(1.0, m.value(0.5));
        assertEquals(4.0, m.value(1));
        assertEquals(0.5, m.pos(1.0), 1e-9);
        assertEquals(0.75, m.pos(2.5), 1e-9);
        assertEquals(0.55, m.value(0.25), 1e-9, "snaps from min without float noise");
    }

    @Test
    void sliderRejectsBadRanges() {
        assertThrows(IllegalArgumentException.class, () -> SliderMapping.linear(5, 5, 1));
        assertThrows(IllegalArgumentException.class, () -> SliderMapping.linear(0, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> SliderMapping.centered(0, 0, 5, 1));
    }

    @Test
    void sliderRoundTripsEveryStep() {
        SliderMapping m = SliderMapping.centered(0.1, 1.0, 4.0, 0.05);
        for (double v = 0.1; v <= 4.0 + 1e-9; v += 0.05) {
            double snapped = m.snap(v);
            assertEquals(snapped, m.value(m.pos(snapped)), 1e-9, "value " + snapped);
        }
    }

    @Test
    void dropdownCursorKeepsWindowOnTheSelection() {
        DropdownModel d = new DropdownModel(10, 4, 7);
        assertEquals(7, d.cursor());
        assertEquals(4, d.scroll(), "selected row is revealed at the bottom of the window");
        d.move(-100);
        assertEquals(0, d.cursor());
        assertEquals(0, d.scroll());
        d.move(100);
        assertEquals(9, d.cursor());
        assertEquals(6, d.scroll());
    }

    @Test
    void dropdownScrollAndRowLookup() {
        DropdownModel d = new DropdownModel(10, 4, 0);
        assertTrue(d.needsScrollbar());
        d.scrollBy(3);
        assertEquals(3, d.indexAtRow(0));
        d.scrollBy(99);
        assertEquals(6, d.scroll());
        assertEquals(-1, d.indexAtRow(4));
        assertEquals(-1, d.indexAtRow(-1));
    }

    @Test
    void dropdownHandlesShortAndEmptyLists() {
        DropdownModel two = new DropdownModel(2, 8, 1);
        assertEquals(2, two.visibleRows());
        assertFalse(two.needsScrollbar());
        assertEquals(-1, two.indexAtRow(2));
        DropdownModel none = new DropdownModel(0, 8, 3);
        none.move(1);
        assertEquals(0, none.cursor());
        assertEquals(-1, none.indexAtRow(0));
    }

    @Test
    void dropdownPopupPlacement() {
        assertEquals(120, DropdownModel.popupTop(300, 100, 20, 64), "below when it fits");
        assertEquals(236 - 64, DropdownModel.popupTop(300, 236, 20, 64), "above when below is cramped");
        assertEquals(300 - 4 - 280, DropdownModel.popupTop(300, 100, 20, 280), "pinned when neither fits");
        assertEquals(2, DropdownModel.popupLeft(400, -50, 100));
        assertEquals(400 - 100 - 2, DropdownModel.popupLeft(400, 390, 100));
        assertEquals(1, DropdownModel.maxRowsFor(10, 16));
        assertEquals(10, DropdownModel.maxRowsFor(168, 16));
    }

    @Test
    void hsvRoundTripsPrimaryAndGreyColours() {
        for (int rgb : new int[] {0xFF0000, 0x00FF00, 0x0000FF, 0xFFFF00, 0x000000, 0xFFFFFF, 0x808080, 0x123456, 0xABCDEF}) {
            double[] hsv = Hsv.fromRgb(rgb);
            assertEquals(rgb, Hsv.toRgb(hsv[0], hsv[1], hsv[2]), "rgb " + Integer.toHexString(rgb));
        }
        assertEquals(0xFF0000, Hsv.toRgb(1.0, 1, 1), "hue wraps");
        assertEquals(0x00FFFF, Hsv.toRgb(0.5, 1, 1));
    }

    @Test
    void hexParsingAndFormatting() {
        assertEquals(0x1A2B3C, Hsv.parseHex("#1a2b3c").getAsInt());
        assertEquals(0x1A2B3C, Hsv.parseHex(" 1A2B3C ").getAsInt());
        assertEquals(0xFFAA00, Hsv.parseHex("#fa0").getAsInt());
        assertTrue(Hsv.parseHex("#12345").isEmpty());
        assertTrue(Hsv.parseHex("#12345G").isEmpty());
        assertTrue(Hsv.parseHex(null).isEmpty());
        assertEquals("#0000FF", Hsv.formatHex(0xFF0000FF));
    }

    @Test
    void tabsWrapAndIgnoreBadIndexes() {
        TabModel t = new TabModel(3, 0);
        assertTrue(t.step(-1));
        assertEquals(2, t.selected());
        assertTrue(t.step(1));
        assertEquals(0, t.selected());
        assertFalse(t.select(0), "same tab is not a change");
        assertFalse(t.select(9));
        assertFalse(new TabModel(0, 0).step(1));
        assertEquals(2, new TabModel(3, 99).selected());
    }

    @Test
    void searchMatchesAllWordsAnyOrderIgnoringCase() {
        assertTrue(Search.matches("", "anything"));
        assertTrue(Search.matches("  ", "anything"));
        assertTrue(Search.matches("iron PICK", "Iron Pickaxe"));
        assertTrue(Search.matches("pick iron", "Iron Pickaxe"));
        assertFalse(Search.matches("iron axe sword", "Iron Pickaxe"));
        assertFalse(Search.matches("x", null));
    }
}
