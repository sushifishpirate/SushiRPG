# Sushi RPG

A Fabric RPG mod set on **Legends Isle**. Stage 1 contains only the mod foundation and the
reincarnation introduction cutscene. No RPG gameplay systems exist yet.

## Compatibility
- Minecraft 26.3, Fabric Loader >= 0.20.1, Fabric API 0.165.0+26.3 (see `gradle.properties`)
- Java 25 (26.x requires it), Gradle 9.8.0 (`gradle-wrapper.properties`), Fabric Loom 1.19-SNAPSHOT
- 26.x is unobfuscated: official Mojang names, no remapping

## Build
In IntelliJ: set the Project SDK and Gradle JVM to Java 25+, then run the `build` task.
From a terminal: `gradlew build` (if the wrapper scripts are missing, run `gradle wrapper --gradle-version 9.8.0` once).
Run the client with the `runClient` task, a dedicated server with `runServer`.

## Structure
```
src/main/java/com/sushifishpirate/sushirpg/        common code (client AND dedicated server)
  Sushirpg.java                 main entry point
  sound/SushirpgSounds.java     registers narration sound events
  intro/IntroSequence.java      all scenes, text, timing (pure data)
  intro/IntroScene|IntroLine|IntroLineStyle|Backdrop.java
  intro/PlayerIntroData.java    persistent per-player flag
  intro/IntroServerManager.java server authority + restrictions
  network/                      payloads + IntroNetworking
src/client/java/.../client/    client-only code
  SushirpgClient.java           client entry point
  intro/IntroManager.java       client state machine
  intro/IntroScreen.java        cinematic rendering
  intro/NarrationManager.java   sequential voice playback
  intro/IntroClientNetworking.java
src/main/resources/assets/sushirpg/sounds.json
tools/generate_narration.py     voice generation script (Piper + ffmpeg)
docs/NARRATION_MANIFEST.md
```
Existing class names (`Sushirpg`, `SushirpgClient`) were kept from the template instead of renaming to `SushiRPG`.
There is no separate `IntroInputHandler`: see below.

## How the introduction works
1. A player joins. The server checks the persistent `intro_completed` attachment on the player.
   Player data is stored per world, so this is per player and per world; it survives restarts and death.
2. If not completed (and the client has the mod), the server records the player as "in intro" and sends `StartIntroPayload`.
3. The client waits one second, then opens `IntroScreen`. A full-screen screen is what blocks input:
   Minecraft releases all keys and the mouse while a screen is open and restores them when it closes,
   so no global setting is changed. Escape and closing are ignored; the screen does not pause the game.
4. `IntroManager` ticks a timeline from `IntroSequence`, drives text via the screen and queues narration.
5. At the end the screen fades into the world, closes, and the client sends `IntroFinishedPayload`.
6. The server accepts it after a minimal delay (players can skip lines), then marks the player completed.

Server-side restrictions (only for players currently in the intro): no block break/attack/use,
no item use, no entity interaction, no damage, containers are closed, horizontal movement is reset.
Safety: if the client never finishes, the server releases the player after the length + 30 s without
marking it complete. If the player leaves mid-intro, it is not marked complete and plays again next join.
If the screen is replaced by something else it is reopened up to 10 times, then the intro aborts.
A render error aborts the intro instead of crashing.

## Skip button and speed
A custom-drawn **SKIP »** button sits in the bottom-right corner. Each click cuts the current narration and
jumps to the next line; skipping the last line fades out into the world. Space, Enter and Right Arrow
also skip. Pressing plays vanilla's button click sound. Clicks and ignored skips are logged
(`Intro click:` / `Skip ignored`) to help debug. `IntroSequence.SPEED_MULTIPLIER`
(currently 1.5 = 50% faster) scales all delays, durations and fades.

## Narration
See `docs/NARRATION_MANIFEST.md`. Files are not included; run `tools/generate_narration.py`.

## API points to verify on first build (written without the 26.3 jar)
These depend on 26.x signatures that could not be checked offline. If compilation fails, look here first:
- `Screen.keyPressed(KeyEvent)` / `KeyEvent.key()` (skip keys), `SoundEvents.UI_BUTTON_CLICK` with `SimpleSoundInstance.forUI`
- `Screen.mouseClicked(MouseButtonEvent, boolean)` and `MouseButtonEvent.x()/y()/button()` (skip button)
- `Screen.extractRenderState(GuiGraphicsExtractor, int, int, float)`, `graphics.fill/centeredText/pose()`, `Screen.removed()`
- `mc.gui.setScreen(Screen)` (moved off `Minecraft` in 26.x; confirmed missing on `Minecraft` by the first build)
- `SimpleSoundInstance.forUI(SoundEvent, float, float)`, `SoundManager.isActive/stop/play`
- `PayloadTypeRegistry.clientboundPlay()/serverboundPlay()`, `ServerPlayNetworking.Context.player()/server()`
- `ServerGamePacketListenerImpl.teleport(double, double, double, float, float)`, `getPlayer()`
- Fabric callback lambda signatures returning `InteractionResult`
- `AttachmentRegistry.create(Identifier, Consumer<Builder>)` with `persistent(Codec)` and `copyOnDeath()`

## Known limitations
- Not compiled or tested yet (see above). No narration audio shipped.
- Narration plays in the Master sound category (not adjustable via a Voice slider).
- Default Minecraft font only; an elegant fantasy font needs a custom font asset.
- Dropping items / hotbar swaps are not blocked server-side; damage, movement, interaction and containers are.
- A world with several players: each gets an independent intro; leaving mid-intro replays it.

## Stage 1 complete (once verified)  /  Deferred
Done: base mod, persistence, cutscene, narration framework, networking, restrictions.
Deferred: levels/EXP, weapons, armor, monsters, combat, attributes, quests, skills, RPG HUD/menus, bosses, loot.
