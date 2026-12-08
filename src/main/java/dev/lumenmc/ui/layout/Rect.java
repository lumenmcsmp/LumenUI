package dev.lumenmc.ui.layout;

/** Integer rectangle: top-left corner plus size. */
public record Rect(int x, int y, int w, int h) {
    public Rect {
        if (w < 0 || h < 0) throw new IllegalArgumentException("negative size: " + w + "x" + h);
    }

    public int right() {
        return x + w;
    }

    public int bottom() {
        return y + h;
    }

    public int centerX() {
        return x + w / 2;
    }

    public int centerY() {
        return y + h / 2;
    }

    public boolean contains(double px, double py) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    public boolean intersects(Rect o) {
        return x < o.right() && o.x < right() && y < o.bottom() && o.y < bottom();
    }

    /** Shrinks by the insets. Never returns a negative size. */
    public Rect inset(Insets in) {
        int nw = Math.max(0, w - in.left() - in.right());
        int nh = Math.max(0, h - in.top() - in.bottom());
        return new Rect(x + in.left(), y + in.top(), nw, nh);
    }

    public Rect translate(int dx, int dy) {
        return new Rect(x + dx, y + dy, w, h);
    }
}
