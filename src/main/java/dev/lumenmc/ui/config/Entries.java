package dev.lumenmc.ui.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.logic.SliderMapping;
import dev.lumenmc.ui.widget.ColorPicker;
import dev.lumenmc.ui.widget.Dropdown;
import dev.lumenmc.ui.widget.KeybindButton;
import dev.lumenmc.ui.widget.Slider;
import dev.lumenmc.ui.widget.Widgets;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** The built-in {@link ConfigEntry} types. Mods normally create them through {@link ConfigBuilder}. */
final class Entries {
    private Entries() {
    }

    /** Shared label/tooltip/section handling. */
    public abstract static class Base implements ConfigEntry {
        String section = "";
        final Component label;
        @Nullable Component tooltip;

        Base(Component label) {
            this.label = label;
        }

        @Override
        public String section() {
            return section;
        }

        @Override
        public String searchText() {
            return label.getString() + (tooltip == null ? "" : " " + tooltip.getString());
        }

        public Component label() {
            return label;
        }
    }

    public static final class Toggle extends Base {
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;
        private final boolean def;

        public Toggle(Component label, BooleanSupplier get, Consumer<Boolean> set, boolean def) {
            super(label);
            this.get = get;
            this.set = set;
            this.def = def;
        }

        @Override
        public boolean isDefault() {
            return get.getAsBoolean() == def;
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            return Widgets.toggle(0, 0, width, label, tooltip, get, set);
        }
    }

    public static final class SliderEntry extends Base {
        private final SliderMapping mapping;
        private final DoubleSupplier get;
        private final DoubleConsumer set;
        private final double def;
        private final DoubleFunction<Component> format;

        public SliderEntry(Component label, SliderMapping mapping, DoubleSupplier get, DoubleConsumer set, double def,
                           DoubleFunction<Component> format) {
            super(label);
            this.mapping = mapping;
            this.get = get;
            this.set = set;
            this.def = def;
            this.format = format;
        }

        @Override
        public boolean isDefault() {
            return mapping.snap(get.getAsDouble()) == mapping.snap(def);
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            Slider s = new Slider(0, 0, width, label, mapping, get.getAsDouble(), format, set);
            if (tooltip != null) s.setTooltip(net.minecraft.client.gui.components.Tooltip.create(tooltip));
            return s;
        }
    }

    /** A value picked from a fixed list, shown as a click-to-cycle button or as a dropdown. */
    public static final class Choice<T> extends Base {
        private final List<T> values;
        private final Supplier<T> get;
        private final Consumer<T> set;
        private final T def;
        private final Function<T, Component> name;
        private final boolean dropdown;

        public Choice(Component label, List<T> values, Supplier<T> get, Consumer<T> set, T def,
                      Function<T, Component> name, boolean dropdown) {
            super(label);
            this.values = values;
            this.get = get;
            this.set = set;
            this.def = def;
            this.name = name;
            this.dropdown = dropdown;
        }

        @Override
        public boolean isDefault() {
            return Objects.equals(get.get(), def);
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            Button b;
            if (dropdown) {
                List<Dropdown.Option<T>> options = values.stream().map(v -> new Dropdown.Option<>(name.apply(v), v)).toList();
                b = Dropdown.button(owner, 0, 0, width, 20, Component.empty().append(label).append(": "), options,
                        get.get(), set);
            } else {
                b = Widgets.cycle(0, 0, width, label, tooltip, values, get, set, name);
            }
            return Widgets.withTooltip(b, tooltip);
        }
    }

    public static final class Key extends Base {
        private final Supplier<InputConstants.Key> get;
        private final Consumer<InputConstants.Key> set;
        private final InputConstants.Key def;
        private final java.util.function.@Nullable Predicate<InputConstants.Key> conflicts;

        public Key(Component label, Supplier<InputConstants.Key> get, Consumer<InputConstants.Key> set,
                   InputConstants.Key def, java.util.function.@Nullable Predicate<InputConstants.Key> conflicts) {
            super(label);
            this.get = get;
            this.set = set;
            this.def = def;
            this.conflicts = conflicts;
        }

        @Override
        public boolean isDefault() {
            return get.get().equals(def);
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            KeybindButton k = new KeybindButton(0, 0, width, label, get, set, conflicts);
            if (tooltip != null) k.setTooltip(net.minecraft.client.gui.components.Tooltip.create(tooltip));
            return k;
        }
    }

    /** An RGB colour (0xRRGGBB) edited with the {@link ColorPicker}. */
    public static final class Color extends Base {
        private final IntSupplier get;
        private final IntConsumer set;
        private final int def;

        public Color(Component label, IntSupplier get, IntConsumer set, int def) {
            super(label);
            this.get = get;
            this.set = set;
            this.def = def;
        }

