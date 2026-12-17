# YakovGPT Client

Minecraft **1.21.4** · Fabric · Java 21

A DropDown client framework with animated panels, editable module settings, one-shot command macros, PvE helpers and HUD overlays.

## GUI

Press **Right Shift** in-game.

- Left click a module to toggle it.
- Right click a module to expand its settings.
- Left click a Boolean/Mode/Number setting to change it.
- Left click a String setting, type a value, press Enter to save or Escape to stop editing.
- Middle click a module, then press a keyboard or mouse button to bind it.

## PvP status

- **CombatInfo** — health and hunger.
- **ArmorStatus** — armor durability.
- **TotemCounter** — inventory totems.
- **TargetHUD** — information for the entity under the crosshair.

## PvE

- **EventHelper** — sends `/event` at the configured interval.
- **AutoInvizka** — checks invisibility, uses a potion from inventory when available, otherwise sends `/ah search Зелье невидимости`. It scans visible matching listings, reads an explicit price line, applies Max Price, and clicks only the cheapest parsed listing. If it cannot read the price or identify a confirmation screen, it does not click blindly.
- **AutoEat** — eats food from the hotbar when hunger is low.
- **MobCounter** — nearby hostile mob count.

## Player and visuals

- **AutoSprint**, **AutoTotem**, **Fullbright**.
- Trails, EntityESP, ChinaHat, JumpCircles, SwingAnimation and several HUD entries remain WIP.

## Macros

The Misc panel contains editable one-shot macros: `EventMacro`, `AuctionMacro`, `InvisibilitySearchMacro`, `SpawnMacro`, `PvpWarpMacro` and `VoteMacro`.

To edit a macro, right click it to expand settings and left click its Command value. Type the command without or with a leading slash, then press Enter. Middle click the macro to assign a hotkey.

## Build

Fabric Loom 1.9.2, Gradle 8.11.1, Java 21.

```bash
gradle build
```
