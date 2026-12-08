package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * What the user chose for each button that a mod adds to a vanilla GUI: shown or hidden, and how far it was dragged
 * from its default spot. Pure (no Minecraft classes); the text form is one line per button: {@code id TAB shown TAB dx TAB dy}.
 */
@ApiStatus.Experimental
public final class ButtonPrefs {
    /** Offset and visibility of one button. A button nobody touched has no entry and counts as shown at (0, 0). */
    public record Entry(boolean enabled, int dx, int dy) {
        static final Entry DEFAULT = new Entry(true, 0, 0);

        boolean isDefault() {
            return enabled && dx == 0 && dy == 0;
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    public boolean isEnabled(String id) {
        return get(id).enabled();
    }

    public int dx(String id) {
        return get(id).dx();
    }

    public int dy(String id) {
        return get(id).dy();
    }

    public void setEnabled(String id, boolean enabled) {
        Entry e = get(id);
        put(id, new Entry(enabled, e.dx(), e.dy()));
    }

    /** Sets the absolute offset from the default position. */
    public void setOffset(String id, int dx, int dy) {
        put(id, new Entry(get(id).enabled(), dx, dy));
    }

    /** Puts the button back at its default spot; visibility is kept. */
    public void resetPosition(String id) {
        setOffset(id, 0, 0);
    }

    public void resetAll() {
        entries.clear();
    }

    /** Ids with a saved choice, so a hidden button can still be listed (and turned back on). */
    public Set<String> savedIds() {
        return Set.copyOf(entries.keySet());
    }

    private Entry get(String id) {
        return entries.getOrDefault(id, Entry.DEFAULT);
    }

    private void put(String id, Entry e) {
        if (e.isDefault()) entries.remove(id);
        else entries.put(id, e);
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Entry> m : entries.entrySet()) {
            Entry e = m.getValue();
            sb.append(m.getKey()).append('\t').append(e.enabled()).append('\t').append(e.dx()).append('\t').append(e.dy()).append('\n');
        }
        return sb.toString();
    }

    /** Reads {@link #serialize()} output. Bad lines are skipped, so a hand-edited file cannot break the game. */
    public static ButtonPrefs parse(String text) {
        ButtonPrefs p = new ButtonPrefs();
        for (String line : text.split("\n")) {
            Map.Entry<String, Entry> e = parseLine(line);
            if (e != null) p.put(e.getKey(), e.getValue());
        }
        return p;
    }

    /** True when {@link #parse} would drop something the user wrote. */
    public static boolean hasBadLines(String text) {
        for (String line : text.split("\n")) {
            if (!line.isBlank() && parseLine(line) == null) return true;
        }
        return false;
    }

    private static Map.Entry<String, Entry> parseLine(String line) {
        String[] f = line.split("\t");
        if (f.length != 4 || f[0].isBlank()) return null;
        boolean enabled = f[1].trim().equalsIgnoreCase("true");
        if (!enabled && !f[1].trim().equalsIgnoreCase("false")) return null;
        try {
            return Map.entry(f[0], new Entry(enabled, Integer.parseInt(f[2].trim()), Integer.parseInt(f[3].trim())));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
