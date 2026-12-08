package dev.lumenmc.ui.logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A tree with expand/collapse state, flattened into the visible rows. Pure logic. */
public final class TreeModel<T> {
    public record Node<T>(String id, T data, List<Node<T>> children) {
        public Node(String id, T data) {
            this(id, data, List.of());
        }

        public boolean isLeaf() {
            return children.isEmpty();
        }
    }

    public record Row<T>(Node<T> node, int depth, boolean expanded) {
        public boolean hasChildren() {
            return !node.isLeaf();
        }
    }

    private List<Node<T>> roots = List.of();
    private final Set<String> expanded = new HashSet<>();

    public void setRoots(List<Node<T>> roots) {
        this.roots = List.copyOf(roots);
    }

    public boolean isExpanded(String id) {
        return expanded.contains(id);
    }

    public void toggle(String id) {
        if (!expanded.remove(id)) expanded.add(id);
    }

    public void setExpanded(String id, boolean on) {
        if (on) expanded.add(id);
        else expanded.remove(id);
    }

    public void expandAll() {
        collect(roots, true);
    }

    public void collapseAll() {
        expanded.clear();
    }

    private void collect(List<Node<T>> nodes, boolean on) {
        for (Node<T> n : nodes) {
            if (!n.isLeaf()) {
                if (on) expanded.add(n.id());
                collect(n.children(), on);
            }
        }
    }

    /** Visible rows in display order: children only appear under expanded parents. */
    public List<Row<T>> rows() {
        List<Row<T>> out = new ArrayList<>();
        walk(roots, 0, out);
        return out;
    }

    private void walk(List<Node<T>> nodes, int depth, List<Row<T>> out) {
        for (Node<T> n : nodes) {
            boolean open = !n.isLeaf() && expanded.contains(n.id());
            out.add(new Row<>(n, depth, open));
            if (open) walk(n.children(), depth + 1, out);
        }
    }
}
