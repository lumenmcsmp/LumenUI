package dev.lumenmc.ui.overlay;

import dev.lumenmc.ui.logic.ButtonPrefs;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads and saves the user's button choices ({@code config/lumenui-buttons.txt}; migrated once from {@code leivurui-buttons.txt}). */
@ApiStatus.Internal
public final class ButtonStore {
    private static final Logger LOG = LoggerFactory.getLogger("lumenui");
    private static ButtonPrefs prefs;
    private static boolean writable = true;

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
            Path f = file();
            Loaded loaded = load(f);
            prefs = loaded.prefs();
            writable = loaded.writable();
        }
        return prefs;
    }

    /** {@code writable} is false when the file could not be understood and could not be backed up either. */
    record Loaded(ButtonPrefs prefs, boolean writable) {
    }

    /** Reads the file. Anything that saving would lose is copied to {@code <name>.broken} first. */
    static Loaded load(Path file) {
        if (!Files.exists(file)) return new Loaded(new ButtonPrefs(), true);
        ButtonPrefs parsed = new ButtonPrefs();
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            parsed = ButtonPrefs.parse(text);
            if (!ButtonPrefs.hasBadLines(text)) return new Loaded(parsed, true);
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not read {}", file.getFileName(), e);
        }
        try {
            Path backup = file.resolveSibling(file.getFileName() + ".broken");
            for (int n = 1; Files.exists(backup); n++) backup = file.resolveSibling(file.getFileName() + ".broken" + n);
            Files.copy(file, backup);
            LOG.warn("{} has lines that cannot be read; the original was saved as {}", file.getFileName(), backup.getFileName());
            return new Loaded(parsed, true);
        } catch (IOException | RuntimeException e) {
            LOG.warn("{} cannot be read or backed up; it will not be overwritten", file.getFileName(), e);
            return new Loaded(parsed, false);
        }
    }

    public static synchronized void save() {
        ButtonPrefs current = prefs();
        if (!writable) return;
        try {
            Files.writeString(file(), current.serialize(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            // a read-only config dir must not crash the game; the choice just lasts this session
            LOG.warn("Could not save {}", FILE, e);
        }
    }
}
