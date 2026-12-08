package dev.lumenmc.ui.logic;

import java.util.Locale;

/** Search-box matching shared by every list: case-insensitive, every space-separated word must appear. */
public final class Search {
    private Search() {
    }

    public static boolean matches(String query, String text) {
        if (query == null || query.isBlank()) return true;
        if (text == null) return false;
        String hay = text.toLowerCase(Locale.ROOT);
        for (String word : query.toLowerCase(Locale.ROOT).trim().split("\\s+")) {
            if (!hay.contains(word)) return false;
        }
        return true;
    }
}
