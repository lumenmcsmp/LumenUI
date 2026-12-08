package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.layout.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * A grid of cells, each holding a small int state (0 = off, 1 = on, ... up to {@code stateCount - 1}).
 * Supports click-and-drag painting: pressing a cell advances its state, and dragging over other cells paints them
 * with that same new state. Cells can be disabled (never painted). Pure, no Minecraft classes.
 */
@ApiStatus.Experimental
public final class SlotGridModel {
    private final int columns;
    private final int rows;
    private final int stateCount;
    private final int[] states;
    private final boolean[] disabled;
    private int paintValue = -1;

    public SlotGridModel(int columns, int rows, int stateCount) {
        if (columns < 1 || rows < 1 || stateCount < 2) throw new IllegalArgumentException("bad grid");
        this.columns = columns;
        this.rows = rows;
        this.stateCount = stateCount;
        this.states = new int[columns * rows];
        this.disabled = new boolean[columns * rows];
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }

    public int size() {
        return states.length;
    }

    /** Cell index for a column/row, or -1 outside the grid. */
    public int index(int column, int row) {
        if (column < 0 || column >= columns || row < 0 || row >= rows) return -1;
        return row * columns + column;
    }

    public int get(int index) {
        return states[index];
    }

    public void set(int index, int state) {
        if (state < 0 || state >= stateCount) throw new IllegalArgumentException("state " + state);
        states[index] = state;
    }

    public boolean disabled(int index) {
        return disabled[index];
    }

    public void setDisabled(int index, boolean value) {
        disabled[index] = value;
    }

    /** Indices whose state equals {@code state}, in order. */
    public List<Integer> indicesWith(int state) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < states.length; i++) if (states[i] == state) out.add(i);
        return out;
    }

    /**
     * Cell under a point, for a grid of square {@code cell}-sized cells separated by {@code gap}, drawn from the
     * top-left of {@code area}. -1 when the point is outside the grid or in a gap.
     */
    public int cellAt(Rect area, int cell, int gap, double px, double py) {
        double lx = px - area.x();
        double ly = py - area.y();
        if (lx < 0 || ly < 0) return -1;
        int pitch = cell + gap;
        int col = (int) (lx / pitch);
        int row = (int) (ly / pitch);
        if (lx - col * pitch >= cell || ly - row * pitch >= cell) return -1;
        return index(col, row);
    }

    public Rect cellRect(Rect area, int cell, int gap, int index) {
        int pitch = cell + gap;
        return new Rect(area.x() + (index % columns) * pitch, area.y() + (index / columns) * pitch, cell, cell);
    }

    /** Total size of the grid for a cell size and gap. */
    public Rect bounds(int x, int y, int cell, int gap) {
        return new Rect(x, y, columns * cell + (columns - 1) * gap, rows * cell + (rows - 1) * gap);
    }

    /** Starts a paint stroke on a cell: advances its state and remembers it for the drag. Returns true if changed. */
    public boolean beginPaint(int index) {
        paintValue = -1;
        if (index < 0 || disabled[index]) return false;
        paintValue = (states[index] + 1) % stateCount;
        states[index] = paintValue;
        return true;
    }

    /** Continues a stroke over a cell. Returns true if the cell changed. */
    public boolean dragTo(int index) {
        if (paintValue < 0 || index < 0 || disabled[index] || states[index] == paintValue) return false;
        states[index] = paintValue;
        return true;
    }

    public void endPaint() {
        paintValue = -1;
    }

    public boolean painting() {
        return paintValue >= 0;
    }
}
