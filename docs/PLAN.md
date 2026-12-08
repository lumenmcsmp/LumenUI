# LumenUI — Plan v1

Shared GUI/UX library for all of Lei's Minecraft mods.
Fabric 26.3 only. Separate dependency mod (`lumenui`). Thin layer over vanilla widgets, with the OpenWaypoints look as the base theme.

## Decisions
- **Architecture:** extends vanilla `Screen` / `AbstractWidget` / `GuiGraphicsExtractor`. No custom retained-mode tree.
- **Distribution:** its own repo and jar, `depends: lumenui` in the other mods (jar-in-jar optional later).
- **Target:** Fabric + MC 26.3 (same loom as the other mods: `net.fabricmc.fabric-loom`).
- **Out of v1:** HUD and HUD editor, 3D render helpers, migrating existing mods.
- **Tests:** JUnit for pure logic (no MC classes in the logic layer). Headless captures only. No windowed gametests.
- **Repo convention:** PascalCase, English one-line description + README.

## Source material (what gets extracted)
| Piece | Origin |
|---|---|
| Screens: list, edit, dropdown, item picker, text prompt, confirm, folder manager, options | OpenWaypoints `gui/*` (1400 lines) |
| `Widgets`, `Dropdown`, `ConfigSlider`, `UiLayout`, `ResultToast` | ChestToShulker, StashRange |
| `LockGrid`, `AbstractContainerScreenAccessor` | StashRange |
| `ModMenuIntegration`, `SettingsScreen` | BeaconGrid, LightSpot, BetterThanMending |

## Layout
```
LumenUI/
  build.gradle.kts, gradle.properties, settings.gradle.kts
  src/main/java/dev/lumenmc/ui/
    theme/      Theme, Palette, Typography, ThemeRegistry
    layout/     UiLayout, Anchor, Insets, Column/Row/Grid
    logic/      pure, no MC imports: Paginator, Filter, Sorter, Selection, TreeModel, Validation
    widget/     Toggle, Slider, Dropdown, ColorPicker, KeybindButton, SearchBox, ListView, Table, Tree, TabBar, IconButton
    screen/     LumenScreen (base), ConfigScreen, ListScreen<T>, ConfirmDialog, TextPrompt, ItemPicker, ChoiceDialog, Modal
    overlay/    ContainerOverlay, SlotGrid, ContainerScreenAccess (mixin accessor)
    feedback/   Toasts, Tooltips (rich, multi-line, icon)
    a11y/       Narration, KeyNav, GamepadNav, ScaleHelper
    config/     ConfigBuilder (declarative options -> ConfigScreen), ModMenu helper
  src/test/java/...   JUnit per logic/ and layout/
  demo/               second Gradle module, a mod that depends on lumenui
  docs/               PLAN.md, API.md, THEME.md
```

## Phases
Each phase ends with a build, tests green and a demo screen Lei can look at.

### Phase 0 — Scaffold (DONE)
- Repo + Gradle (clone the structure of OpenWaypoints/StashRange), `fabric.mod.json` id `lumenui`, MIT license, README.
- `demo` module: a mod with a keybind that opens the "component gallery".
- CI-free; `./gradlew build test` is the gate.

### Phase 1 — Core: theme, layout, base screen (DONE)
- `Theme`/`Palette`: colors and spacing extracted from OpenWaypoints. Theme is swappable (dark default, light, custom via a registry).
- `LumenScreen`: base class with title, back-stack (`parent`), standard margins, ESC handling, scale-aware layout.
- `UiLayout`, `Anchor`, `Column/Row/Grid`: pure layout math. Unit tested.
- Demo: empty themed screen, with a theme switch.

### Phase 2 — Widgets (DONE; Dropdown stays an overlay Screen like OpenWaypoints, not an inline popup)
- `Toggle`, `Slider` (from ConfigSlider), `Dropdown` (from ChestToShulker and OpenWaypoints `DropdownScreen`, as an inline popup), `SearchBox`, `KeybindButton`, `ColorPicker` (HSV + hex), `IconButton`, `TabBar`.
- All widgets: focus, hover, disabled and narration states. Tooltips hook in here.
- Demo: widget gallery page.

