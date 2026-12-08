package dev.lumenmc.ui.logic;

/** Selected-tab state with wrap-around navigation. Pure logic. */
public final class TabModel {
    private final int count;
    private int selected;

    public TabModel(int count, int selected) {
        this.count = Math.max(0, count);
        this.selected = this.count == 0 ? 0 : Math.max(0, Math.min(this.count - 1, selected));
    }

    public int count() {
        return count;
    }

    public int selected() {
        return selected;
    }

    /** Selects a tab; out-of-range indexes are ignored. Returns true if the selection changed. */
    public boolean select(int index) {
        if (index < 0 || index >= count || index == selected) return false;
        selected = index;
        return true;
    }

    /** Moves by {@code delta} tabs with wrap-around. */
    public boolean step(int delta) {
        if (count == 0) return false;
        return select(((selected + delta) % count + count) % count);
    }
}
