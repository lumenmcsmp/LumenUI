package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;
/**
 * Keyboard / gamepad focus over a grid of items laid out row by row (a plain list is one column).
 * Tab-style steps wrap around; arrow steps stop at the edges. Pure.
 */
@ApiStatus.Experimental
public final class FocusRing {
    private final int count;
    private final int columns;
    private int index;

    public FocusRing(int count, int columns) {
        if (count < 0 || columns < 1) throw new IllegalArgumentException("bad ring");
        this.count = count;
        this.columns = columns;
        this.index = count == 0 ? -1 : 0;
    }

    public int index() {
        return index;
    }

    public void set(int i) {
        index = count == 0 ? -1 : Math.max(0, Math.min(count - 1, i));
    }

    /** Tab (+1) / Shift-Tab (-1): moves and wraps. From no focus, +1 goes to the first and -1 to the last. */
    public int tab(int delta) {
        if (count == 0) return -1;
        if (index < 0) index = delta >= 0 ? 0 : count - 1;
        else index = Math.floorMod(index + delta, count);
        return index;
    }

    /** Arrow keys: dx/dy in -1..1. Stops at the edges; a short last row keeps the column when it can. */
    public int arrow(int dx, int dy) {
        if (count == 0) return -1;
        if (index < 0) return set0();
        int col = index % columns;
        int row = index / columns;
        int ncol = col + dx;
        int nrow = row + dy;
        if (ncol < 0 || ncol >= columns) ncol = col;
        int rows = (count + columns - 1) / columns;
        if (nrow < 0 || nrow >= rows) nrow = row;
        int target = nrow * columns + ncol;
        if (target >= count) target = dy > 0 ? count - 1 : index;
        index = target;
        return index;
    }

    private int set0() {
        index = 0;
        return 0;
    }
}
