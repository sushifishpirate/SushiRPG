# Intro Cutscene, Custom UI & Mixins

## 1. Reincarnation Intro Cutscene (`intro`, `client/intro`, `sound`)
- **Server-Authoritative**: `IntroServerManager.java`, `PlayerIntroData.java`, `IntroNetworking.java`, `StartIntroPayload.java`, `IntroFinishedPayload.java` (validated by elapsed time).
- **Client Cutscene**: `IntroManager.java`, `IntroCutsceneScreen.java`, `IntroSequence.java` with 11 voiced narration lines (`narration.*` in `sounds.json` and `SushirpgSounds.java`).

## 2. Custom Title Screen & Menus (`client/gui`, `mixin/client`)
- **`RpgTitleScreen.java`**: Custom Japanese fantasy night panorama with starfield, player skin widget, and bottom-middle music player (`TitleMusicPlayerOverlay.java`).
- **`RpgPauseScreen.java` & `RpgMenuAtmosphere.java`**: Custom themed pause screen and menu backgrounds (`ScreenBackgroundMixin.java`).
- **`GuiScreenMixin.java` & `LevelLoadingScreenMixin.java`**: Custom screen transitions and loading screen styling.

## 3. Mixins (`mixin` & `mixin/client`)
- **Common (`sushirpg.mixins.json`)**: `ArmorSlotMixin`, `EntityTypeMixin`, `ServerLevelMixin`, `SummonCommandMixin`.
- **Client (`sushirpg.client.mixins.json`)**: `BossHealthOverlayMixin`, `CameraMixin`, `GuiScreenMixin`, `ItemEntityRenderStateMixin`, `ItemEntityRendererMixin`, `LevelLoadingScreenMixin`, `MinecraftMixin`, `MouseHandlerMixin`, `MusicManagerMixin`, `ScreenBackgroundMixin`, `TitleMusicScreenMixin`, `TooltipRarityMixin`, `TooltipRenderUtilMixin`.
