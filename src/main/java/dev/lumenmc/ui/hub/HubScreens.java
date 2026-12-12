package dev.lumenmc.ui.hub;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.config.ConfigBuilder;
import dev.lumenmc.ui.config.ConfigScreen;
import dev.lumenmc.ui.logic.KeyConflicts;
import dev.lumenmc.ui.screen.ListScreen;
import dev.lumenmc.ui.settings.ButtonsScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** The two screens of the Lumen hub: the list of mods (with a search that also looks inside their options) and the keys page. */
public final class HubScreens {
    private HubScreens() {
    }

    private record Item(String id, Component name, Component summary, Function<Screen, Screen> open, @Nullable Function<Screen, Screen> peek) {
    }

    /** Mod list. Typing in the search box matches the mod's name, its summary and the names of its options. */
    public static Screen hub(@Nullable Screen parent) {
        List<Item> items = new ArrayList<>();
        items.add(new Item("lumenui:keys", Component.translatable("lumenui.hub.keys"), Component.translatable("lumenui.hub.keys_summary"),
                HubScreens::keys, null));
        items.add(new Item("lumenui:buttons", Component.translatable("lumenui.buttons.title"), Component.translatable("lumenui.hub.buttons_summary"),
                ButtonsScreen::create, null));
        for (LumenHub.Entry e : LumenHub.entries()) {
            if (e.modId().equals("lumenui")) continue;
            items.add(new Item(e.modId(), e.name(), e.summary(), e.factory(), e.factory()));
        }
        Map<String, String> optionText = new HashMap<>(); // built the first time the player types, once per hub screen
        return ListScreen.<Item>builder(Component.translatable("lumenui.hub.title"), () -> items, Item::id,
                        it -> it.name().getString() + " " + it.summary().getString() + " " + options(it, optionText))
                .title(Item::name)
                .subtitle(Item::summary)
                .onActivate(it -> Minecraft.getInstance().setScreenAndShow(it.open().apply(Minecraft.getInstance().gui.screen())))
                .emptyText(Component.translatable("lumenui.hub.empty"))
                .build(parent);
    }

    private static String options(Item it, Map<String, String> cache) {
        if (it.peek() == null) return "";
        return cache.computeIfAbsent(it.id(), id -> {
            try {
                if (it.peek().apply(null) instanceof ConfigScreen cs) return String.join(" ", cs.optionTexts());
            } catch (Throwable ignored) {
                // a screen that cannot be built without a parent simply has no searchable options
            }
            return "";
        });
    }

    /** Every Lumen key binding in one place, grouped by mod, with a warning when another binding (any mod, or vanilla) uses the same key. */
    public static Screen keys(@Nullable Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        ConfigBuilder b = ConfigBuilder.create(Component.translatable("lumenui.hub.keys")).onSave(() -> {
            KeyMapping.resetMapping();
            mc.options.save();
        });
        Map<String, List<KeyMapping>> byMod = new LinkedHashMap<>();
        for (KeyMapping m : mc.options.keyMappings) {
            String ns = m.getCategory().id().getNamespace();
            if (LumenHub.isLumen(ns)) byMod.computeIfAbsent(ns, k -> new ArrayList<>()).add(m);
        }
        byMod.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> {
            b.section(FabricLoader.getInstance().getModContainer(e.getKey()).map(c -> c.getMetadata().getName()).orElse(e.getKey()));
            for (KeyMapping m : e.getValue()) {
                b.key(Component.translatable(m.getName()), () -> InputConstants.getKey(m.saveString()), m::setKey, m.getDefaultKey(),
                        key -> !KeyConflicts.with(m.getName(), key.getName(), savedKeys(mc)).isEmpty());
                b.tooltip(Component.translatable("lumenui.hub.keys_tip"));
            }
        });
        if (byMod.isEmpty()) b.section(Component.translatable("lumenui.hub.keys_none").getString());
        return b.build(parent);
    }

    private static Map<String, String> savedKeys(Minecraft mc) {
        Map<String, String> out = new HashMap<>();
        for (KeyMapping m : mc.options.keyMappings) out.put(m.getName(), m.saveString());
        return out;
    }
}
