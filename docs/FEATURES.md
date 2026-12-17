# YakovGPT visual features

Open the ClickGUI with Right Shift. Expand a module with right-click, enable it with left-click, and bind it with middle-click.

## Visual effects

| Module | What it does | Settings |
| --- | --- | --- |
| Fullbright | Client-side brightness boost | Existing module controls |
| EntityESP | Outlines nearby visible players and hostile mobs | Targets, Range |
| Trails | Leaves particles while moving | Style, Density |
| ChinaHat | Creates a decorative particle ring above the player | Style, Radius |
| JumpCircles | Spawns a particle ring when jumping | Style, Size |
| HitParticles | Displays cosmetic particles when a visible nearby entity takes damage | Style |

EntityESP checks line of sight and does not draw entities hidden behind blocks.

## HUD widgets

| Module | What it displays |
| --- | --- |
| Watermark | YakovGPT name and Minecraft version |
| ArrayList | Enabled module list |
| PotionHUD | Active status effects and remaining duration |
| Coordinates | X, Y, Z |
| ArmorHUD / ArmorStatus | Armor durability |
| TotemCounter | Totem count |
| Crosshair | Custom center crosshair |
| Keystrokes | WASD, Space, Shift input state |
| FPS | Current frames per second |
| Ping | Current server latency |
| Speedometer | Horizontal movement speed |
| Direction | Cardinal direction and yaw |
| SessionTimer | Time since client initialization |
| EntityList | Nearby visible players and hostile mobs |
| CPS | Left and right mouse click counts per second |
| TargetHUD | Name, health and distance for the entity under the crosshair |
| MobCounter | Nearby hostile mob count |

## Notes

Particle effects are client-side cosmetics. HUD entity information is informational only. The project does not include automated aiming or attacks.
