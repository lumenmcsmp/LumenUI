# LumenUI

A shared GUI/UX library for the LumenMC Minecraft mods (Fabric, Minecraft 26.3). Client-side only.

**Report issues to:** https://github.com/lumenmcsmp/LumenUI/issues

Thin layer over the vanilla widgets: a theme, layout helpers, reusable widgets, config screens, list/manager screens, dialogs and container overlays, all built from the GUI patterns repeated across the mods.

## Status
Version 0.1.6. Theme, layout, widgets, config screens, lists and managers, dialogs, container overlays, toasts, tooltips and accessibility helpers. See [docs/API.md](docs/API.md) and [docs/THEME.md](docs/THEME.md); plan in [docs/PLAN.md](docs/PLAN.md).

## Layout
- `src/` is the library mod (`lumenui`).
- `demo/` is a dev-only mod (`lumenui-demo`) with a component gallery. Assign the gallery key in Controls (keybinds are unbound by default; assign them in Controls) and press it in game to open it.

## Build
```
./gradlew build test
```
Requires Java 25.

## License
MIT
