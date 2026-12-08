package dev.lumenmc.ui.layout;

import java.util.ArrayList;
import java.util.List;

/** Grid cells in row-major order. */
public final class Grid {
    private Grid() {
    }

    /** Fixed-size cells, as many columns as fit the width (at least one). */
    public static int columnsFor(int areaWidth, int cellW, int gap) {
        if (cellW <= 0) return 1;
        return Math.max(1, (areaWidth + gap) / (cellW + gap));
    }

    /** {@code count} cells of {@code cellW x cellH}, wrapping to the area's width. */
    public static List<Rect> fixed(Rect area, int count, int cellW, int cellH, int gap) {
        int cols = columnsFor(area.w(), cellW, gap);
        List<Rect> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int c = i % cols;
            int r = i / cols;
            out.add(new Rect(area.x() + c * (cellW + gap), area.y() + r * (cellH + gap), cellW, cellH));
        }
        return out;
    }

    /** {@code cols x rows} cells that exactly fill the area. */
    public static List<Rect> fill(Rect area, int cols, int rows, int gap) {
        List<Rect> out = new ArrayList<>(cols * rows);
        if (cols <= 0 || rows <= 0) return out;
        List<Rect> rowRects = new ArrayList<>(rows);
        int usableH = Math.max(0, area.h() - gap * (rows - 1));
        int y = area.y();
        int usedH = 0;
        for (int r = 0; r < rows; r++) {
            int h = r == rows - 1 ? usableH - usedH : usableH / rows;
            rowRects.add(new Rect(area.x(), y, area.w(), h));
            usedH += h;
            y += h + gap;
        }
        for (Rect row : rowRects) out.addAll(Row.split(row, cols, gap));
        return out;
    }
}
