# Built-in Shaders & Iris Dependency

- **Hard Dependency:** Added `"iris": ">=1.12.3"` to `src/main/resources/fabric.mod.json` under `depends`. Installed `iris-fabric-1.12.3+mc26.3.jar` into `Sushi Test/mods/`.
- **Built-in Shader Pack:** Bundled `SuperDuperVanilla.zip` at `src/main/resources/assets/sushirpg/shaderpacks/SuperDuperVanilla.zip` and auto-extracts it into `<gamedir>/shaderpacks/SuperDuperVanilla.zip` if not already present.
- **Join Check (`ShaderPromptManager.java`):** On `ClientPlayConnectionEvents.JOIN`, checks via Iris (`Iris.getIrisConfig()`) whether shaders are enabled with `SuperDuperVanilla`. If not, opens `ShaderPromptScreen` once the world settles (without overwriting other screens like `ClassSelectionScreen`).
- **Prompt UI (`ShaderPromptScreen.java`):** Dark slate & gold RPG panel recommending `SuperDuperVanilla` shaders (High profile) with two side-by-side buttons:
  - Green: **`Yes, Immersive gameplay`** — writes the High profile settings from `SuperDuperVanilla`'s `shaders.properties` into `shaderpacks/SuperDuperVanilla.zip.txt`, updates Iris config (`setShaderPackName`, `setShadersEnabled(true)`, `save`), clears Iris's option queue, and calls `Iris.reload()`.
  - Red: **`No, I have a potato PC`** — closes the prompt and continues loading normally.

## NPC Shading Fix with Shaders (2026-12-19)
- Added `ENTITY_SHADOWS=false` to `HIGH_PROFILE_CONFIG` in `ShaderPromptManager.java` (and active `SuperDuperVanilla.zip.txt`) to prevent black self-shadow stipple artifacts on custom `.bbmodel` NPCs.
- Clamped minimum block/sky light floor to `10` in `AdamRenderer.java` and `SebastianRenderer.java` so both NPCs stay clearly visible under shaders.

## SSAO Stipple Fix (2026-12-19)
- Set `SSAO=false` in `HIGH_PROFILE_CONFIG` (`ShaderPromptManager.java`) and active `SuperDuperVanilla.zip.txt` to eliminate the fuzzy black stipple blobs appearing on Adam, Sebastian, and nearby overlapping edges under SuperDuperVanilla.
