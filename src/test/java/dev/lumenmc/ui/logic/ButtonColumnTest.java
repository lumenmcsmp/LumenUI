package dev.lumenmc.ui.logic;

import dev.lumenmc.ui.layout.Rect;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ButtonColumnTest {
    /** Inventory screen 176x166 at (152, 67): organize and owner stack; backpack open/wear sit at fixed +22/+44. */
    @Test
    void stacksAroundButtonsThatUseFixedSpots() {
        int left = 152, top = 67, x = left - 22;
        List<Rect> taken = new ArrayList<>(List.of(new Rect(x, top + 22, 20, 20), new Rect(x, top + 44, 20, 20)));
        // the three stash buttons at the bottom
        for (int i = 0; i < 3; i++) taken.add(new Rect(x, top + 166 - 20 - i * 22, 20, 20));
        int[] organize = put(x, top, taken);
        int[] owner = put(x, top, taken);
        assertArrayEquals(new int[]{x, top}, organize);
        assertArrayEquals(new int[]{x, top + 66}, owner);
        for (int i = 0; i < taken.size(); i++) {
            for (int j = i + 1; j < taken.size(); j++) assertFalse(overlap(taken.get(i), taken.get(j)), i + " " + j);
        }
    }

    @Test
    void fullColumnContinuesToTheLeft() {
        List<Rect> taken = new ArrayList<>(List.of(new Rect(100, 0, 20, 100)));
        assertArrayEquals(new int[]{78, 10}, ButtonColumn.place(100, 10, 20, 20, 200, 100, taken));
    }

    private static int[] put(int x, int top, List<Rect> taken) {
        int[] p = ButtonColumn.place(x, top, 20, 20, 480, 300, taken);
        taken.add(new Rect(p[0], p[1], 20, 20));
        return p;
    }

    private static boolean overlap(Rect a, Rect b) {
        return a.x() < b.x() + b.w() && b.x() < a.x() + a.w() && a.y() < b.y() + b.h() && b.y() < a.y() + a.h();
    }
}
