package dev.lumenmc.ui.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Which other bindings already use the same key (pure, so it is unit tested without the game). */
public final class KeyConflicts {
    private KeyConflicts() {
    }

    /**
     * Names of the bindings, other than {@code self}, that are bound to {@code key}. {@code bindings} maps a binding's
     * name to its key's saved id; the unbound key ("key.keyboard.unknown", empty or null) never conflicts.
     */
    public static List<String> with(String self, String key, Map<String, String> bindings) {
        List<String> out = new ArrayList<>();
        if (isUnbound(key)) return out;
        for (Map.Entry<String, String> e : bindings.entrySet()) {
            if (!e.getKey().equals(self) && key.equals(e.getValue())) out.add(e.getKey());
        }
        return out;
    }

    public static boolean isUnbound(String key) {
        return key == null || key.isEmpty() || key.equals("key.keyboard.unknown");
    }
}
