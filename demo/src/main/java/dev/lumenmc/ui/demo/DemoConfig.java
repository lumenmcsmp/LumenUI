package dev.lumenmc.ui.demo;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.config.ConfigBuilder;
import dev.lumenmc.ui.logic.SliderMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** A fake mod config that exercises every ConfigBuilder option type. Values live in memory only. */
public final class DemoConfig {
    enum Style { NORMAL, BOLD, EXTRA }

    static boolean beam = true;
    static boolean label = true;
    static boolean outline = false;
    static double size = 1.0;
    static double hideCloser = 5;
    static Style style = Style.NORMAL;
    static String dimension = "Overworld";
    static int tint = 0x55AAFF;
    static InputConstants.Key openKey = InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_B);
    static String prefix = "wp";
    static int saves;

    private DemoConfig() {
    }

    public static Screen screen(@Nullable Screen parent) {
        return ConfigBuilder.create("Demo options")
                .onSave(() -> saves++)
                .section("Display")
                .toggle("Beam", () -> beam, v -> beam = v, true).tooltip("Draws a beam in the world")
                .toggle("Label", () -> label, v -> label = v, true)
                .toggle("Block outline", () -> outline, v -> outline = v, false)
                .slider("Text size", SliderMapping.centered(0.1, 1.0, 4.0, 0.05), () -> size, v -> size = v, 1.0,
                        v -> Component.literal(String.format("%.2fx", v)))
                .slider("Hide closer than", SliderMapping.inverted(0, 500, 5), () -> hideCloser, v -> hideCloser = v, 5,
                        v -> v == 0 ? Component.literal("Off") : Component.literal((int) v + " blocks"))
                .choice("Text style", List.of(Style.values()), () -> style, v -> style = v, Style.NORMAL,
                        s -> Component.literal(s.name().charAt(0) + s.name().substring(1).toLowerCase()))
                .color("Tint", () -> tint, v -> tint = v, 0x55AAFF)
                .section("World")
                .dropdown("Dimension", List.of("Overworld", "Nether", "End", "Everywhere"), () -> dimension,
                        v -> dimension = v, "Overworld", Component::literal)
                .text("Command prefix", () -> prefix, v -> prefix = v, "wp", 12)
                .section("Keys")
                .key("Open list", () -> openKey, v -> openKey = v, InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_B))
                .section("Advanced")
                .action("Say hello", () -> System.out.println("[LumenUI demo] hello"))
                .build(parent);
    }
}
