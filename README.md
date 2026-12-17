# YakovGPT Client

A custom Fabric client for Minecraft 1.21.4.

## Build
- Minecraft 1.21.4
- Fabric Loader 0.16.10+
- Fabric API 0.119.4+1.21.4
- Java 21
- Fabric Loom 1.9.2

Run `./gradlew build`. The mod jar is generated in `build/libs`.

## Controls
- Right Shift: open/close the animated DropDown ClickGUI.
- Right-click a module row: expand/collapse its settings.
- Left-click a module row: toggle it.
- Middle-click a module row: assign a keyboard or mouse bind.
- Left-click a setting: change it; number settings can be dragged.
- Right-click a mode/number setting: previous mode/reset value.
- Click a string setting and type to edit; Enter saves, Escape exits.

## Visuals
- Fullbright: raises client-side world brightness.
- EntityESP: draws outlines around nearby visible players and hostile mobs. The visible-only option is enabled by default; it does not reveal entities through blocks.
- Trails: movement particles with End Rod, Portal, Enchant, or Happy styles.
- ChinaHat: a configurable decorative particle ring above the player's head.
- JumpCircles: emits a configurable particle ring when jumping.
- HitParticles: cosmetic particles when nearby visible entities take damage.

## HUD
- Watermark, ArrayList, CombatInfo, ArmorStatus/ArmorHUD, TotemCounter.
- PotionHUD, Coordinates, MobCounter, TargetHUD.
- Crosshair, Keystrokes, FPS, Ping, Speedometer, Direction, SessionTimer, EntityList, CPS.
- EntityList and TargetHUD show information only; they do not automate attacks or aim.

## Survival and server helpers
- EventHelper periodically sends `/event`.
- AutoInvizka searches the auction for the configured invisibility potion name and only proceeds when it can read an explicit listing price under the configured limit. Server auction layouts may differ and need in-game testing.
- AutoEat, AutoTotem, and AutoSprint.
- Editable command macros for /event, /ah, /ah search Зелье невидимости, /spawn, /warp pvp, and /vote.

The project is developed on the `feature/dropdown-combat-foundation` branch. The default branch is not modified by feature work.
