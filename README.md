# YakovGPT Client

Minecraft **1.21.4** · Fabric · Java 21

A custom client foundation with a DropDown-style GUI, animated gradient/glass panels, module settings, hotkeys and PvP/PvE status panels.

## Open the GUI

Press **Right Shift** in-game.

- Left click a working module to toggle it.
- Right click a module to expand its settings.
- Left click a setting to change it.
- Right click a mode/number setting to step backward or reset it.
- Middle click a module, then press a keyboard or mouse button to bind it.
- Press **Escape** to close the GUI or cancel a keybind.

## Modules

### PvP status
- CPSCounter — WIP click-rate HUD.
- ArmorStatus — WIP armor durability information.
- TotemCounter — WIP inventory item counter.

### PvE / world
- MobCounter — WIP nearby mob counter.
- WorldInfo — WIP biome and world information.

### Player
- AutoSprint — keeps sprint enabled while moving.
- AutoTool — WIP mining tool helper.

### Visuals and HUD
- Fullbright, Trails, ChinaHat, JumpCircles and SwingAnimation are registered WIP cosmetic renderers.
- Watermark, ArrayList, PotionHUD, ArmorHUD, InventoryHUD and CooldownHUD are registered WIP HUD modules.

## GUI and framework

- Six panels: PvP, PvE, Visuals, Player, HUD and Misc.
- Animated accent gradient, translucent layered panels, hover states and active-module counters.
- Boolean, number/slider and mode setting types.
- Per-module keyboard and mouse binds.
- Module lifecycle hooks and centralized tick/keybind manager.
- WIP modules are clearly marked and won't toggle until their implementations are added.

## Build

The repository uses Fabric Loom 1.9.2, Gradle 8.11.1 and Java 21.

```bash
gradle build
```
