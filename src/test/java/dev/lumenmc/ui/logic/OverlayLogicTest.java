package dev.lumenmc.ui.logic;

import static org.junit.jupiter.api.Assertions.*;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Side;
import dev.lumenmc.ui.logic.OverlayGeometry.Placement;
import org.junit.jupiter.api.Test;

class OverlayLogicTest {
    // vanilla inventory at GUI scale 2 on a 854x480 window -> 427x240 gui px, window 176x166 centered
    private static final Rect INV = new Rect(125, 37, 176, 166);

    @Test
    void leftSideSitsBesideTheWindowWithTheGap() {
        Placement p = OverlayGeometry.place(INV, 427, 240, Side.LEFT, 100, 80, 4, 0);
        assertEquals(new Rect(21, 37, 100, 80), p.rect());
        assertEquals(Side.LEFT, p.side());
        assertFalse(p.overlapsWindow());
    }

    @Test
    void flipsToTheOppositeSideWhenThereIsNoRoom() {
        Rect wide = new Rect(20, 37, 176, 166); // recipe book pushed the window left
        Placement p = OverlayGeometry.place(wide, 427, 240, Side.LEFT, 100, 80, 4, 0);
        assertEquals(Side.RIGHT, p.side());
        assertEquals(200, p.rect().x());
        assertFalse(p.overlapsWindow());
    }

    @Test
    void topAndBottomFollowTheWindowHorizontally() {
        Placement top = OverlayGeometry.place(INV, 427, 240, Side.TOP, 100, 20, 2, 10);
        assertEquals(new Rect(135, 15, 100, 20), top.rect());
        Placement bottom = OverlayGeometry.place(INV, 427, 240, Side.BOTTOM, 100, 20, 2, 0);
        assertEquals(new Rect(125, 205, 100, 20), bottom.rect());
    }

    @Test
    void crossAxisStaysOnScreen() {
        Placement p = OverlayGeometry.place(INV, 427, 240, Side.RIGHT, 100, 80, 4, 500);
        assertEquals(240 - 80, p.rect().y());
        Placement q = OverlayGeometry.place(INV, 427, 240, Side.RIGHT, 100, 80, 4, -500);
        assertEquals(0, q.rect().y());
    }

    @Test
    void overlapsOnlyWhenNeitherSideFits() {
        Rect full = new Rect(0, 0, 300, 200);
        Placement p = OverlayGeometry.place(full, 300, 200, Side.RIGHT, 100, 80, 4, 0);
        assertTrue(p.overlapsWindow());
        assertTrue(p.rect().x() >= 0 && p.rect().right() <= 300);
        assertTrue(p.rect().y() >= 0 && p.rect().bottom() <= 200);
    }

    @Test
    void panelBiggerThanScreenPinsToOrigin() {
        Placement p = OverlayGeometry.place(INV, 100, 50, Side.LEFT, 200, 90, 4, 0);
        assertEquals(0, p.rect().x());
        assertEquals(0, p.rect().y());
    }

    @Test
    void placementNeverLeavesTheScreenAtAnyScale() {
        for (int scale = 1; scale <= 6; scale++) {
            int sw = 1920 / scale, sh = 1080 / scale;
            Rect win = new Rect((sw - 176) / 2, (sh - 166) / 2, 176, 166);
            for (Side side : Side.values()) {
                Rect r = OverlayGeometry.place(win, sw, sh, side, 120, 70, 4, 0).rect();
                assertTrue(r.x() >= 0 && r.y() >= 0 && r.right() <= sw && r.bottom() <= sh, side + " @" + scale);
            }
        }
    }

    @Test
    void gridCellHitTestingSkipsGaps() {
        SlotGridModel m = new SlotGridModel(9, 4, 2);
        Rect area = new Rect(10, 20, 0, 0);
        assertEquals(0, m.cellAt(area, 16, 2, 10, 20));
        assertEquals(0, m.cellAt(area, 16, 2, 25, 35));
        assertEquals(-1, m.cellAt(area, 16, 2, 26, 30), "gap between columns");
        assertEquals(1, m.cellAt(area, 16, 2, 28, 20));
        assertEquals(9, m.cellAt(area, 16, 2, 10, 38));
        assertEquals(-1, m.cellAt(area, 16, 2, 9, 20));
        assertEquals(-1, m.cellAt(area, 16, 2, 10 + 9 * 18, 20), "past the last column");
        assertEquals(-1, m.cellAt(area, 16, 2, 10, 20 + 4 * 18), "past the last row");
    }

    @Test
    void boundsAndCellRectAgree() {
        SlotGridModel m = new SlotGridModel(9, 4, 2);
        Rect b = m.bounds(5, 6, 16, 2);
        assertEquals(9 * 16 + 8 * 2, b.w());
        assertEquals(4 * 16 + 3 * 2, b.h());
        Rect last = m.cellRect(b, 16, 2, m.size() - 1);
        assertEquals(b.right(), last.right());
        assertEquals(b.bottom(), last.bottom());
    }

    @Test
    void clickAdvancesAndDragPaintsTheSameValue() {
        SlotGridModel m = new SlotGridModel(4, 1, 2);
        assertTrue(m.beginPaint(0));
        assertTrue(m.dragTo(1));
        assertTrue(m.dragTo(2));
        assertFalse(m.dragTo(2), "already painted");
        m.endPaint();
        assertEquals(java.util.List.of(0, 1, 2), m.indicesWith(1));
        assertFalse(m.dragTo(3), "no stroke after release");

        m.beginPaint(1); // turns an on cell off, so the drag erases
        m.dragTo(2);
        m.dragTo(3);
        m.endPaint();
        assertEquals(java.util.List.of(0), m.indicesWith(1));
    }

    @Test
    void disabledCellsAreNeverPainted() {
        SlotGridModel m = new SlotGridModel(3, 1, 2);
        m.setDisabled(1, true);
        assertFalse(m.beginPaint(1));
        assertFalse(m.painting());
        m.beginPaint(0);
        assertFalse(m.dragTo(1));
        assertTrue(m.dragTo(2));
        assertEquals(0, m.get(1));
    }

    @Test
    void multiStateCyclesAndRejectsBadStates() {
        SlotGridModel m = new SlotGridModel(2, 1, 3);
        m.beginPaint(0);
        m.endPaint();
        m.beginPaint(0);
        m.endPaint();
        assertEquals(2, m.get(0));
        m.beginPaint(0);
        m.endPaint();
        assertEquals(0, m.get(0));
        assertThrows(IllegalArgumentException.class, () -> m.set(0, 3));
        assertEquals(-1, m.index(2, 0));
        assertFalse(m.beginPaint(-1), "outside cell is ignored");
    }
}
