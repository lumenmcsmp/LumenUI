package dev.lumenmc.ui.logic;

import dev.lumenmc.ui.layout.Rect;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

/** Where the next button of a self-stacking column goes. Pure, no Minecraft classes. */
@ApiStatus.Experimental
public final class ButtonColumn {
    public static final int GAP = 2;

    private ButtonColumn() {
    }

    /**
     * The first free spot going down from ({@code x}, {@code top}) that touches none of {@code taken}. When the column is
     * full down to the screen's bottom edge, it continues in a new column further left. Always inside the screen.
     */
    public static int[] place(int x, int top, int w, int h, int screenW, int screenH, List<Rect> taken) {
        int startX = Math.max(0, Math.min(x, screenW - w));
        int startY = Math.max(0, Math.min(top, screenH - h));
        for (int cx = startX; cx >= 0; cx -= w + GAP) {
            int y = startY;
            while (y + h <= screenH) {
                Rect hit = overlapping(cx, y, w, h, taken);
                if (hit == null) return new int[]{cx, y};
                y = hit.y() + hit.h() + GAP;
            }
        }
        return new int[]{startX, startY};
    }

    private static Rect overlapping(int x, int y, int w, int h, List<Rect> taken) {
        for (Rect r : taken) {
            if (x < r.x() + r.w() && r.x() < x + w && y < r.y() + r.h() && r.y() < y + h) return r;
        }
        return null;
    }
}
