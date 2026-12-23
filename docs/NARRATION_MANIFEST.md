# Narration manifest

Every file lives in `src/main/resources/assets/sushirpg/sounds/narration/`.
Format: OGG Vorbis, **mono**, 44.1 kHz. Sound events are declared in
`src/main/resources/assets/sushirpg/sounds.json` (category `voice`, streamed) and registered in `SushirpgSounds`.

| File | Sound event | Spoken line | Scene |
|---|---|---|---|
| scene1_void.ogg | sushirpg:narration.scene1_void | Your life has come to an end. | 1 |
| scene2_rebirth_a.ogg | sushirpg:narration.scene2_rebirth_a | But death was not the end of your story. | 2 |
| scene2_rebirth_b.ogg | sushirpg:narration.scene2_rebirth_b | You have been given another chance. | 2 |
| scene3_legends_isle.ogg | sushirpg:narration.scene3_legends_isle | You have been reincarnated into Legends Isle. A world beyond your former life. | 3 |
| scene4_journey.ogg | sushirpg:narration.scene4_journey | In this world, your journey begins anew. | 4 |
| scene4_monsters.ogg | sushirpg:narration.scene4_monsters | Fight monsters. | 4 |
| scene4_experience.ogg | sushirpg:narration.scene4_experience | Earn experience, and grow stronger. | 4 |
| scene4_gear.ogg | sushirpg:narration.scene4_gear | Discover custom weapons, and powerful armor. | 4 |
| scene5_legend.ogg | sushirpg:narration.scene5_legend | Your legend has yet to be written. | 5 |
| scene5_luck.ogg | sushirpg:narration.scene5_luck | Good luck. | 5 |
| scene5_warning.ogg | sushirpg:narration.scene5_warning | And try not to die. | 5 |

**Status: all 11 files generated in `src/main/resources/assets/sushirpg/sounds/narration/`.**
To regenerate or customize voices, run:
```powershell
.\tools\generate_narration.ps1
```
Missing files never crash the mod: the intro logs one warning per file and continues with text.

After adding audio, listen through the intro and tune the `delayTicks` / `durationTicks` values in
`IntroSequence` so text and voice line up (20 ticks = 1 second).
