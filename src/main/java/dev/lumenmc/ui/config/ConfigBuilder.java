package dev.lumenmc.ui.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.logic.SliderMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Declarative builder for a {@link ConfigScreen}. Every option is bound to a getter and a setter on the mod's own
 * config, plus its default (used by the reset buttons).
 *
 * <pre>{@code
 * Screen screen = ConfigBuilder.create("My Mod options")
 *     .onSave(MyConfig::save)
 *     .section("Display")
 *     .toggle("Show beam", () -> c.beam, v -> c.beam = v, true).tooltip("Draws a beam in the world")
 *     .slider("Text size", SliderMapping.centered(0.1, 1, 4, 0.05), () -> c.size, v -> c.size = v, 1.0, v -> Component.literal(v + "x"))
 *     .build(parent);
 * }</pre>
 */
public final class ConfigBuilder {
    private final Component title;
    private final List<Entries.Base> entries = new ArrayList<>();
    private String section = "";
    private Runnable onSave = () -> { };

    private ConfigBuilder(Component title) {
        this.title = title;
    }

    public static ConfigBuilder create(Component title) {
        return new ConfigBuilder(title);
    }

    public static ConfigBuilder create(String title) {
        return new ConfigBuilder(Component.literal(title));
    }

    /** Runs when the screen is left (Done or ESC). Save the config file here. */
    public ConfigBuilder onSave(Runnable onSave) {
        this.onSave = onSave;
        return this;
    }

    /** Starts a new section; the following options are listed under this header. */
    public ConfigBuilder section(String name) {
        this.section = name;
        return this;
    }

    /** Sets the tooltip of the option added last. */
    public ConfigBuilder tooltip(Component tooltip) {
        if (!entries.isEmpty()) entries.get(entries.size() - 1).tooltip = tooltip;
        return this;
    }

    public ConfigBuilder tooltip(String tooltip) {
        return tooltip(Component.literal(tooltip));
    }

    private ConfigBuilder add(Entries.Base entry) {
        entry.section = section;
        entries.add(entry);
        return this;
    }

    public ConfigBuilder toggle(Component label, BooleanSupplier get, Consumer<Boolean> set, boolean def) {
        return add(new Entries.Toggle(label, get, set, def));
    }

    public ConfigBuilder toggle(String label, BooleanSupplier get, Consumer<Boolean> set, boolean def) {
        return toggle(Component.literal(label), get, set, def);
    }

    public ConfigBuilder slider(Component label, SliderMapping mapping, DoubleSupplier get, DoubleConsumer set,
                                double def, DoubleFunction<Component> format) {
        return add(new Entries.SliderEntry(label, mapping, get, set, def, format));
    }

    public ConfigBuilder slider(String label, SliderMapping mapping, DoubleSupplier get, DoubleConsumer set,
                                double def, DoubleFunction<Component> format) {
        return slider(Component.literal(label), mapping, get, set, def, format);
    }

    /** Click-to-cycle button over {@code values} (shift-click goes back). Good for up to ~4 values. */
    public <T> ConfigBuilder choice(Component label, List<T> values, Supplier<T> get, Consumer<T> set, T def,
                                    Function<T, Component> name) {
        return add(new Entries.Choice<>(label, values, get, set, def, name, false));
    }

    public <T> ConfigBuilder choice(String label, List<T> values, Supplier<T> get, Consumer<T> set, T def,
                                    Function<T, Component> name) {
        return choice(Component.literal(label), values, get, set, def, name);
    }

    /** Same as {@link #choice} but opens a dropdown list; better for many values. */
    public <T> ConfigBuilder dropdown(Component label, List<T> values, Supplier<T> get, Consumer<T> set, T def,
                                      Function<T, Component> name) {
        return add(new Entries.Choice<>(label, values, get, set, def, name, true));
    }

    public <T> ConfigBuilder dropdown(String label, List<T> values, Supplier<T> get, Consumer<T> set, T def,
                                      Function<T, Component> name) {
        return dropdown(Component.literal(label), values, get, set, def, name);
    }

    public ConfigBuilder key(Component label, Supplier<InputConstants.Key> get, Consumer<InputConstants.Key> set,
                             InputConstants.Key def, @Nullable Predicate<InputConstants.Key> conflicts) {
        return add(new Entries.Key(label, get, set, def, conflicts));
    }

    public ConfigBuilder key(String label, Supplier<InputConstants.Key> get, Consumer<InputConstants.Key> set,
                             InputConstants.Key def) {
        return key(Component.literal(label), get, set, def, null);
    }

    /** RGB colour (0xRRGGBB). */
    public ConfigBuilder color(Component label, IntSupplier get, IntConsumer set, int def) {
        return add(new Entries.Color(label, get, set, def));
    }

    public ConfigBuilder color(String label, IntSupplier get, IntConsumer set, int def) {
        return color(Component.literal(label), get, set, def);
    }

    public ConfigBuilder text(Component label, Supplier<String> get, Consumer<String> set, String def, int maxLength) {
        return add(new Entries.Text(label, get, set, def, maxLength));
    }

    public ConfigBuilder text(String label, Supplier<String> get, Consumer<String> set, String def, int maxLength) {
        return text(Component.literal(label), get, set, def, maxLength);
    }

    /** Whole number typed in a box, applied as you type while it is inside [min, max]. */
    public ConfigBuilder integer(Component label, IntSupplier get, IntConsumer set, int def, int min, int max) {
        return add(new Entries.IntField(label, get, set, def, min, max));
    }

    public ConfigBuilder integer(String label, IntSupplier get, IntConsumer set, int def, int min, int max) {
        return integer(Component.literal(label), get, set, def, min, max);
    }

    /** Decimal number typed in a box, applied as you type while it is inside [min, max]. */
    public ConfigBuilder decimal(Component label, DoubleSupplier get, DoubleConsumer set, double def, double min,
                                 double max) {
        return add(new Entries.DecimalField(label, get, set, def, min, max));
    }

    public ConfigBuilder decimal(String label, DoubleSupplier get, DoubleConsumer set, double def, double min,
                                 double max) {
        return decimal(Component.literal(label), get, set, def, min, max);
    }

    public ConfigBuilder action(Component label, Runnable run) {
        return add(new Entries.Action(label, run));
    }

    public ConfigBuilder action(String label, Runnable run) {
        return action(Component.literal(label), run);
    }

    public int size() {
        return entries.size();
    }

    public ConfigScreen build(@Nullable Screen parent) {
        return new ConfigScreen(title, parent, List.copyOf(entries), onSave);
    }
}
