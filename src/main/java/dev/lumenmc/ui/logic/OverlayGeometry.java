package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Side;

/**
 * Where a panel goes next to a container window (inventory, chest...). Pure, no Minecraft classes.
 * The panel sits beside the window on the wanted side; when that side has no room it flips to the opposite one.
 * Only when neither side fits does it overlap the window, clamped inside the screen.
 */
@ApiStatus.Experimental
public final class OverlayGeometry {
    private OverlayGeometry() {
    }

    /** Result of {@link #place}: where the panel went, on which side, and whether it had to cover the window. */
    public record Placement(Rect rect, Side side, boolean overlapsWindow) {
    }

    /**
     * @param window    the container window (leftPos, topPos, imageWidth, imageHeight)
     * @param side      preferred side
     * @param gap       space between window and panel
     * @param alongEdge shift along the shared edge, from the window's top (left/right) or left (top/bottom)
     */
    public static Placement place(Rect window, int screenW, int screenH, Side side, int w, int h, int gap, int alongEdge) {
        Rect first = beside(window, screenW, screenH, side, w, h, gap, alongEdge);
        if (fits(first, screenW, screenH)) return new Placement(first, side, false);
        Rect second = beside(window, screenW, screenH, side.opposite(), w, h, gap, alongEdge);
        if (fits(second, screenW, screenH)) return new Placement(second, side.opposite(), false);
        Rect clamped = new Rect(clamp(first.x(), screenW - w), clamp(first.y(), screenH - h), w, h);
        return new Placement(clamped, side, clamped.intersects(window));
    }

    private static Rect beside(Rect win, int sw, int sh, Side side, int w, int h, int gap, int along) {
        return switch (side) {
            case LEFT -> new Rect(win.x() - gap - w, clamp(win.y() + along, sh - h), w, h);
            case RIGHT -> new Rect(win.right() + gap, clamp(win.y() + along, sh - h), w, h);
            case TOP -> new Rect(clamp(win.x() + along, sw - w), win.y() - gap - h, w, h);
            case BOTTOM -> new Rect(clamp(win.x() + along, sw - w), win.bottom() + gap, w, h);
        };
    }

    private static boolean fits(Rect r, int sw, int sh) {
        return r.x() >= 0 && r.y() >= 0 && r.right() <= sw && r.bottom() <= sh;
    }

    /** Keeps a coordinate in [0, max]; a panel bigger than the screen pins to 0. */
    private static int clamp(int v, int max) {
        return Math.max(0, Math.min(Math.max(0, max), v));
    }
}
