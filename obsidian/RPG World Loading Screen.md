# RPG World Loading Screen (`RpgLoadingRenderer.java`)

- **3-Image Carousel:** Replaced the old single background with a rotating carousel of the 3 new loading artworks stored in `src/main/resources/assets/sushirpg/textures/gui/loading/` (`loading_1.png`, `loading_2.png`, `loading_3.png`, each `1024×576`).
- **Timing:** Uses `System.currentTimeMillis()` to cycle every **4.5 seconds** smoothly regardless of framerate during world generation.
- **UI Details:**
  - Full-bleed aspect-preserving cover fit with a subtle dark bottom fade.
  - Bottom-left: `Kingdom of Valehart` title + rotating plain-text gameplay tip.
  - Bottom-right: 3 carousel indicator dots + `Loading X%` readout.
  - Bottom edge: thin parchment-gold progress bar.
