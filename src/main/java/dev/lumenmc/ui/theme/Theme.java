package dev.lumenmc.ui.theme;

import java.util.Objects;

/**
 * A palette plus the spacing metrics shared by all components. Immutable; derive variants with the {@code with*}
 * methods.
 */
public record Theme(
        String id,
        Palette palette,
        int buttonHeight,
        int gap,
        int margin,
        int rowHeight,
        int maxContentWidth,
        int minContentWidth) {

    public static final int DEFAULT_BUTTON_H = 20;

    public Theme {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(palette, "palette");
        if (minContentWidth > maxContentWidth) {
            throw new IllegalArgumentException("minContentWidth > maxContentWidth");
        }
    }

    public static final Theme DARK = new Theme("dark", Palette.DARK, DEFAULT_BUTTON_H, 4, 10, 22, 310, 150);
    public static final Theme LIGHT = new Theme("light", Palette.LIGHT, DEFAULT_BUTTON_H, 4, 10, 22, 310, 150);

    public Theme withPalette(String newId, Palette newPalette) {
        return new Theme(newId, newPalette, buttonHeight, gap, margin, rowHeight, maxContentWidth, minContentWidth);
    }

    public Theme withMaxContentWidth(int width) {
        return new Theme(id, palette, buttonHeight, gap, margin, rowHeight, width, Math.min(minContentWidth, width));
    }
}
