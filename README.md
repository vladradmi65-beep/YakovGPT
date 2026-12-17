# YakovGPT Client

Minecraft **1.21.4** · Fabric · Java 21

A custom client framework with a DropDown GUI, animated gradient/glass panels, module settings, hotkeys, PvP status utilities, PvE helpers and HUD overlays.

## Open the GUI

Press **Right Shift** in-game.

- Left click a module to toggle it.
- Right click a module to expand its settings.
- Left click a setting to change it.
- Right click a mode/number setting to step backward or reset it.
- Middle click a module, then press a keyboard or mouse button to bind it.
- Press **Escape** to close the GUI or cancel a keybind.

## Modules

### PvP status
- **CombatInfo** — your health and hunger.
- **CPSCounter** — attack-key clicks per second.
- **AttackCooldown** — vanilla attack cooldown progress.
- **ArmorStatus** — armor durability.
- **TotemCounter** — totems in your inventory.

The combat category is informational; it does not automate attacks or aiming at players.

### PvE
- **EventHelper** — chat alert when major event mobs (Wither, Warden, Ender Dragon, Elder Guardian, Ravager or Evoker) enter the configured radius.
- **AutoInvizka** — uses a vanilla invisibility potion from the hotbar when the effect is missing or close to expiring. Includes refresh and cooldown settings.
- **AutoEat** — consumes hotbar food when hunger is at or below the selected threshold.
- **MobCounter** — nearby hostile mob count.
- **WorldInfo** — WIP.

### Player
- **AutoSprint** — keeps sprint enabled while moving.
- **AutoTotem** — moves a totem from the inventory to the offhand when the offhand is empty or holds another item.
- **AutoTool** and **AutoFish** — WIP.

### Visuals
- **Fullbright** — sets client gamma to maximum and restores its previous value when disabled.
- EntityESP, Trails, ChinaHat, JumpCircles and SwingAnimation — WIP.

### HUD
- **Watermark** — YakovGPT branding.
- **ArrayList** — list of enabled modules.
- **PotionHUD** — active status effects and remaining time.
- **Coordinates** — player XYZ.
- **ArmorHUD** — armor durability.

## GUI and framework

- Six panels: PvP, PvE, Visuals, Player, HUD and Misc.
- Animated accent gradient, translucent layered panels, hover states and active-module counters.
- Boolean, number/slider and mode setting types.
- Per-module keyboard and mouse binds.
- Module lifecycle hooks and centralized tick/keybind manager.
- WIP modules are clearly marked and will not toggle until their implementations are added.

## Build

Minecraft 1.21.4, Yarn `1.21.4+build.8`, Fabric API `0.119.4+1.21.4`, Java 21 and Fabric Loom 1.9.2.

```bash
gradle build
```
