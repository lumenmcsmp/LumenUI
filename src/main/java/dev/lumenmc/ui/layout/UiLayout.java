package dev.lumenmc.ui.layout;

import dev.lumenmc.ui.theme.Theme;

/**
 * Pure layout maths for a screen (no Minecraft types, unit-tested). One centered content column that shrinks on small
 * GUI scales, with fixed-height rows. Sizes come from the {@link Theme}.
 */
public final class UiLayout {
    private final int screenWidth;
    private final int screenHeight;
    private final Theme theme;

    public UiLayout(int screenWidth, int screenHeight, Theme theme) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.theme = theme;
    }

    public int screenWidth() {
        return screenWidth;
    }

    public int screenHeight() {
        return screenHeight;
    }

    /** Width of the content column. */
    public int width() {
        return Math.max(theme.minContentWidth(), Math.min(theme.maxContentWidth(), screenWidth - 2 * theme.margin()));
    }

    public int left() {
        return Math.max(0, (screenWidth - width()) / 2);
    }

    public int halfWidth() {
        return (width() - theme.gap()) / 2;
    }

    public int rightX() {
        return left() + width() - halfWidth();
    }

    /** Row pitch: button height plus a small gap. */
    public int row() {
        return theme.buttonHeight() + 2;
    }

    public int rowY(int top, int index) {
        return top + index * row();
    }

    /** Top of the content: centered when it fits, otherwise pinned near the top. */
    public int top(int contentHeight) {
        return Math.max(6, Math.min(28, (screenHeight - contentHeight) / 2));
    }

    /** The content column as a rect, from {@code top} down to the footer reserved at the bottom. */
    public Rect content(int top, int footerHeight) {
        int bottom = Math.max(top, screenHeight - footerHeight);
        return new Rect(left(), top, width(), bottom - top);
    }

    /** Y of a full-width button row pinned to the bottom edge (e.g. "Done"). */
    public int footerY() {
        return screenHeight - theme.buttonHeight() - 4;
    }
}
