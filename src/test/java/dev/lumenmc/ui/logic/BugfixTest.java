package dev.lumenmc.ui.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

/** Regression tests for the 0.1.1 bug sweep. */
class BugfixTest {
    @Test
    void selectionKeepsInsertionOrder() {
        Selection<String> s = new Selection<>();
        for (String k : List.of("z", "a", "m", "b")) s.set(k, true);
        assertEquals(List.of("z", "a", "m", "b"), List.copyOf(s.keys()));
    }

    @Test
    void hexIgnoresDefaultLocale() {
        Locale old = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-SA-u-nu-arab"));
            assertEquals("#00FF7F", Hsv.formatHex(0x00FF7F));
        } finally {
            Locale.setDefault(old);
        }
    }
}
