package dev.lumenmc.ui.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ButtonPlacementTest {
    @Test
    void addsOffset() {
        assertArrayEquals(new int[]{110, 55}, ButtonPlacement.place(100, 50, 10, 5, 20, 20, 400, 300));
    }

    @Test
    void clampsToScreen() {
        assertArrayEquals(new int[]{0, 280}, ButtonPlacement.place(10, 270, -50, 40, 20, 20, 400, 300));
        assertArrayEquals(new int[]{380, 0}, ButtonPlacement.place(390, 5, 30, -30, 20, 20, 400, 300));
    }

    @Test
    void biggerThanScreenPinsToZero() {
        assertArrayEquals(new int[]{0, 0}, ButtonPlacement.place(5, 5, 5, 5, 500, 500, 100, 100));
    }

    @Test
    void offsetForIsInverseOfPlace() {
        int[] off = ButtonPlacement.offsetFor(150, 80, 100, 50, 20, 20, 400, 300);
        assertArrayEquals(new int[]{150, 80}, ButtonPlacement.place(100, 50, off[0], off[1], 20, 20, 400, 300));
    }
}
