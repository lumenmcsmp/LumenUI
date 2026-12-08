package dev.lumenmc.ui.overlay;

import dev.lumenmc.ui.logic.ButtonPrefs;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.ApiStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads and saves the user's button choices ({@code config/lumenui-buttons.txt}; migrated once from {@code leivurui-buttons.txt}). */
@ApiStatus.Internal
public final class ButtonStore {
    private static ButtonPrefs prefs;

    private ButtonStore() {
    }

    static final String FILE = "lumenui-buttons.txt";
    static final String LEGACY_FILE = "leivurui-buttons.txt";

    private static Path file() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        migrateLegacy(dir);
        return dir.resolve(FILE);
    }

    /**
     * One-time migration from the LeivurUI name: if {@code leivurui-buttons.txt} exists and {@code lumenui-buttons.txt}
     * does not, copies it over. The old file is left untouched. Returns true when a copy was made.
     */
    static boolean migrateLegacy(Path configDir) {
        try {
            Path old = configDir.resolve(LEGACY_FILE);
            Path now = configDir.resolve(FILE);
            if (Files.exists(old) && !Files.exists(now)) {
                Files.copy(old, now);
                return true;
            }
        } catch (IOException | RuntimeException ignored) {
            // a failed migration just means starting from defaults
        }
        return false;
    }

    public static synchronized ButtonPrefs prefs() {
        if (prefs == null) {
            try {
                Path f = file();
                prefs = Files.exists(f) ? ButtonPrefs.parse(Files.readString(f, StandardCharsets.UTF_8)) : new ButtonPrefs();
            } catch (IOException | RuntimeException e) {
                prefs = new ButtonPrefs();
            }
        }
        return prefs;
    }

    public static synchronized void save() {
        try {
            Files.writeString(file(), prefs().serialize(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // a read-only config dir must not crash the game; the choice just lasts this session
        }
    }
}
