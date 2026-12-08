package dev.lumenmc.ui.overlay;

import org.junit.jupiter.api.Test;

import java.lang.ref.WeakReference;

import static org.junit.jupiter.api.Assertions.*;

class ScreenMarksTest {
    @Test
    void reInitDropsStaleTyping() {
        ScreenMarks<Object> marks = new ScreenMarks<>();
        Object screen = new Object();
        Object overlay = new Object();
        marks.setTyping(screen, overlay, true);
        assertTrue(marks.typing(screen));
        marks.setTyping(screen, overlay, false); // the overlay attaches again after a resize
        assertFalse(marks.typing(screen));
        assertTrue(marks.marked(screen));
    }

    @Test
    void closedScreensAreNotKeptAlive() throws InterruptedException {
        ScreenMarks<Object> marks = new ScreenMarks<>();
        Object screen = new Object();
        marks.setTyping(screen, "overlay", true);
        WeakReference<Object> ref = new WeakReference<>(screen);
        screen = null;
        for (int i = 0; i < 50 && ref.get() != null; i++) {
            System.gc();
            Thread.sleep(10);
        }
        assertNull(ref.get());
    }
}
