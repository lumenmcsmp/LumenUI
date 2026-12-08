package dev.lumenmc.ui.logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ScrollerTest {
    private static Scroller scroller(int viewport, int content) {
        Scroller s = new Scroller();
        s.setViewport(viewport);
        s.setContent(content);
        return s;
    }

    @Test
    void offsetClampsToContent() {
        Scroller s = scroller(100, 350);
        assertEquals(250, s.max());
        s.scrollBy(1000);
        assertEquals(250, s.offset());
        s.scrollBy(-1000);
        assertEquals(0, s.offset());
    }

    @Test
    void shrinkingContentPullsOffsetBack() {
        Scroller s = scroller(100, 350);
        s.scrollTo(250);
        s.setContent(150);
        assertEquals(50, s.offset());
        s.setContent(50);
        assertEquals(0, s.offset());
        assertFalse(s.needsBar());
    }

    @Test
    void ensureVisibleScrollsMinimally() {
        Scroller s = scroller(100, 500);
        s.ensureVisible(150, 20);
        assertEquals(70, s.offset());
        s.ensureVisible(80, 10);
        assertEquals(70, s.offset(), "already inside the window");
        s.ensureVisible(10, 20);
        assertEquals(10, s.offset());
    }

    @Test
    void thumbSizeAndPositionTrackTheOffset() {
        Scroller s = scroller(100, 400);
        assertEquals(25, s.thumbHeight(100));
        assertEquals(0, s.thumbY(100));
        s.scrollTo(s.max());
        assertEquals(75, s.thumbY(100));
        assertEquals(12, scroller(100, 100000).thumbHeight(100), "never thinner than the minimum");
        assertEquals(100, scroller(100, 50).thumbHeight(100));
    }

    @Test
    void draggingTheThumbMapsBackToOffset() {
        Scroller s = scroller(100, 400);
        assertEquals(0, s.offsetForThumb(100, -20));
        assertEquals(300, s.offsetForThumb(100, 500));
        assertEquals(148, s.offsetForThumb(100, 37), "37 / 75 of the way down is 148 of 300");
        s.scrollTo(s.offsetForThumb(100, 75));
        assertEquals(75, s.thumbY(100), 1.0);
    }
}
