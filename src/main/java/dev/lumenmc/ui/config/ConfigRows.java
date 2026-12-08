package dev.lumenmc.ui.config;

import dev.lumenmc.ui.logic.Search;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** Turns entries + a search query into the flat list of rows a config screen shows. Pure logic. */
final class ConfigRows {
    private ConfigRows() {
    }

    public sealed interface Row permits Header, Item {
    }

    public record Header(String section) implements Row {
    }

    public record Item(ConfigEntry entry) implements Row {
    }

    /** A row with its top Y inside the scrolled content. */
    public record Placed(Row row, int y, int height) {
    }

    /**
     * Keeps the entries in order. A blank query shows everything. Otherwise an entry shows when its text matches, and
     * a section whose name matches shows all its entries. A header appears once, before the first visible entry of its
     * section (consecutive entries with the same section are one group).
     */
    public static List<Row> flatten(List<? extends ConfigEntry> entries, String query) {
        List<Row> rows = new ArrayList<>();
        String lastHeader = null;
        for (ConfigEntry e : entries) {
            boolean show = Search.matches(query, e.searchText()) || Search.matches(query, e.section());
            if (!show) continue;
            String section = e.section();
            if (!section.isEmpty() && !section.equals(lastHeader)) rows.add(new Header(section));
            lastHeader = section;
            rows.add(new Item(e));
        }
        return rows;
    }

    /** Stacks rows vertically; returns them with their Y. Total height is {@link #totalHeight}. */
    public static List<Placed> place(List<Row> rows, int headerH, int itemH) {
        return place(rows, h -> headerH, itemH);
    }

    /** A header grows by one line pitch for every extra line its text wraps to. */
    static int headerHeight(int oneLine, int lines, int linePitch) {
        return oneLine + Math.max(0, lines - 1) * linePitch;
    }

    static List<Placed> place(List<Row> rows, ToIntFunction<Header> headerH, int itemH) {
        List<Placed> out = new ArrayList<>(rows.size());
        int y = 0;
        for (Row r : rows) {
            int h = r instanceof Header header ? headerH.applyAsInt(header) : itemH;
            out.add(new Placed(r, y, h));
            y += h;
        }
        return out;
    }

    public static int totalHeight(List<Placed> placed) {
        if (placed.isEmpty()) return 0;
        Placed last = placed.get(placed.size() - 1);
        return last.y() + last.height();
    }
}
