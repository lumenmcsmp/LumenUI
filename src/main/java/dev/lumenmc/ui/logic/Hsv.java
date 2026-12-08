package dev.lumenmc.ui.logic;

import java.util.OptionalInt;

/** HSV/RGB conversion and hex parsing for the colour picker. Pure logic. Hue is 0..1 (not degrees). */
public final class Hsv {
    private Hsv() {
    }

    /** {h, s, v} each 0..1 for an RGB int (alpha ignored). */
    public static double[] fromRgb(int rgb) {
        double r = ((rgb >> 16) & 0xFF) / 255.0;
        double g = ((rgb >> 8) & 0xFF) / 255.0;
        double b = (rgb & 0xFF) / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double d = max - min;
        double h;
        if (d == 0) h = 0;
        else if (max == r) h = ((g - b) / d % 6 + 6) % 6 / 6;
        else if (max == g) h = ((b - r) / d + 2) / 6;
        else h = ((r - g) / d + 4) / 6;
        double s = max == 0 ? 0 : d / max;
        return new double[] {h, s, max};
    }

    /** Opaque-less RGB int (0xRRGGBB) for h, s, v in 0..1. Hue wraps. */
    public static int toRgb(double h, double s, double v) {
        double hh = ((h % 1) + 1) % 1 * 6;
        double ss = Math.max(0, Math.min(1, s));
        double vv = Math.max(0, Math.min(1, v));
        int sector = (int) Math.floor(hh);
        double f = hh - sector;
        double p = vv * (1 - ss);
        double q = vv * (1 - f * ss);
        double t = vv * (1 - (1 - f) * ss);
        double r, g, b;
        switch (sector % 6) {
            case 0 -> { r = vv; g = t; b = p; }
            case 1 -> { r = q; g = vv; b = p; }
            case 2 -> { r = p; g = vv; b = t; }
            case 3 -> { r = p; g = q; b = vv; }
            case 4 -> { r = t; g = p; b = vv; }
            default -> { r = vv; g = p; b = q; }
        }
        return (Math.round((float) (r * 255)) << 16) | (Math.round((float) (g * 255)) << 8) | Math.round((float) (b * 255));
    }

    /** Accepts "#RRGGBB", "RRGGBB", "#RGB" and "RGB". Empty when malformed. */
    public static OptionalInt parseHex(String text) {
        if (text == null) return OptionalInt.empty();
        String t = text.trim();
        if (t.startsWith("#")) t = t.substring(1);
        if (t.length() == 3) {
            t = "" + t.charAt(0) + t.charAt(0) + t.charAt(1) + t.charAt(1) + t.charAt(2) + t.charAt(2);
        }
        if (t.length() != 6) return OptionalInt.empty();
        for (int i = 0; i < 6; i++) {
            if (Character.digit(t.charAt(i), 16) < 0) return OptionalInt.empty();
        }
        return OptionalInt.of(Integer.parseInt(t, 16));
    }

    public static String formatHex(int rgb) {
        return String.format(java.util.Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }
}
