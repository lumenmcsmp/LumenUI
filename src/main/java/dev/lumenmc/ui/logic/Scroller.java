package dev.lumenmc.ui.logic;

/** Vertical scroll state for a viewport over taller content, plus scrollbar maths. Pure logic. */
public final class Scroller {
    private static final int MIN_THUMB = 12;

    private int viewport;
    private int content;
    private int offset;

    public int viewport() {
        return viewport;
    }

    public int content() {
        return content;
    }

    public int offset() {
        return offset;
    }

    /** Largest valid offset (0 when everything fits). */
    public int max() {
        return Math.max(0, content - viewport);
    }

    public boolean needsBar() {
        return content > viewport;
    }

    public void setViewport(int height) {
        viewport = Math.max(0, height);
        clamp();
    }

    public void setContent(int height) {
        content = Math.max(0, height);
        clamp();
    }

    public void scrollBy(int pixels) {
        offset += pixels;
        clamp();
    }

    public void scrollTo(int pixels) {
        offset = pixels;
        clamp();
    }

    /** Scrolls the minimum amount that brings [y, y+h) (content coordinates) fully into view. */
    public void ensureVisible(int y, int h) {
        if (y < offset) offset = y;
        else if (y + h > offset + viewport) offset = y + h - viewport;
        clamp();
    }

    private void clamp() {
        offset = Math.max(0, Math.min(max(), offset));
    }

    public int thumbHeight(int trackHeight) {
        if (!needsBar()) return trackHeight;
        return Math.max(MIN_THUMB, Math.min(trackHeight, (int) ((long) trackHeight * viewport / content)));
    }

    /** Thumb top relative to the track top. */
    public int thumbY(int trackHeight) {
        int range = trackHeight - thumbHeight(trackHeight);
        if (max() == 0 || range <= 0) return 0;
        return (int) Math.round((double) offset / max() * range);
    }

    /** Offset that puts the thumb's top at {@code thumbTop} (relative to the track), for dragging. */
    public int offsetForThumb(int trackHeight, int thumbTop) {
        int range = trackHeight - thumbHeight(trackHeight);
        if (range <= 0) return 0;
        double t = Math.max(0, Math.min(1, (double) thumbTop / range));
        return (int) Math.round(t * max());
    }
}
