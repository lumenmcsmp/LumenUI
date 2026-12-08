package dev.lumenmc.ui.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The rows of a searchable, sortable, optionally grouped list: items → filter → sort → group headers with collapse.
 * Pure logic, no Minecraft types.
 */
public final class ListModel<T> {
    public sealed interface Row<T> permits Group, Item {
    }

    /** A group header. {@code count} is the number of members that passed the filters (even when collapsed). */
    public record Group<T>(String id, int count, boolean collapsed) implements Row<T> {
    }

    public record Item<T>(T item) implements Row<T> {
    }

    private final Function<T, String> searchText;
    private List<T> items = List.of();
    private String query = "";
    private Predicate<T> filter = t -> true;
    private Comparator<T> sort;
    private Function<T, String> groupOf;
    private Comparator<String> groupOrder;
    private final Set<String> collapsed = new HashSet<>();

    private List<T> filtered = List.of();
    private List<Row<T>> rows = List.of();

    public ListModel(Function<T, String> searchText) {
        this.searchText = searchText;
    }

    public void setItems(List<T> items) {
        this.items = List.copyOf(items);
        refresh();
    }

    public void setQuery(String query) {
        this.query = query == null ? "" : query;
        refresh();
    }

    public void setFilter(Predicate<T> filter) {
        this.filter = filter == null ? t -> true : filter;
        refresh();
    }

    /** Null keeps the incoming order. */
    public void setSort(Comparator<T> sort) {
        this.sort = sort;
        refresh();
    }

    /**
     * Groups by id. {@code order} sorts the groups; null keeps the order in which each group first appears. Pass a
     * null {@code groupOf} to turn grouping off.
     */
    public void setGrouping(Function<T, String> groupOf, Comparator<String> order) {
        this.groupOf = groupOf;
        this.groupOrder = order;
        refresh();
    }

    public boolean isCollapsed(String groupId) {
        return collapsed.contains(groupId);
    }

    public void toggleCollapsed(String groupId) {
        if (!collapsed.remove(groupId)) collapsed.add(groupId);
        refresh();
    }

    public void setCollapsed(java.util.Collection<String> ids) {
        collapsed.clear();
        collapsed.addAll(ids);
        refresh();
    }

    public Set<String> collapsedGroups() {
        return Set.copyOf(collapsed);
    }

    /** Items that pass search and filter, sorted, ignoring collapsed groups. */
    public List<T> filteredItems() {
        return filtered;
    }

    public List<Row<T>> rows() {
        return rows;
    }

    /** Members of a group among the filtered items. */
    public List<T> groupMembers(String groupId) {
        if (groupOf == null) return filtered;
        return filtered.stream().filter(t -> groupOf.apply(t).equals(groupId)).toList();
    }

    private void refresh() {
        List<T> out = new ArrayList<>();
        for (T t : items) {
            if (filter.test(t) && Search.matches(query, searchText.apply(t))) out.add(t);
        }
        if (sort != null) out.sort(sort);
        filtered = out;

        List<Row<T>> r = new ArrayList<>();
        if (groupOf == null) {
            for (T t : out) r.add(new Item<>(t));
        } else {
            Map<String, List<T>> groups = new LinkedHashMap<>();
            for (T t : out) groups.computeIfAbsent(groupOf.apply(t), k -> new ArrayList<>()).add(t);
            List<String> ids = new ArrayList<>(groups.keySet());
            if (groupOrder != null) ids.sort(groupOrder);
            for (String id : ids) {
                List<T> members = groups.get(id);
                boolean isCollapsed = collapsed.contains(id);
                r.add(new Group<>(id, members.size(), isCollapsed));
                if (!isCollapsed) for (T t : members) r.add(new Item<>(t));
            }
        }
        rows = r;
    }
}
