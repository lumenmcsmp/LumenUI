package dev.lumenmc.ui.logic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ListLogicTest {
    @Test
    void paginatorSlicesAndClamps() {
        Paginator p = new Paginator();
        p.setPerPage(10);
        p.setTotal(25);
        assertEquals(3, p.pages());
        assertEquals(0, p.from());
        assertEquals(10, p.to());
        p.setPage(99);
        assertEquals(2, p.page());
        assertEquals(20, p.from());
        assertEquals(25, p.to());
        assertFalse(p.next());
        assertTrue(p.prev());
        assertEquals(1, p.page());
    }

    @Test
    void paginatorShrinksPageWhenDataShrinks() {
        Paginator p = new Paginator();
        p.setPerPage(5);
        p.setTotal(50);
        p.setPage(9);
        p.setTotal(7);
        assertEquals(1, p.page());
        p.setTotal(0);
        assertEquals(1, p.pages());
        assertEquals(0, p.page());
        assertEquals(0, p.to());
    }

    @Test
    void paginatorRevealsRowsAndHandlesBadPerPage() {
        Paginator p = new Paginator();
        p.setPerPage(0);
        assertEquals(1, p.perPage());
        p.setPerPage(4);
        p.setTotal(10);
        p.reveal(9);
        assertEquals(2, p.page());
        assertEquals(1, Paginator.pageCount(0, 5));
        assertEquals(1, Paginator.pageCount(5, 0));
        assertEquals(2, Paginator.pageCount(6, 5));
    }

    @Test
    void selectionToggleGroupAndModeReset() {
        Selection<String> s = new Selection<>();
        s.setMode(true);
        s.toggle("a");
        assertTrue(s.isSelected("a"));
        s.toggleGroup(List.of("a", "b", "c"));
        assertEquals(3, s.count(), "partially selected group selects all");
        s.toggleGroup(List.of("a", "b", "c"));
        assertEquals(0, s.count(), "fully selected group clears");
        assertFalse(s.allSelected(List.of()), "empty group is never fully selected");
        s.set("x", true);
        s.set("y", true);
        s.retainOnly(List.of("y"));
        assertEquals(1, s.count());
        s.setMode(false);
        assertEquals(0, s.count(), "leaving select mode clears");
    }

    private record P(String name, String folder, int n) {
    }

    private static ListModel<P> model() {
        ListModel<P> m = new ListModel<>(P::name);
        m.setItems(List.of(new P("Base", "Home", 3), new P("Mine", "Home", 1), new P("Fort", "Nether", 2),
                new P("Portal", "", 5)));
        return m;
    }

    @Test
    void listModelFiltersSearchesAndSorts() {
        ListModel<P> m = model();
        assertEquals(4, m.filteredItems().size());
        m.setQuery("ba");
        assertEquals(List.of("Base"), m.filteredItems().stream().map(P::name).toList());
        m.setQuery("");
        m.setFilter(p -> p.n() >= 2);
        m.setSort(Comparator.comparingInt(P::n).reversed());
        assertEquals(List.of("Portal", "Base", "Fort"), m.filteredItems().stream().map(P::name).toList());
    }

    @Test
    void listModelGroupsAndCollapses() {
        ListModel<P> m = model();
        m.setGrouping(P::folder, Comparator.naturalOrder());
        List<ListModel.Row<P>> rows = m.rows();
        assertEquals(4 + 3, rows.size());
        assertEquals(new ListModel.Group<P>("", 1, false), rows.get(0), "no-folder group sorts first");
        m.toggleCollapsed("Home");
        assertEquals(4 + 3 - 2, m.rows().size());
        ListModel.Group<P> home = (ListModel.Group<P>) m.rows().stream()
                .filter(r -> r instanceof ListModel.Group<P> g && g.id().equals("Home")).findFirst().orElseThrow();
        assertTrue(home.collapsed());
        assertEquals(2, home.count(), "count includes hidden members");
        assertEquals(2, m.groupMembers("Home").size());
    }

    @Test
    void listModelGroupCountsFollowSearchAndEmptyGroupsVanish() {
        ListModel<P> m = model();
        m.setGrouping(P::folder, null);
        m.setQuery("fort");
        assertEquals(2, m.rows().size());
        m.setGrouping(null, null);
        assertEquals(1, m.rows().size());
    }

    @Test
    void treeShowsChildrenOnlyUnderExpandedParents() {
        TreeModel<String> t = new TreeModel<>();
        TreeModel.Node<String> leaf = new TreeModel.Node<>("leaf", "Leaf");
        TreeModel.Node<String> mid = new TreeModel.Node<>("mid", "Mid", List.of(leaf));
        TreeModel.Node<String> root = new TreeModel.Node<>("root", "Root", List.of(mid));
        t.setRoots(List.of(root, new TreeModel.Node<>("solo", "Solo")));
        assertEquals(2, t.rows().size());
        t.toggle("root");
        assertEquals(3, t.rows().size());
        assertEquals(1, t.rows().get(1).depth());
        assertTrue(t.rows().get(1).hasChildren());
        t.expandAll();
        assertEquals(4, t.rows().size());
        assertEquals(2, t.rows().get(2).depth());
        t.collapseAll();
        assertEquals(2, t.rows().size());
        t.setExpanded("leaf", true);
        assertFalse(t.rows().get(0).expanded() && t.rows().size() > 3, "leaves never expand");
    }

    @Test
    void tableSortsByColumnAndFlipsOnSecondClick() {
        TableModel<P> t = new TableModel<>(Map.of("name", Comparator.comparing(P::name), "n", Comparator.comparingInt(P::n)));
        List<P> items = List.of(new P("b", "", 2), new P("a", "", 3), new P("c", "", 1));
        assertEquals(items, t.sorted(items), "unsorted keeps order");
        assertTrue(t.clickHeader("name"));
        assertEquals(List.of("a", "b", "c"), t.sorted(items).stream().map(P::name).toList());
        t.clickHeader("name");
        assertEquals(List.of("c", "b", "a"), t.sorted(items).stream().map(P::name).toList());
        t.clickHeader("n");
        assertTrue(t.ascending(), "new column starts ascending");
        assertEquals("c", t.sorted(items).get(0).name());
        assertFalse(t.clickHeader("missing"));
        assertEquals("n", t.sortId());
    }
}