        @Override
        public boolean isDefault() {
            return (get.getAsInt() & 0xFFFFFF) == (def & 0xFFFFFF);
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            return Widgets.withTooltip(ColorPicker.button(owner, 0, 0, width, 20, label, get, set), tooltip);
        }
    }

    /** A free text field; the setter runs on every edit. */
    public static final class Text extends Base {
        private final Supplier<String> get;
        private final Consumer<String> set;
        private final String def;
        private final int maxLength;

        public Text(Component label, Supplier<String> get, Consumer<String> set, String def, int maxLength) {
            super(label);
            this.get = get;
            this.set = set;
            this.def = def;
            this.maxLength = maxLength;
        }

        @Override
        public boolean isDefault() {
            return Objects.equals(get.get(), def);
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            EditBox box = new EditBox(font, 0, 0, width, 20, label);
            box.setHint(label);
            box.setMaxLength(maxLength);
            box.setValue(get.get());
            box.setResponder(set);
            if (tooltip != null) box.setTooltip(net.minecraft.client.gui.components.Tooltip.create(tooltip));
            return box;
        }
    }

    private static final int MAX_TYPED = 11;
    private static final int TEXT_OK = 0xFFE0E0E0;
    private static final int TEXT_BAD = 0xFFFF5555;

    /** A whole number typed in a box; it applies as you type once the text is a value inside [min, max]. */
    public static final class IntField extends Base {
        private final IntSupplier get;
        private final IntConsumer set;
        private final int def;
        private final int min;
        private final int max;

        public IntField(Component label, IntSupplier get, IntConsumer set, int def, int min, int max) {
            super(label);
            this.get = get;
            this.set = set;
            this.def = def;
            this.min = min;
            this.max = max;
        }

        @Override
        public boolean isDefault() {
            return get.getAsInt() == def;
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        /** Applies the text if it is a number inside [min, max]; false otherwise (the stored value is kept). */
        boolean accept(String text) {
            try {
                int v = Integer.parseInt(text);
                if (v < min || v > max) return false;
                set.accept(v);
                return true;
            } catch (NumberFormatException e) {
                return false; // half typed ("", "-")
            }
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            EditBox box = new EditBox(font, 0, 0, width, 20, label);
            box.setHint(Component.translatable("lumenui.config.range", label, Integer.toString(min), Integer.toString(max)));
            box.setMaxLength(MAX_TYPED); // never cut what is typed: an out of range value shows in red instead
            box.setValue(Integer.toString(get.getAsInt()));
            box.setResponder(text -> box.setTextColor(accept(text) ? TEXT_OK : TEXT_BAD));
            if (tooltip != null) box.setTooltip(net.minecraft.client.gui.components.Tooltip.create(tooltip));
            return box;
        }
    }

    /** A decimal number typed in a box; it applies as you type once the text is a value inside [min, max]. */
    public static final class DecimalField extends Base {
        private final DoubleSupplier get;
        private final DoubleConsumer set;
        private final double def;
        private final double min;
        private final double max;

        public DecimalField(Component label, DoubleSupplier get, DoubleConsumer set, double def, double min, double max) {
            super(label);
            this.get = get;
            this.set = set;
            this.def = def;
            this.min = min;
            this.max = max;
        }

        @Override
        public boolean isDefault() {
            return Double.compare(get.getAsDouble(), def) == 0;
        }

        @Override
        public void reset() {
            set.accept(def);
        }

        static String show(double v) {
            return v == Math.rint(v) && Math.abs(v) < 1e9 ? Long.toString((long) v) : Double.toString(v);
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            EditBox box = new EditBox(font, 0, 0, width, 20, label);
            box.setHint(Component.translatable("lumenui.config.range", label, show(min), show(max)));
            box.setMaxLength(16);
            box.setValue(show(get.getAsDouble()));
            box.setResponder(text -> {
                boolean ok = false;
                try {
                    double v = Double.parseDouble(text.trim());
                    ok = Double.isFinite(v) && v >= min && v <= max;
                    if (ok) set.accept(v);
                } catch (NumberFormatException ignored) {
                    // half typed ("", "-", "1."): wait for the rest
                }
                box.setTextColor(ok ? TEXT_OK : TEXT_BAD);
            });
            if (tooltip != null) box.setTooltip(net.minecraft.client.gui.components.Tooltip.create(tooltip));
            return box;
        }
    }

    /** A plain button that runs something (open a folder, reload, ...). Has no value to reset. */
    public static final class Action extends Base {
        private final Runnable run;

        public Action(Component label, Runnable run) {
            super(label);
            this.run = run;
        }

        @Override
        public boolean isDefault() {
            return true;
        }

        @Override
        public void reset() {
        }

        @Override
        public AbstractWidget createWidget(Screen owner, Font font, int width) {
            return Widgets.plain(0, 0, width, label, tooltip, b -> run.run());
        }
    }
}
