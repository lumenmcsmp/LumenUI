# Changelog

## 0.5.0
- Commands: everything the mod offers now hangs from the single `/lumen` root (see the table in LumenMC `docs/COMANDOS.md`). The old `/lumen*` roots are gone, with no aliases.
- Added: the **Lumen hub**, one screen with the settings of every installed Lumen mod (any mod whose id starts with `lumen` and has a Mod Menu config screen shows up by itself; a mod without Mod Menu calls `LumenHub.register`). The search box also looks inside each mod's options, so typing a setting name finds the mod that has it. Open it with `/lumenui`, with the "Open the Lumen hub" key (unbound until you pick one in Controls) or from Mod Menu > LumenUI.
- Added: a **Keys** page (`/lumenui keys`, or the first row of the hub) listing every Lumen key binding grouped by mod, with rebinding, per-key reset and a red warning when another binding (any mod or vanilla) uses the same key.
- The "Screen buttons" screen is now a row of the hub.

## 0.4.3
- Fixed: a list whose icon function returns null for an item no longer crashes the row (it is drawn like an item without an icon).

## 0.4.2
- Changed: InvMove's "Chests and other containers" switch is on by default, so you can walk with a chest or other container open. It was off, and blocked movement on every container with a LumenUI button or panel. Existing InvMove configs keep their saved value (turn it on in InvMove > Movement > LumenUI, or delete `config/invmove/lumenui.json`).

## 0.4.1
- Fixed: list rows without an item icon no longer leave a blank gap at the left; long titles and subtitles end in "..." instead of being cut mid-letter.
- New: `ListScreen.Builder.hideDisabledActions()` leaves out row buttons that are disabled for an item, giving the title more room.
- Changed: in `ListScreen` the search box is as wide as the sort and filter dropdowns, so their labels fit.

## 0.4.0
- New: `ScreenButtons.addStacked`, a self-stacking button column. Buttons are placed top-down by priority and skip every other visible widget, including buttons added with `add`. Hidden and dragged buttons keep their saved choice. `add` is unchanged.
- Fixed: whole number fields in config screens cut what you typed to the length of the maximum (1000 was saved as 100). Number fields now show an invalid value in red and keep the last valid one.

## 0.3.2
Bug pass. No public API changes; mods built against 0.3.0/0.3.1 only need the new jar.
- Fixed: crash when a dialog, dropdown or colour picker had no parent screen (a confirm dialog opened from a keybind), or a parent that had never been shown (a help dialog over a freshly built config screen).
- Fixed: crash opening `ItemPicker` from the title screen ("Components not bound yet"). Without a loaded world it shows letters instead of icons.
- Fixed: `ItemPicker` pulled the parent back over a screen that `onPick` had opened.
- Fixed: bulk action buttons in `ListScreen` kept showing "(0)" while rows were being ticked.
- Fixed: Enter on a row in select mode now ticks it instead of activating it.
- Fixed: `TextPrompt` lost the typed text on a window resize, and Enter confirmed even with Cancel focused.
- Fixed: `ChoiceDialog` with many choices ran off the screen; the list now scrolls (wheel, PageUp/PageDown).
- Fixed: long section headers in config screens (the "Screen buttons" hint) were cut off; they wrap now.
- Fixed: a sideways scroll turned the page back in paged lists and the item picker; the item grid could overlap its info line.
- Fixed: a `lumenui-buttons.txt` with unreadable lines was overwritten on the next save; the original is now kept as `lumenui-buttons.txt.broken`. A misspelled `true` no longer hides a button.
- Fixed: every container screen with an overlay stayed in memory, and a text box focused before a resize could keep InvMove movement blocked.
- Fixed: InvMove's "LumenUI screens" switch ignored dialogs, dropdowns and the colour picker; a focused text box on any of them now stops movement.
- Fixed: `Toasts` from several threads could throw `ConcurrentModificationException`.
- Fixed: registering the current theme again now applies it.
- Translated the remaining English texts (group select buttons, item count, number box hint, narrator).

## 0.3.1
- Keybinds are now unbound by default; assign them in Controls (only the dev-only demo mod had one: the gallery key)

## 0.3.0
- Renamed from LeivurUI to LumenUI (breaking). Mod id `lumenui`, jar `lumenui-<ver>+26.3.jar`, Java package `dev.lumenmc.ui`, `LeivurScreen` -> `LumenScreen`, `LeivurUIClient` -> `LumenUIClient`, `LeivurUIModMenu` -> `LumenUIModMenu`, lang keys `leivurui.*` -> `lumenui.*`, Maven group `dev.lumenmc`, artifact `lumenui`. Dependent mods must be rebuilt against it.
- `config/leivurui-buttons.txt` is copied once to `config/lumenui-buttons.txt` on first start; the old file is kept. InvMove's own settings for the module start fresh (module id is now `lumenui`).
- No `provides: leivurui` on purpose: old mods would pass the dependency check and then crash with missing classes.

## 0.2.2
- InvMove compatibility (optional): LeivurUI adds a "LeivurUI" module in InvMove's Movement tab. By default movement only works in the player inventory; containers with a LeivurUI panel or button, and LeivurUI's own screens, stop movement. Each one can be switched on. A focused LeivurUI text box always stops movement.

## 0.2.0
- `ScreenButtons.add(screen, id, name, button, defaultPos)`: buttons a mod adds to vanilla screens can be hidden and dragged (hold right click on the button). Choices are saved in `config/leivurui-buttons.txt`, as an offset from the default spot, so they follow the window (recipe book).
- `ContainerOverlay.builder(...).id("modid:name")`: same for overlay panels (drag by the title, hide).
- Mod Menu, LeivurUI: "Screen buttons" screen to show/hide each button and reset positions.
- Pure logic: `ButtonPrefs`, `ButtonPlacement` (tests included).

## 0.1.9
- `environment` is `*` so mods that run on servers too (ChestToShulker, StashRange) can `depends` on it. The entrypoint and the mixins stay client-only; nothing of the library runs on a dedicated server.

## 0.1.8
- `LeivurScreen.drawsTitle()`: screens with their own header can turn the title off.

## 0.1.7
- Added `ConfigBuilder.decimal(...)`: a decimal number box with a range.

## 0.1.6
- Text: list and item picker search boxes said "Search options..."; now "Search...".
- `ListScreen.Builder.emptyText(...)`.

## 0.1.5
- Text: "Cancel select" is "Stop selecting".

## 0.1.4
- `ListScreen.shownItems()`.

## 0.1.3
- `ListScreen`: footer buttons wrap onto several rows (`extrasPerRow`), `sortState` (initial sort + callback), and filters whose choices are re-read on every build (`filter(label, supplier)`).

## 0.1.2
- Added `ConfigBuilder.integer(...)`: a number box with a range (needed by the mod migrations).

## 0.1.1
Bug sweep.
- Fixed: left click did nothing in `ListView`, `Table` and `Tree`, and a left click in `SearchBox` cleared the text. They compared the mouse button with `0`, but left click is `1` in MC 26.x.
- Fixed: dialogs (`ConfirmDialog`, `ChoiceDialog`, `TextPrompt`), `Dropdown` and `ColorPicker` no longer pull the parent back over a screen that their callback opened.
- Fixed: `Widgets.cycle` crashed on an empty value list.
- Fixed: `Selection.keys()` lost insertion order.
- Fixed: `Hsv.formatHex` depended on the default locale.
- Demo: the key category now has a name.

## 0.1.0
First release.
