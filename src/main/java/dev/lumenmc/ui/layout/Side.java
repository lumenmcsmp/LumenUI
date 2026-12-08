package dev.lumenmc.ui.layout;

/** Which edge of a window something is attached to. */
public enum Side {
    LEFT, RIGHT, TOP, BOTTOM;

    public Side opposite() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case TOP -> BOTTOM;
            case BOTTOM -> TOP;
        };
    }

    public boolean horizontal() {
        return this == LEFT || this == RIGHT;
    }
}
