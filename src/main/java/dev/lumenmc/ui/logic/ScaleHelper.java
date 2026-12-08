package dev.lumenmc.ui.logic;

import org.jetbrains.annotations.ApiStatus;
/** GUI scale math: which scales leave enough room for a layout. Pure. */
@ApiStatus.Experimental
public final class ScaleHelper {
    private ScaleHelper() {
    }

    /** Largest integer GUI scale (>= 1) where a window of {@code pxW x pxH} still gives at least minW x minH gui px. */
    public static int maxScaleFor(int pxW, int pxH, int minW, int minH) {
        if (minW <= 0 || minH <= 0) return Math.max(1, Math.min(pxW, pxH));
        return Math.max(1, Math.min(pxW / minW, pxH / minH));
    }

    public static boolean fits(int pxW, int pxH, int scale, int minW, int minH) {
        return scale >= 1 && pxW / scale >= minW && pxH / scale >= minH;
    }

    /** Scale that fills the window best for comfortable reading: about one scale step per 480 px of height, min 1. */
    public static int comfortable(int pxW, int pxH, int minW, int minH) {
        int target = Math.max(1, Math.round(pxH / 480f));
        return Math.min(target, maxScaleFor(pxW, pxH, minW, minH));
    }
}
