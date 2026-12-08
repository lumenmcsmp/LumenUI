package dev.lumenmc.ui.logic;

import java.util.function.DoubleUnaryOperator;

/**
 * Maps a slider handle position (0..1) to a real value and back, snapping to a step. Pure logic, no Minecraft types.
 * Snapping counts from {@code min}, so {@code min + k * step} are the reachable values.
 */
public final class SliderMapping {
    private final double min;
    private final double max;
    private final double step;
    private final DoubleUnaryOperator toValue;
    private final DoubleUnaryOperator toPos;

    private SliderMapping(double min, double max, double step, DoubleUnaryOperator toValue, DoubleUnaryOperator toPos) {
        if (!(max > min)) throw new IllegalArgumentException("max must be greater than min");
        if (!(step > 0)) throw new IllegalArgumentException("step must be positive");
        this.min = min;
        this.max = max;
        this.step = step;
        this.toValue = toValue;
        this.toPos = toPos;
    }

    /** Left end = min, right end = max. */
    public static SliderMapping linear(double min, double max, double step) {
        return new SliderMapping(min, max, step, t -> min + t * (max - min), v -> (v - min) / (max - min));
    }

    /** Left end = max, right end = min (e.g. "hide closer than", where the right end means off). */
    public static SliderMapping inverted(double min, double max, double step) {
        return new SliderMapping(min, max, step, t -> max - t * (max - min), v -> (max - v) / (max - min));
    }

    /** {@code mid} sits at the middle of the slider: the left half covers min..mid, the right half mid..max. */
    public static SliderMapping centered(double min, double mid, double max, double step) {
        if (!(min < mid && mid < max)) throw new IllegalArgumentException("need min < mid < max");
        return new SliderMapping(min, max, step,
                t -> t < 0.5 ? min + t / 0.5 * (mid - min) : mid + (t - 0.5) / 0.5 * (max - mid),
                v -> v <= mid ? (v - min) / (mid - min) * 0.5 : 0.5 + (v - mid) / (max - mid) * 0.5);
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    /** Real value for a handle position, snapped to the step and clamped to [min, max]. */
    public double value(double pos) {
        double raw = toValue.applyAsDouble(Math.max(0, Math.min(1, pos)));
        return snap(raw);
    }

    /** Handle position (0..1) for a real value; out-of-range values clamp. */
    public double pos(double value) {
        return Math.max(0, Math.min(1, toPos.applyAsDouble(Math.max(min, Math.min(max, value)))));
    }

    public double snap(double raw) {
        double snapped = min + Math.round((raw - min) / step) * step;
        snapped = Math.max(min, Math.min(max, snapped));
        // Strip floating point noise such as 0.30000000000000004.
        return Math.round(snapped * 1e9) / 1e9;
    }
}