### Phase 3 — Config / ModMenu (DONE)
- `ConfigBuilder`: declarative API, e.g. `.section("General").toggle(...).slider(...).dropdown(...)`, bound to getters/setters. Builds a `ConfigScreen` with sections, search and reset to default.
- `ModMenu` helper: one line to register `ConfigScreen` as the mod's config screen.
- Replaces the OptionsScreen/SettingsScreen duplicated across 6 mods (migration is later, not in this plan).
- Demo: a fake config with every option type.

### Phase 4 — Lists and managers (OpenWaypoints style) (DONE)
- Logic (tested): `Paginator`, `Filter`, `Sorter`, `Selection` (multi-select, select mode), `TreeModel` (folders).
- `ListView<T>`: scroll or paging, row renderer, search, sort cycle, folder filter, bulk select.
- `ListScreen<T>`: ready-made screen on top of `ListView`.
- Dialogs: `ConfirmDialog`, `TextPrompt`, `ChoiceDialog`, `ItemPicker` (searchable, paged), `Modal` base.
- Structure widgets: `Table` (sortable columns), `Tree` (expand/collapse).
- Demo: a "waypoints-like" list with fake data.

### Phase 5 — Container overlays (DONE; overlay owns its widgets and swallows clicks inside the panel)
- `ContainerOverlay`: panel anchored to an `AbstractContainerScreen` (left, right, top, bottom). Does not overlap slots, and stays inside the screen at any GUI scale.
- `SlotGrid`: generalization of `LockGrid` (per-slot state, click and drag painting).
- `ContainerScreenAccess`: shared accessor mixin (leftPos/topPos/imageWidth/imageHeight).
- Pure geometry in `logic/`, unit tested like `UiLogicTest`.
- Demo: overlay on the vanilla inventory and a chest.

### Phase 6 — Feedback and accessibility (DONE; toasts use SystemToast with symbol+color, tooltips wrap vanilla Tooltip; gamepad nav is vanilla focus, FocusRing is the pure model)
- `Toasts`: info/success/warn/error, queue, icon (from ResultToast).
- `Tooltips`: rich, multi-line, icon + colored lines, wrapped, kept on screen.
- `a11y`: narration for all widgets, full keyboard nav (tab order, arrows in lists), gamepad nav, GUI-scale helper.
- Demo: toast and tooltip buttons, an a11y checklist screen.

### Phase 7 — Polish and docs (DONE; package-private = ConfigRows, Entries; Experimental on overlay, feedback, a11y, Table, Tree and their pure helpers)
- `API.md` with copy-paste examples per module, `THEME.md` for creating themes.
- Public API pass: package-private by default, `@ApiStatus.Experimental` on anything still moving.
- Version `0.1.0`, GitHub repo with description, tag.

## Testing
- JUnit: everything in `logic/` and `layout/` (paging edges, filters, selection, tree, anchoring at several scales and screen sizes, color math).
- Headless captures: render demo screens off-screen where feasible. If MC 26.3 can't render off-screen without a window, fall back to logic-only tests, per Lei's no-window rule.
- Lei reviews visuals by hand in his own client through the demo mod.

## Risks
- **API good on paper, bad in use** (no mod migrates in v1). Mitigation: the demo mod, plus building every demo screen only through the public API.
- **MC 26.x GUI API churn** (`GuiGraphicsExtractor`, left click = `1`, `key.pickItem` quirks). Mitigation: isolate raw MC calls inside `widget/` and `overlay/`, with logic stays MC-free.
- **Scope**: 6 big modules. Mitigation: phases are independently shippable. Phases 1-4 are the core and 5-6 can slip.

## Open items for later (not in this plan)
- Migrating OpenWaypoints, then StashRange, ChestToShulker, LightSpot, BeaconGrid, OpenAutopilot.
- HUD + HUD editor, 3D render helpers.
- Multi-version / NeoForge.
