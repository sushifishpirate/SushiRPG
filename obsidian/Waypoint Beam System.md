# Waypoint Beam System (`com.sushifishpirate.sushirpg.waypoint`)

Admin-only colored vertical waypoint beams. Normal players can only see the beams; only admins (permission level `GAMEMASTERS`) can create, remove, or list them.

## Commands (`/sushirpg waypoint`)
- `/sushirpg waypoint create <name> <color>` — creates a beam at your current position (`green`, `red`, `blue`, `aqua`, `cyan`, `yellow`, `gold`, `orange`, `purple`, `pink`, `white`, or hex like `#55FF55`).
- `/sushirpg waypoint remove <name>` — removes a waypoint (tab-completed).
- `/sushirpg waypoint list` — lists all waypoints with coordinates, color, and visibility mode (`[GLOBAL]` / `[PER-PLAYER]`).

## Per-Player Quest Beam API
```java
WaypointBeamManager.showForPlayer(player, "adam_quest1");
WaypointBeamManager.hideForPlayer(player, "adam_quest1");
```
- Saved at runtime to `config/sushirpg_waypoints.json` (and loads bundled `data/sushirpg/waypoints.json` if present).
- Renders a 96-block-tall colored vertical beam using `DustParticleOptions` sent per player (`sl.sendParticles(sp, dust, ...)`), so it is fully compatible with shaders and requires no beacon blocks.
