package dev.lumenmc.ui.demo;

import dev.lumenmc.ui.dialog.ConfirmDialog;
import dev.lumenmc.ui.dialog.TextPrompt;
import dev.lumenmc.ui.screen.ListScreen;
import dev.lumenmc.ui.widget.ListView;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** A waypoints-style manager built with ListScreen: groups, sort, filters, row actions, select + move. */
final class DemoLists {
    private DemoLists() {
    }

    static Screen waypoints(@Nullable Screen parent, boolean paged) {
        ListScreen<DemoData.Wp>[] self = new ListScreen[1];
        self[0] = ListScreen.<DemoData.Wp>builder(Component.literal(paged ? "Waypoints (paged)" : "Waypoints (scroll)"),
                        () -> List.copyOf(DemoData.WAYPOINTS), w -> w.id, w -> w.name + " " + w.folder)
                .title(w -> Component.literal(w.name).withColor(w.visible ? 0xFFFFFFFF : 0xFF888888))
                .subtitle(w -> Component.literal(w.x + ", " + w.z + (w.visible ? "" : "  (hidden)")))
                .swatch(w -> w.color)
                .action(new ListView.RowAction<>(w -> Component.literal(w.visible ? "Hide" : "Show"), 34, w -> true,
                        w -> w.visible = !w.visible))
                .action(ListView.RowAction.of("Edit", 30, w -> TextPrompt.open(self[0], "Rename waypoint", w.name,
                        v -> w.name = v)))
                .action(ListView.RowAction.of("X", 20, w -> ConfirmDialog.open(self[0], "Delete waypoint",
                        "Delete \"" + w.name + "\"?", "Delete", true, () -> DemoData.WAYPOINTS.remove(w))))
                .groupBy(w -> w.folder, id -> Component.literal(id.isEmpty() ? "No folder" : id), Comparator.naturalOrder())
                .groupAction(new ListView.GroupAction<>(
                        members -> Component.literal(members.stream().anyMatch(w -> w.visible) ? "Hide all" : "Show all"),
                        60, (id, members) -> {
                            boolean any = members.stream().anyMatch(w -> w.visible);
                            members.forEach(w -> w.visible = !any);
                        }))
                .sort(Component.literal("Name"), Comparator.comparing(w -> w.name))
                .sort(Component.literal("Distance"), Comparator.comparingDouble(w -> Math.hypot(w.x, w.z)))
                .filter(new ListScreen.Filter<>(Component.literal("Show"), List.of(
                        new ListScreen.FilterChoice<>(Component.literal("All"), w -> true),
                        new ListScreen.FilterChoice<>(Component.literal("Visible"), w -> w.visible),
                        new ListScreen.FilterChoice<>(Component.literal("Hidden"), w -> !w.visible))))
                .bulk(Component.literal("Move"), picked -> TextPrompt.open(self[0], "Move to folder", "Home",
                        folder -> picked.forEach(w -> w.folder = folder)))
                .collapsed(DemoData.COLLAPSED, c -> {
                    DemoData.COLLAPSED.clear();
                    DemoData.COLLAPSED.addAll(c);
                })
                .paged(paged)
                .build(parent);
        return self[0];
    }
}
