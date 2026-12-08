package dev.lumenmc.ui.theme;

/** ARGB colour helpers (0xAARRGGBB). Pure, no Minecraft types. */
public final class Colors {
    private Colors() {
    }

    public static int alpha(int argb) {
        return argb >>> 24;
    }

    public static int red(int argb) {
        return (argb >> 16) & 0xFF;
    }

    public static int green(int argb) {
        return (argb >> 8) & 0xFF;
    }

    public static int blue(int argb) {
        return argb & 0xFF;
    }

    public static int argb(int a, int r, int g, int b) {
        return (clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    /** Same colour with a new alpha (0-255). */
    public static int withAlpha(int argb, int alpha) {
        return (clamp(alpha) << 24) | (argb & 0x00FFFFFF);
    }

    /** Forces full opacity, useful for stored RGB values like waypoint colours. */
    public static int opaque(int rgb) {
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    /** Linear blend: t=0 gives {@code a}, t=1 gives {@code b}. All four channels are blended. */
    public static int mix(int a, int b, double t) {
        double u = Math.max(0, Math.min(1, t));
        return argb(
                (int) Math.round(alpha(a) + (alpha(b) - alpha(a)) * u),
                (int) Math.round(red(a) + (red(b) - red(a)) * u),
                (int) Math.round(green(a) + (green(b) - green(a)) * u),
                (int) Math.round(blue(a) + (blue(b) - blue(a)) * u));
    }

    public static int lighten(int argb, double amount) {
        return mix(argb, withAlpha(0xFFFFFFFF, alpha(argb)), amount);
    }

    public static int darken(int argb, double amount) {
        return mix(argb, withAlpha(0xFF000000, alpha(argb)), amount);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
