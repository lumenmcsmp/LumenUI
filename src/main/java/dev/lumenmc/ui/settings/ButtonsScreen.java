package dev.lumenmc.ui.settings;

import dev.lumenmc.ui.config.ConfigBuilder;
import dev.lumenmc.ui.dialog.ConfirmDialog;
import dev.lumenmc.ui.logic.ButtonPrefs;
import dev.lumenmc.ui.overlay.ButtonStore;
import dev.lumenmc.ui.overlay.ScreenButtons;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.TreeMap;

/** "Screen buttons": show or hide every button that LumenUI mods add to vanilla screens, and reset where they were dragged. */
@ApiStatus.Internal
public final class ButtonsScreen {
    private ButtonsScreen() {
    }

    public static Screen create(@Nullable Screen parent) {
        ButtonPrefs prefs = ButtonStore.prefs();
        Map<String, Component> all = new TreeMap<>();
        // Saved ids first, so a hidden button (never registered again this session) can still be turned back on.
        for (String id : prefs.savedIds()) all.put(id, Component.literal(id));
        all.putAll(ScreenButtons.known());

        ConfigBuilder b = ConfigBuilder.create(Component.translatable("lumenui.buttons.title"))
                .onSave(ButtonStore::save);
        b.section(Component.translatable("lumenui.buttons.hint").getString());
        if (all.isEmpty()) {
            b.section(Component.translatable("lumenui.buttons.empty").getString());
        }
        for (Map.Entry<String, Component> e : all.entrySet()) {
            String id = e.getKey();
            b.toggle(e.getValue(), () -> prefs.isEnabled(id), v -> prefs.setEnabled(id, v), true);
            b.action(Component.translatable("lumenui.buttons.reset_one", e.getValue()), () -> {
                prefs.resetPosition(id);
                ButtonStore.save();
            });
        }
        Screen[] self = new Screen[1];
        b.action(Component.translatable("lumenui.buttons.reset_all"), () ->
                ConfirmDialog.open(self[0], Component.translatable("lumenui.buttons.reset_all").getString(),
                        Component.translatable("lumenui.buttons.reset_all_confirm").getString(),
                        Component.translatable("lumenui.config.reset_all").getString(), true, () -> {
                            prefs.resetAll();
                            ButtonStore.save();
                        }));
        self[0] = b.build(parent);
        return self[0];
    }
}
