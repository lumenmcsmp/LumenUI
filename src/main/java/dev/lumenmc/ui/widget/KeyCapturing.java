package dev.lumenmc.ui.widget;

/**
 * Implemented by widgets that need raw key presses while active (e.g. a keybind button waiting for a key). A
 * {@link dev.lumenmc.ui.screen.LumenScreen} gives them the key before handling ESC, so ESC can be bound or cancel the
 * capture instead of closing the screen.
 */
public interface KeyCapturing {
    boolean capturesKeys();
}
