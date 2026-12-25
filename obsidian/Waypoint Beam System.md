# Waypoint Beam System (`com.sushifishpirate.sushirpg.waypoint`)

Admin-only **full translucent beacon-style** colored vertical waypoint beams. Normal players can only see the beams; only admins (permission level `GAMEMASTERS`) can create, remove, or list them.

## Full Beam Rendering
- Replaced particle columns with a dedicated lightweight entity: `WaypointBeamEntity` (`sushirpg:waypoint_beam`, `clientTrackingRange(64)`, no gravity, no collision, invulnerable).
- `WaypointBeamRenderer` renders a smooth, fullbright (`0x00F000F0`), 256-block-tall double-layer beam using `RenderTypes.beaconBeam(BEAM_TEX, true)` with a bundled custom texture (`assets/sushirpg/textures/entity/waypoint_beam.png` — smooth 32×32 white translucent horizontal-falloff texture):
  - **Inner bright core** (`0.16` radius, scrolling upward, spinning slowly).
  - **Outer soft wide glow halo** (`0.34` radius, counter-rotating).
- **Frustum culling fix:** Overrode `shouldRender(...)` to return `true` and `getBoundingBoxForCulling(...)` to return a full 256-block-tall `AABB`, preventing the beam from disappearing/reappearing when looking up or down.

## Commands (`/sushirpg waypoint`)
- `/sushirpg waypoint create <name> <color>` — creates a full beam at your current position (`green`, `red`, `blue`, `aqua`, `cyan`, `yellow`, `gold`, `orange`, `purple`, `pink`, `white`, or hex like `#55FF55`).
- `/sushirpg waypoint remove <name>` — removes a waypoint and discards its beam entity (tab-completed).
- `/sushirpg waypoint list` — lists all waypoints with coordinates, color, and visibility mode (`[GLOBAL]` / `[PER-PLAYER]`).

## Persistence
- Saved at runtime to `config/sushirpg_waypoints.json` (and loads bundled `data/sushirpg/waypoints.json` if present).
- On `SERVER_STARTED`, all saved global beams are spawned automatically.
