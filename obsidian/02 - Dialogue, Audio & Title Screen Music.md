# Dialogue, Audio & Title Screen Music

## Title Screen Music System
- **Disabled Vanilla Music**: `MusicManagerMixin.java` cancels `MusicManager.tick()` everywhere (menus and in-world).
- **Custom Title Screen Playlist** (`TitleMusicManager.java`):
  - Plays 6 instrumental `.ogg` tracks (`Flutey Tail`, `Flutey Tail 2`, `Forgotten Soul`, `Remedy`, `Sinclair`, `Tribal Falacy`) in an infinite shuffled loop without back-to-back repeats while `minecraft.level == null`.
  - Stops automatically when the player joins a world.
- **Bottom-Middle Player UI** (`TitleMusicPlayerOverlay.java` + `RpgTitleScreen.java`):
  - Displays Track Name, `sushifishpirate` in smaller font below it, and clickable **Previous (`|<`)**, **Play/Pause**, and **Next (`>|`)** buttons.

## Voiced NPC Dialogue System
- **Features**:
  - Unskippable (blocks clicks outside the button, key skips, and `Esc`), with a bottom-right **`Skip ▶`** `Button` widget that skips 1 line at a time.
  - Auto-advances when each voice `.ogg` clip finishes.
  - Automatically ducks `SoundSource.MUSIC` volume during dialogue and restores it on close.
  - Uses transparent character portraits (`adam_portrait.png`, `sebastian_portrait.png`).
- **Adam's Dialogue** (`AdamDialogueScreen.java`):
  - 9 voiced lines (`dialogue.adam.1`–`9`).
  - On completion: adds `ADAM_QUEST_1_COMPLETED` tag and force-starts `"A New Beginning"` (`a_new_beginning`).
- **Sebastian's Quest 1 Dialogue** (`SebastianDialogueScreen.java`):
  - 7 voiced lines (`dialogue.sebastian.1`–`7`).
  - Line 2 (`Sebastian_Dialogue_2-_and_adam`) switches speaker to **Adam** with a smooth slide-up + fade-in transition, then switches back to **Sebastian** for lines 3–7.
  - On completion: adds `SEBASTIAN_QUEST_1_COMPLETED` tag.
