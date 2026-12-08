package dev.lumenmc.ui.layout;

import static org.junit.jupiter.api.Assertions.*;

import dev.lumenmc.ui.theme.Theme;
import java.util.List;
import org.junit.jupiter.api.Test;

class LayoutTest {
    private static final Theme T = Theme.DARK;

    @Test
    void rectBasics() {
        Rect r = new Rect(10, 20, 30, 40);
        assertEquals(40, r.right());
        assertEquals(60, r.bottom());
        assertTrue(r.contains(10, 20));
        assertFalse(r.contains(40, 20), "right edge is exclusive");
        assertTrue(r.intersects(new Rect(39, 59, 5, 5)));
        assertFalse(r.intersects(new Rect(40, 20, 5, 5)), "touching edges do not intersect");
        assertThrows(IllegalArgumentException.class, () -> new Rect(0, 0, -1, 0));
    }

    @Test
    void insetNeverGoesNegative() {
        Rect r = new Rect(0, 0, 10, 10).inset(Insets.all(8));
        assertEquals(0, r.w());
        assertEquals(0, r.h());
        assertEquals(new Rect(2, 2, 6, 6), new Rect(0, 0, 10, 10).inset(Insets.all(2)));
    }

    @Test
    void anchorPlacesAllNineCorners() {
        Rect c = new Rect(0, 0, 100, 60);
        assertEquals(new Rect(0, 0, 20, 10), Anchor.TOP_LEFT.place(c, 20, 10));
        assertEquals(new Rect(40, 0, 20, 10), Anchor.TOP.place(c, 20, 10));
        assertEquals(new Rect(80, 50, 20, 10), Anchor.BOTTOM_RIGHT.place(c, 20, 10));
        assertEquals(new Rect(40, 25, 20, 10), Anchor.CENTER.place(c, 20, 10));
    }

    @Test
    void anchorOffsetIsClampedInsideContainer() {
        Rect c = new Rect(0, 0, 100, 60);
        assertEquals(new Rect(80, 0, 20, 10), Anchor.TOP_LEFT.place(c, 20, 10, 500, -500));
        assertEquals(new Rect(5, 7, 20, 10), Anchor.TOP_LEFT.place(c, 20, 10, 5, 7));
    }

    @Test
    void anchorBiggerThanContainerPinsTopLeft() {
        Rect c = new Rect(10, 10, 50, 50);
        assertEquals(new Rect(10, 10, 80, 80), Anchor.CENTER.place(c, 80, 80));
    }

    @Test
    void columnStacksWithGapAndReportsRemaining() {
        Column col = new Column(new Rect(5, 10, 100, 100), 4);
        assertEquals(new Rect(5, 10, 100, 20), col.next(20));
        assertEquals(new Rect(5, 34, 100, 20), col.next(20));
        assertEquals(100 - 48, col.remaining());
        col.space(100);
        assertEquals(0, col.remaining());
    }

    @Test
    void columnCapacityCountsGaps() {
        assertEquals(4, Column.capacity(100, 22, 2));
        assertEquals(0, Column.capacity(10, 22, 2));
        assertEquals(0, Column.capacity(100, 0, 2));
    }

    @Test
    void rowSplitFillsWidthExactly() {
        List<Rect> cells = Row.split(new Rect(0, 0, 100, 20), 3, 4);
        assertEquals(3, cells.size());
        assertEquals(0, cells.get(0).x());
        assertEquals(100, cells.get(2).right());
        assertTrue(cells.get(0).right() + 4 <= cells.get(1).x());
        assertEquals(100, cells.stream().mapToInt(Rect::w).sum() + 2 * 4);
    }

    @Test
    void rowWeightedRespectsProportions() {
        List<Rect> cells = Row.weighted(new Rect(0, 0, 100, 20), 0, 1, 3);
        assertEquals(25, cells.get(0).w());
        assertEquals(75, cells.get(1).w());
        assertThrows(IllegalArgumentException.class, () -> Row.weighted(new Rect(0, 0, 10, 10), 0, 1, 0));
        assertTrue(Row.weighted(new Rect(0, 0, 10, 10), 0).isEmpty());
    }

    @Test
    void gridFixedWrapsAndAlwaysHasOneColumn() {
        assertEquals(3, Grid.columnsFor(100, 30, 4));
        assertEquals(1, Grid.columnsFor(10, 30, 4));
        List<Rect> cells = Grid.fixed(new Rect(0, 0, 100, 100), 4, 30, 20, 4);
        assertEquals(new Rect(0, 0, 30, 20), cells.get(0));
        assertEquals(new Rect(68, 0, 30, 20), cells.get(2));
        assertEquals(new Rect(0, 24, 30, 20), cells.get(3), "wraps to a second row");
    }

    @Test
    void gridFillCoversTheArea() {
        List<Rect> cells = Grid.fill(new Rect(0, 0, 100, 50), 2, 2, 4);
        assertEquals(4, cells.size());
        assertEquals(100, cells.get(1).right());
        assertEquals(50, cells.get(3).bottom());
        assertTrue(Grid.fill(new Rect(0, 0, 10, 10), 0, 2, 4).isEmpty());
    }

    @Test
    void uiLayoutShrinksOnSmallScreensAndStaysCentered() {
        UiLayout wide = new UiLayout(854, 480, T);
        assertEquals(T.maxContentWidth(), wide.width());
        assertEquals((854 - T.maxContentWidth()) / 2, wide.left());

        UiLayout small = new UiLayout(200, 150, T);
        assertEquals(200 - 2 * T.margin(), small.width());
        assertTrue(small.left() >= 0);
        assertTrue(small.rightX() + small.halfWidth() <= 200, "right column must fit on screen");
        assertTrue(small.left() + small.halfWidth() <= small.rightX(), "columns must not overlap");
    }

    @Test
    void uiLayoutNeverGoesBelowMinWidthOrAboveTheTop() {
        UiLayout tiny = new UiLayout(100, 60, T);
        assertEquals(T.minContentWidth(), tiny.width());
        assertEquals(0, tiny.left());
        assertEquals(6, tiny.top(500));
        assertEquals(28, new UiLayout(854, 480, T).top(10));
    }

    @Test
    void uiLayoutContentAndFooter() {
        UiLayout l = new UiLayout(854, 480, T);
        Rect content = l.content(30, 28);
        assertEquals(30, content.y());
        assertEquals(480 - 28, content.bottom());
        assertTrue(content.bottom() <= l.footerY(), "content stops above the footer button");
        assertEquals(0, new UiLayout(854, 40, T).content(30, 28).h(), "never negative");
    }

    @Test
    void rightAlignedPacksFromTheRightEdge() {
        List<Rect> cells = Row.rightAligned(new Rect(0, 5, 100, 20), 2, 20, 30);
        assertEquals(new Rect(80, 5, 20, 20), cells.get(0));
        assertEquals(new Rect(48, 5, 30, 20), cells.get(1));
        assertEquals(46, Row.freeRight(cells, new Rect(0, 5, 100, 20), 2));
        assertEquals(100, Row.freeRight(List.of(), new Rect(0, 5, 100, 20), 2));
    }
}
