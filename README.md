# YakovGPT Client

Minecraft **1.21.4** · Fabric · Java 21

## Current foundation
- Fabric client entrypoint and Right Shift ClickGUI binding.
- Module/category registry for Combat, Visuals, Player, HUD and Misc.
- Drop-down style multi-panel ClickGUI with crisp translucent panels, animated-ready accent palette, enabled-state indicators and no forced full-screen blur.
- Left click toggles a module; middle click enters bind mode; press a key or MMB to assign; right click stores the module's expanded state.
- Build uses Fabric Loom 1.9.2 and Java 21.

## Build
```bash
./gradlew build
```

## Important
This commit establishes the compiling-oriented client framework and GUI foundation. Module entries are registered placeholders until their Minecraft event/render implementations and settings are added and verified in subsequent commits.
