package dev.lumenmc.ui.layout;

/** Where a box sits inside a container. */
public enum Anchor {
    TOP_LEFT(0, 0), TOP(1, 0), TOP_RIGHT(2, 0),
    LEFT(0, 1), CENTER(1, 1), RIGHT(2, 1),
    BOTTOM_LEFT(0, 2), BOTTOM(1, 2), BOTTOM_RIGHT(2, 2);

    private final int col;
    private final int row;

    Anchor(int col, int row) {
        this.col = col;
        this.row = row;
    }

    /**
     * Places a {@code w x h} box inside {@code container}, shifted by the offsets (which move it away from the
     * anchored edge: positive x goes right, positive y goes down) and clamped so it stays inside the container.
     * A box bigger than the container pins to the container's top-left.
     */
    public Rect place(Rect container, int w, int h, int offsetX, int offsetY) {
        int x = container.x() + (container.w() - w) * col / 2 + offsetX;
        int y = container.y() + (container.h() - h) * row / 2 + offsetY;
        int maxX = container.right() - w;
        int maxY = container.bottom() - h;
        x = Math.max(container.x(), Math.min(maxX, x));
        y = Math.max(container.y(), Math.min(maxY, y));
        return new Rect(x, y, w, h);
    }

    public Rect place(Rect container, int w, int h) {
        return place(container, w, h, 0, 0);
    }
}
