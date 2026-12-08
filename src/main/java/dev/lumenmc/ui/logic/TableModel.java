package dev.lumenmc.ui.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Sort state of a table: click a column header to sort by it, click again to flip the direction. Pure logic. */
public final class TableModel<T> {
    private final Map<String, Comparator<T>> columns;
    private String sortId;
    private boolean ascending = true;

    /** Column id → comparator. Columns with a null comparator are not sortable. */
    public TableModel(Map<String, Comparator<T>> columns) {
        this.columns = columns;
    }

    public String sortId() {
        return sortId;
    }

    public boolean ascending() {
        return ascending;
    }

    /** Returns false (and changes nothing) when the column is not sortable. */
    public boolean clickHeader(String id) {
        if (columns.get(id) == null) return false;
        if (id.equals(sortId)) ascending = !ascending;
        else {
            sortId = id;
            ascending = true;
        }
        return true;
    }

    public List<T> sorted(List<T> items) {
        List<T> out = new ArrayList<>(items);
        Comparator<T> cmp = sortId == null ? null : columns.get(sortId);
        if (cmp != null) out.sort(ascending ? cmp : cmp.reversed());
        return out;
    }
}
