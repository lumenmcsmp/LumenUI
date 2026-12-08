package dev.lumenmc.ui.widget;

import dev.lumenmc.ui.logic.SliderMapping;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/** Labeled slider driven by a {@link SliderMapping}: shows "Label: formatted value". */
public final class Slider extends AbstractSliderButton {
    private final Component label;
    private final SliderMapping mapping;
    private final DoubleFunction<Component> format;
    private final DoubleConsumer set;

    public Slider(int x, int y, int w, Component label, SliderMapping mapping, double current,
                  DoubleFunction<Component> format, DoubleConsumer set) {
        super(x, y, w, 20, Component.empty(), mapping.pos(current));
        this.label = label;
        this.mapping = mapping;
        this.format = format;
        this.set = set;
        updateMessage();
    }

    /** Current real value (snapped). */
    public double realValue() {
        return mapping.value(this.value);
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.empty().append(label).append(": ").append(format.apply(realValue())));
    }

    @Override
    protected void applyValue() {
        set.accept(realValue());
    }
}
