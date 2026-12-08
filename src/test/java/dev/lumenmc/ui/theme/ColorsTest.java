package dev.lumenmc.ui.theme;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ColorsTest {
    @Test
    void channelsRoundTrip() {
        int c = Colors.argb(0x12, 0x34, 0x56, 0x78);
        assertEquals(0x12345678, c);
        assertEquals(0x12, Colors.alpha(c));
        assertEquals(0x34, Colors.red(c));
        assertEquals(0x56, Colors.green(c));
        assertEquals(0x78, Colors.blue(c));
    }

    @Test
    void argbClampsOutOfRangeChannels() {
        assertEquals(0xFF00FF00, Colors.argb(300, -5, 255, 0));
    }

    @Test
    void withAlphaKeepsRgbAndOpaqueForcesFullAlpha() {
        assertEquals(0x80FFAA00, Colors.withAlpha(0xFFFFAA00, 0x80));
        assertEquals(0xFF123456, Colors.opaque(0x00123456));
        assertEquals(0xFF123456, Colors.opaque(0x123456));
    }

    @Test
    void mixEndpointsAndMidpoint() {
        assertEquals(0xFF000000, Colors.mix(0xFF000000, 0xFFFFFFFF, 0));
        assertEquals(0xFFFFFFFF, Colors.mix(0xFF000000, 0xFFFFFFFF, 1));
        assertEquals(0xFF808080, Colors.mix(0xFF000000, 0xFFFFFFFF, 0.5));
        assertEquals(0xFFFFFFFF, Colors.mix(0xFF000000, 0xFFFFFFFF, 7), "t is clamped");
    }

    @Test
    void lightenAndDarkenKeepAlpha() {
        assertEquals(0x80FFFFFF, Colors.lighten(0x80FFFFFF, 0.5));
        assertEquals(0x80000000, Colors.darken(0x80000000, 0.5));
        assertEquals(0xFF000000, Colors.darken(0xFF808080, 1));
    }
}
