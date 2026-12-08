package dev.lumenmc.ui.theme;

/**
 * Every colour a LumenUI component draws with, as ARGB ints. Vanilla buttons keep their own textures; the palette
 * covers text, panels, popups, rows and state colours.
 */
public record Palette(
        int text,
        int textMuted,
        int textDim,
        int title,
        int panel,
        int panelAlt,
        int popupFill,
        int popupBorder,
        int backdrop,
        int rowHover,
        int rowSelected,
        int accent,
        int positive,
        int negative,
        int warning) {

    /** The OpenWaypoints look: white/grey text, near-black popups with a white border, dimmed backdrop. */
    public static final Palette DARK = new Palette(
            0xFFFFFFFF, 0xFFAAAAAA, 0xFF888888, 0xFFFFFFFF,
            0xFF2A2A2A, 0xFF202020, 0xFF101010, 0xFFFFFFFF, 0x66000000,
            0x80FFFFFF, 0xFF404060, 0xFF6C6CFF,
            0xFF55FF55, 0xFFFF5555, 0xFFFFAA00);

    public static final Palette LIGHT = new Palette(
            0xFF1A1A1A, 0xFF555555, 0xFF777777, 0xFF000000,
            0xFFE6E6E6, 0xFFD8D8D8, 0xFFF4F4F4, 0xFF1A1A1A, 0x66FFFFFF,
            0x40000000, 0xFFB8B8E0, 0xFF3A3AD0,
            0xFF1F9D1F, 0xFFC02020, 0xFFB86E00);

    public Palette withAccent(int newAccent) {
        return new Palette(text, textMuted, textDim, title, panel, panelAlt, popupFill, popupBorder, backdrop,
                rowHover, rowSelected, newAccent, positive, negative, warning);
    }
}
