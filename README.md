# Robotic Client (Fabric 1.21.11)

A client-side Fabric mod with a custom animated menu, a movable HUD, many modules and chat emotes.
The mod uses **no mixins**, so it cannot fail to start because of changed Minecraft internals.

## Controls
| Key | Action |
|---|---|
| Right Shift | Open / close the Robotic menu |
| C | Zoom (hold) - rebind in the menu Settings tab |
| B | Emote wheel - rebind in Controls |

## Menu
- Baked background artwork, logo and the **Bebas Neue** font (switch the font off in Settings -> *Custom font*).
- Opening animation (fade + scale + slide), closing animation, slide/fade between tabs.
- The panel is designed for 640x380 and scales down automatically in small windows.
- Sound effects: open/close whoosh + chime, soft hover tick, click, toggle on/off, page turn, HUD editor pick/drop (Settings -> *Menu sounds*).
- The profile name is read from the active Minecraft session.
- Right-click any module in the Modules tab to assign a key that toggles it. Bindings are saved in the client config.

## Modules (21)
**HUD:** FPS, CPS, Cords, Speed, Ping, Clock, Memory, Server, Keystrokes, TNT Countdown, Armor HUD, Potion Effects, Item Counter, Compass, Death Coords
**Utility:** Zoom, FOV Changer, Lightning (brightness), Toggle Sprint, Low Health (red screen edges + heartbeat), Emotes

## HUD editor
Menu -> Home -> *Custom HUD* (or Settings -> *Edit HUD layout*). Drag any element, right click resets one, *Reset all* restores the automatic layout. Positions are saved in `config/robotic-client.json`.

## Emotes
Type a code such as `:heart:`, `:shrug:`, `:tableflip:`, `:gg:` in chat and it turns into a symbol (26 codes, list in the Cosmetics tab). Press B for the emote wheel; use the arrows at the bottom or Left/Right to browse all 26 emotes.

## Build
Use JDK 21 and run `gradle build`. The remapped Fabric mod is written to `build/libs/`.

The cape switch currently controls the menu preview only; it does not add a cape to player models in the world.

## Safety
Modules and HUD elements are wrapped so a bug disables just that module for the session and writes the reason to the game log instead of crashing Minecraft.

## Credits
Font: Bebas Neue, (c) The Bebas Neue Project Authors, SIL Open Font License 1.1 (see `assets/roboticclient/font/FONT-LICENSE.txt`).
