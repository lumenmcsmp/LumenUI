package dev.lumenmc.ui.layout;

/** Vertical stack: hands out full-width rects top to bottom with a fixed gap. */
public final class Column {
    private final Rect area;
    private final int gap;
    private int cursor;

    public Column(Rect area, int gap) {
        this.area = area;
        this.gap = gap;
        this.cursor = area.y();
    }

    /** Next row of height {@code h}. Rows past the bottom are still returned (callers decide to clip or page). */
    public Rect next(int h) {
        Rect r = new Rect(area.x(), cursor, area.w(), h);
        cursor += h + gap;
        return r;
    }

    /** Skips vertical space without placing anything. */
    public void space(int h) {
        cursor += h;
    }

    /** Height left below the cursor (never negative). */
    public int remaining() {
        return Math.max(0, area.bottom() - cursor);
    }

    /** How many rows of height {@code h} fit in the area from the start, counting gaps. */
    public static int capacity(int areaHeight, int h, int gap) {
        if (h <= 0) return 0;
        return Math.max(0, (areaHeight + gap) / (h + gap));
    }
}
