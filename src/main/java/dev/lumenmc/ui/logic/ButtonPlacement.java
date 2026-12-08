package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;

/** Where a user-moved button ends up. Pure, no Minecraft classes. */
@ApiStatus.Experimental
public final class ButtonPlacement {
    private ButtonPlacement() {
    }

    /** Default position plus the user's offset, kept fully inside the screen (a button bigger than the screen pins to 0). */
    public static int[] place(int defaultX, int defaultY, int dx, int dy, int w, int h, int screenW, int screenH) {
        return new int[]{clamp(defaultX + dx, screenW - w), clamp(defaultY + dy, screenH - h)};
    }

    /** The offset to store so a button dropped at (x, y) lands there (after clamping) relative to its default spot. */
    public static int[] offsetFor(int x, int y, int defaultX, int defaultY, int w, int h, int screenW, int screenH) {
        int cx = clamp(x, screenW - w);
        int cy = clamp(y, screenH - h);
        return new int[]{cx - defaultX, cy - defaultY};
    }

    private static int clamp(int v, int max) {
        return Math.max(0, Math.min(Math.max(0, max), v));
    }
}
