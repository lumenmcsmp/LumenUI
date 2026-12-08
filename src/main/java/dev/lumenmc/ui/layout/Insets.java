package dev.lumenmc.ui.layout;

/** Padding on each side. */
public record Insets(int top, int right, int bottom, int left) {
    public static final Insets NONE = new Insets(0, 0, 0, 0);

    public static Insets all(int v) {
        return new Insets(v, v, v, v);
    }

    public static Insets symmetric(int vertical, int horizontal) {
        return new Insets(vertical, horizontal, vertical, horizontal);
    }
}
