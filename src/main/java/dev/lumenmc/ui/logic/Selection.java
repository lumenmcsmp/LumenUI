package dev.lumenmc.ui.logic;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Multi-select state with an on/off "select mode". Keys are usually ids. Pure logic. */
public final class Selection<K> {
    private final Set<K> keys = new LinkedHashSet<>();
    private boolean mode;

    public boolean mode() {
        return mode;
    }

    /** Turning the mode off also clears the selection. */
    public void setMode(boolean on) {
        mode = on;
        if (!on) keys.clear();
    }

    public boolean isSelected(K key) {
        return keys.contains(key);
    }

    public int count() {
        return keys.size();
    }

    public Set<K> keys() {
        return java.util.Collections.unmodifiableSet(new LinkedHashSet<>(keys));
    }

    public void set(K key, boolean selected) {
        if (selected) keys.add(key);
        else keys.remove(key);
    }

    public void toggle(K key) {
        if (!keys.remove(key)) keys.add(key);
    }

    public boolean allSelected(Collection<K> group) {
        return !group.isEmpty() && keys.containsAll(group);
    }

    /** Selects the whole group, or clears it when it is already fully selected. */
    public void toggleGroup(Collection<K> group) {
        if (allSelected(group)) keys.removeAll(group);
        else keys.addAll(group);
    }

    public void clear() {
        keys.clear();
    }

    /** Drops keys that no longer exist (deleted items). */
    public void retainOnly(Collection<K> existing) {
        keys.retainAll(existing);
    }
}
