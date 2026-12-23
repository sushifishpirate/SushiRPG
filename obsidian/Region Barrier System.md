# Region Barrier System (`com.sushifishpirate.sushirpg.region`)

A standalone system for named regions that push players back ~5 blocks if they do not meet a hardcoded requirement. Enforced on **all players including opped & creative mode** unless bypass is toggled on.

## Commands (`/sushirpg region`)
- `/sushirpg region wand` — gives the command executor the **Region Barrier Wand** (`sushirpg:region_wand`).
- `/sushirpg region create <name>` — saves the `Pos1`–`Pos2` box as `<name>` and clears the wand selection.
- `/sushirpg region list` — lists all saved regions and their status (`[REQ]` / `[OPEN]`).
- `/sushirpg region remove <name>` — deletes a region (tab-completed).
- `/sushirpg region message <name> <text>` — sets the denial message (`&` color codes supported).
- `/sushirpg region bypass` — toggles region pushback bypass for yourself.

## Custom Wand Behavior
- **Left-click block:** sets `Pos1` (deduped so holding click doesn't spam chat).
- **Right-click block:** sets `Pos2` (deduped so holding click doesn't spam chat).

## Pushback & Requirements
- Regions with **no** entry in `RegionBarrierManager.REQUIREMENTS` now **block entry by default** (pushing everyone back unless they have bypass enabled).
- Add entries to `RegionBarrierManager.REQUIREMENTS` to allow entry once a requirement is met:
```java
RegionBarrierManager.REQUIREMENTS.put("castle_gate", player -> player.entityTags().contains("QUEST_1_COMPLETED"));
```
- Uses `sp.setDeltaMovement(nx * 1.45, 0.35, nz * 1.45)` + `ClientboundSetEntityMotionPacket(sp)` so pushback works even in creative mode / op.
