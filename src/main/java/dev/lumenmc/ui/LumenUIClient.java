package dev.lumenmc.ui;

import net.fabricmc.api.ClientModInitializer;

/** Entrypoint of the LumenUI library. It only exposes the API; it registers nothing in game. */
public class LumenUIClient implements ClientModInitializer {
    public static final String MOD_ID = "lumenui";

    @Override
    public void onInitializeClient() {
        // Intentionally empty: the library is passive until a mod uses it.
    }
}
