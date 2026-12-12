# LumenUI

A shared GUI/UX library for the LumenMC Minecraft mods (Fabric, Minecraft 26.3). Client-side only: it does nothing on a dedicated server, and players without it can still join.

![LumenUI](docs/thumbnail.png)

**Report issues to:** https://github.com/lumenmcsmp/LumenUI/issues

Thin layer over the vanilla widgets: a theme, layout helpers, reusable widgets, config screens, list/manager screens, dialogs and container overlays, all built from the GUI patterns repeated across the mods.

## Status
Version 0.5.0. The Lumen hub (`/lumenui`: every Lumen mod's settings with a global search, plus a keys page). Theme, layout, widgets, config screens, lists and managers, dialogs, container overlays, toasts, tooltips and accessibility helpers. See [docs/API.md](docs/API.md) and [docs/THEME.md](docs/THEME.md); plan in [docs/PLAN.md](docs/PLAN.md).

## Install and files
Drop `lumenui-<version>+26.3.jar` in `mods/` (needs Fabric API). The only file it writes is `config/lumenui-buttons.txt` (hidden and moved screen buttons).

## Layout
- `src/` is the library mod (`lumenui`).
- `demo/` is a dev-only mod (`lumenui-demo`) with a component gallery. Its gallery key is unbound by default: assign it in Controls and press it in game.

## Build
```
./gradlew build test
```
Requires Java 25.

## License
MIT
