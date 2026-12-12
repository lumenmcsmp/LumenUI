# LumenUI API

Copy-paste examples per module. Everything is client-side, Fabric + Minecraft 26.3. The demo mod (`demo/`, gallery key unbound by default)
builds every screen below through this public API, so its source is the long version of these snippets.

Stability: `@ApiStatus.Experimental` marks anything still allowed to change before 1.0 (overlays, feedback, a11y,
`Table`, `Tree`, the pure helpers behind them). Everything else follows semver from 0.1.0.

## Setup

```kotlin
// build.gradle.kts of your mod: LumenUI is not on a Maven repo yet, so use the release jar from GitHub
dependencies {
    modCompileOnly(files("libs/lumenui-0.3.2+26.3.jar"))
    modLocalRuntime(files("libs/lumenui-0.3.2+26.3.jar"))   // dev client only; players install the mod
}
```
```json
// fabric.mod.json
"depends": { "lumenui": ">=0.3.0" }
```

## Config screen + Mod Menu (`config/`)

```java
public static Screen screen(Screen parent) {
    return ConfigBuilder.create("My mod")
            .onSave(Config::save)
            .section("Display")
            .toggle("Beam", () -> cfg.beam, v -> cfg.beam = v, true).tooltip("Draws a beam in the world")
            .slider("Text size", SliderMapping.centered(0.1, 1.0, 4.0, 0.05), () -> cfg.size, v -> cfg.size = v, 1.0,
                    v -> Component.literal(String.format("%.2fx", v)))
            .choice("Style", List.of(Style.values()), () -> cfg.style, v -> cfg.style = v, Style.NORMAL,
                    s -> Component.literal(s.name()))
            .color("Tint", () -> cfg.tint, v -> cfg.tint = v, 0x55AAFF)
            .section("Keys")
            .key("Open list", () -> cfg.key, v -> cfg.key = v, defaultKey)
            .build(parent);
}

// Mod Menu entrypoint: one line
public class MyModMenu implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory() { return ModMenuSupport.factory(MyConfig::screen); }
}
```
Option types: `toggle`, `slider`, `choice` (cycle button), `dropdown`, `key`, `color`, `text`, `action`. Every option
takes a default, which powers the per-option reset and "Reset all". The screen has search, scrolling and sections.

## Lumen hub (`hub/`)

`/lumenui` opens a list of every Lumen mod's settings (search also matches option names); `/lumenui keys` opens all Lumen key bindings with conflict warnings. A mod with a Mod Menu entrypoint (`ModMenuSupport.factory(...)`) and an id starting with `lumen` is listed automatically. Without Mod Menu:
```java
LumenHub.register("mymod", Component.literal("My mod"), Component.literal("What it does"), parent -> MyConfig.screen(parent));
```
The factory may be called with a null parent (to read the option names for search); build the screen with `ConfigBuilder` to make its options searchable.

## Lists and managers (`screen/ListScreen`, `widget/ListView`)

```java
ListScreen.<Wp>builder(Component.literal("Waypoints"), () -> List.copyOf(WAYPOINTS), w -> w.id, w -> w.name)
        .title(w -> Component.literal(w.name))
        .subtitle(w -> Component.literal(w.x + ", " + w.z))
        .swatch(w -> w.color)
        .action(ListView.RowAction.of("Edit", 30, w -> edit(w)))
        .groupBy(w -> w.folder, id -> Component.literal(id), Comparator.naturalOrder())
        .sort(Component.literal("Name"), Comparator.comparing(w -> w.name))
        .bulk(Component.literal("Move"), picked -> move(picked))
        .paged(false)                       // true: numbered pages instead of a scrollbar
        .build(parent);
```
`Table<T>` (sortable columns) and `Tree<T>` (expand/collapse) share the same base (`RowsWidget`): scroll or pages,
hover, keyboard cursor (arrows, Home/End, PageUp/PageDown, Enter). Keep your `Scroller`/`Paginator` objects across
`init()` rebuilds so the position survives.

## Dialogs (`dialog/`)

