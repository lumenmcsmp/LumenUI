package dev.lumenmc.ui.logic;

/**
 * Cursor, scroll window and popup placement for a dropdown list. Pure logic, no Minecraft types.
 */
public final class DropdownModel {
    private final int size;
    private final int visibleRows;
    private int cursor;
    private int scroll;

    public DropdownModel(int size, int maxRows, int selectedIndex) {
        this.size = Math.max(0, size);
        this.visibleRows = Math.max(0, Math.min(this.size, maxRows));
        this.cursor = this.size == 0 ? 0 : Math.max(0, Math.min(this.size - 1, selectedIndex));
        reveal();
    }

    public int size() {
        return size;
    }

    public int visibleRows() {
        return visibleRows;
    }

    public int cursor() {
        return cursor;
    }

    public int scroll() {
        return scroll;
    }

    public boolean needsScrollbar() {
        return size > visibleRows;
    }

    /** Moves the cursor (clamped, no wrap) and scrolls so it stays visible. */
    public void move(int delta) {
        if (size == 0) return;
        cursor = Math.max(0, Math.min(size - 1, cursor + delta));
        reveal();
    }

    /** Scrolls the window without moving the cursor (mouse wheel). */
    public void scrollBy(int delta) {
        scroll = Math.max(0, Math.min(Math.max(0, size - visibleRows), scroll + delta));
    }

    /** Option index under a visible row (0 = first visible), or -1 when out of range. */
    public int indexAtRow(int row) {
        if (row < 0 || row >= visibleRows) return -1;
        int i = scroll + row;
        return i < size ? i : -1;
    }

    private void reveal() {
        if (cursor < scroll) scroll = cursor;
        else if (cursor >= scroll + visibleRows) scroll = cursor - visibleRows + 1;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, size - visibleRows)));
    }

    /** Rows that fit on a screen of the given height, leaving a small margin. */
    public static int maxRowsFor(int screenHeight, int rowHeight) {
        return Math.max(1, (screenHeight - 8) / rowHeight);
    }

    /**
     * Top Y of the popup: below the anchor if it fits, else above it, else pinned inside the screen.
     */
    public static int popupTop(int screenHeight, int anchorY, int anchorHeight, int popupHeight) {
        int below = screenHeight - (anchorY + anchorHeight) - 4;
        if (popupHeight <= below) return anchorY + anchorHeight;
        if (popupHeight <= anchorY - 4) return anchorY - popupHeight;
        return Math.max(4, screenHeight - 4 - popupHeight);
    }

    /** Left X of the popup, shifted so it stays fully on screen. */
    public static int popupLeft(int screenWidth, int x, int popupWidth) {
        return Math.max(2, Math.min(x, screenWidth - popupWidth - 2));
    }
}
