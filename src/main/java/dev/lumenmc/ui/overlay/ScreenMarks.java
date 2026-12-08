package dev.lumenmc.ui.overlay;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Per-screen marks. The values never point back at the screen (that would keep every closed screen alive), and a screen
 * that is initialized again replaces its owners' state instead of piling up on it.
 */
final class ScreenMarks<K> {
    private final Map<K, Set<Object>> typing = new WeakHashMap<>();

    synchronized void mark(K screen) {
        typing.computeIfAbsent(screen, s -> new HashSet<>());
    }

    /** {@code owner} must be stable across re-inits and must not reference the screen. */
    synchronized void setTyping(K screen, Object owner, boolean on) {
        Set<Object> owners = typing.computeIfAbsent(screen, s -> new HashSet<>());
        if (on) owners.add(owner);
        else owners.remove(owner);
    }

    synchronized boolean marked(K screen) {
        return typing.containsKey(screen);
    }

    synchronized boolean typing(K screen) {
        Set<Object> owners = typing.get(screen);
        return owners != null && !owners.isEmpty();
    }

    synchronized int size() {
        return typing.size();
    }
}