```java
ConfirmDialog.open(parent, "Delete", "Delete all 14 waypoints?", "Delete", true, () -> deleteAll());
TextPrompt.open(parent, "Rename", w.name, v -> w.name = v);
mc.setScreenAndShow(new ChoiceDialog<>(parent, title, message, List.of(new ChoiceDialog.Choice<>(label, value)), v -> ...));
mc.setScreenAndShow(new ItemPicker(parent, itemId -> ...));       // searchable, paged
```
Subclass `Modal` for your own: give `contentWidth()`, `contentHeight()` and add widgets in `build(Rect)`.

## Widgets (`widget/`)

`Widgets.toggle/cycle/plain`, `Slider`, `SearchBox`, `KeybindButton`, `TabBar`, `Dropdown.button(...)`,
`ColorPicker.button(...)`. All are vanilla widgets: add them with `addRenderableWidget`.

## Container overlays (`overlay/`)

```java
// client init
ContainerOverlay.builder(Component.literal("Locks"))
        .side(Side.LEFT).size(130, 70)
        .appliesTo(s -> s instanceof InventoryScreen)
        .content((inner, add) -> add.accept(new SlotGrid(inner.x(), inner.y(), 14, 1, model,
                SlotGrid.defaultPainter(0xFFD03030), Config::save)))
        .register();
```
The panel stays beside the window (flips to the other side when short of room), follows the recipe book, stays on
screen at any GUI scale and swallows clicks inside it (so they never drop the carried item). `SlotGridModel` holds the
per-cell state; clicking advances it, dragging paints. `ContainerScreenAccess.window(screen)` /
`hoveredSlot(screen)` / `slotRect(screen, slot)` read the container geometry through one shared mixin.

### Screen buttons (`ScreenButtons`)
```java
ScreenButtons.add(screen, "mymod:sort", Component.literal("Sort"), button, () -> new int[]{x, y});
```
Adds the button unless the player hid it, places it at `defaultPos` (asked every frame) plus the player's offset, and lets them drag it with the right mouse button. Manage everything in Mod Menu, LumenUI, "Screen buttons". `ContainerOverlay.builder(...).id("mymod:panel")` gives panels the same behaviour (drag by the title).

`ScreenButtons.addStacked(screen, id, name, button, columnTop, movedBase, priority)` (0.4.0) puts the button in a column that stacks itself: lowest priority first, going down from `columnTop`, skipping other visible widgets. A button the player dragged leaves the column and sits at `movedBase` plus the saved offset.

## Toasts and tooltips (`feedback/`)

```java
Toasts.success(Component.literal("Done"), Component.literal("Moved 120 items"));   // info, success, warn, error
button.setTooltip(Tooltips.builder().title("Quick stack").line("Moves matching items")
        .good("3 chests in range").warn("Shulkers skipped").bad("Offhand locked").hint("Shift: all").build());
```
Toast titles carry a symbol so meaning does not rely on color; the same toast inside 2 s is dropped.

## Layout and theme (`layout/`, `theme/`)

`LumenScreen` is the base for your screens: title, parent back-stack, margins, ESC, `layout()`, `contentArea()`,
`addDoneButton()`. Pure layout math: `Rect`, `Insets`, `Anchor`, `Column`, `Row`, `Grid`, `UiLayout`.
Themes: see [THEME.md](THEME.md).

## Accessibility (`a11y/`)

Lists, tables, trees and slot grids narrate the focused row/cell. `FocusRing` (pure) models Tab/arrow focus over
a grid; `ScaleHelper.maxScaleFor(...)` tells you which GUI scales leave room for your layout; `Narration` builds
consistent "label, type, state" sentences. Gamepad navigation uses vanilla's focus system.

## Pure logic (`logic/`)

No Minecraft imports, unit tested: `Paginator`, `Scroller`, `Selection`, `ListModel`, `TreeModel`, `TableModel`,
`SliderMapping`, `DropdownModel`, `Hsv`, `TabModel`, `Search`, `OverlayGeometry`, `SlotGridModel`, `FocusRing`,
`ScaleHelper`, `ToastGate`.

## InvMove compatibility

With [InvMove](https://github.com/PieKing1215/InvMove) installed, LumenUI registers an addon module (`compat/InvMoveModule`, entrypoint `invmove`). Settings are in InvMove's config, Movement tab, "LumenUI": player inventory (on by default), containers that have a LumenUI panel or button (off), LumenUI screens (off). Nothing loads without InvMove.
