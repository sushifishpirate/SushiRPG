package com.sushifishpirate.sushirpg.client.gui.screens;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Grounded, illustrated RPG world loading screen with a carousel of the 3 main loading artworks.
 */
public final class RpgLoadingRenderer {

    private static final Identifier[] SLIDES = {
            Sushirpg.id("textures/gui/loading/loading_1.png"),
            Sushirpg.id("textures/gui/loading/loading_2.png"),
            Sushirpg.id("textures/gui/loading/loading_3.png")
    };
    private static final int BG_W = 1024;
    private static final int BG_H = 576;
    private static final long SLIDE_DURATION_MS = 4500L;

    private static final String[] TIPS = {
            "Speak with Adam in Valehart to begin your first quest.",
            "Sebastian the Master Smith supplies newcomers with Starter Gear.",
            "Press [O] to open your Quest Log and track active chapters.",
            "Goblin Archers fight from range — close the gap or strafe their shots.",
            "Goblin Shamans curse you and heal nearby goblins. Take them out first.",
            "Watch for the Goblin King's roar before he slams the ground."
    };

    private static long startTimeMs = 0L;
    private static float currentProgress = 0.04f;

    private RpgLoadingRenderer() {}

    public static void render(LevelLoadingScreen screen, GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        if (startTimeMs == 0L || now - startTimeMs > 120_000L) {
            startTimeMs = now;
            currentProgress = 0.04f;
        }
        long elapsed = Math.max(0L, now - startTimeMs);

        int w = screen.width;
        int h = screen.height;
        Font font = Minecraft.getInstance().font;

        // 1. Solid dark fallback
        g.fill(0, 0, w, h, 0xFF0A0B0F);

        // 2. Carousel background (cover fit preserving 16:9 aspect)
        int slideIndex = (int) ((elapsed / SLIDE_DURATION_MS) % SLIDES.length);
        Identifier activeTex = SLIDES[slideIndex];

        float scale = Math.max((float) w / BG_W, (float) h / BG_H);
        int drawW = (int) Math.ceil(BG_W * scale);
        int drawH = (int) Math.ceil(BG_H * scale);
        int drawX = (w - drawW) / 2;
        int drawY = (h - drawH) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, activeTex, drawX, drawY, 0, 0, drawW, drawH, BG_W, BG_H);

        // 3. Subtle dark bottom fade for readability
        int fadeH = Math.min(130, h / 2);
        int steps = 16;
        for (int i = 0; i < steps; i++) {
            float t = (float) (i + 1) / steps;
            int alpha = (int) (t * t * 215);
            int y0 = h - fadeH + (i * fadeH) / steps;
            int y1 = h - fadeH + ((i + 1) * fadeH) / steps;
            g.fill(0, y0, w, y1, (alpha << 24) | 0x07080C);
        }
        g.fill(0, 0, w, 24, 0x4407080C);

        // 4. Clean bottom-left location title + tip
        int padX = 28;
        int barH = 4;
        int barY = h - 22;

        String title = "Kingdom of Valehart";
        g.text(font, title, padX, barY - 34, 0xFFF3E7C9, true);

        int tipIndex = (int) ((elapsed / 5500L) % TIPS.length);
        g.text(font, TIPS[tipIndex], padX, barY - 20, 0xFFBFC6D4, true);

        // 5. Carousel indicator dots (bottom-right, above status)
        int dotSize = 5;
        int dotGap = 6;
        int dotsTotalW = SLIDES.length * dotSize + (SLIDES.length - 1) * dotGap;
        int dotStartX = w - padX - dotsTotalW;
        int dotY = barY - 32;
        for (int i = 0; i < SLIDES.length; i++) {
            int dx = dotStartX + i * (dotSize + dotGap);
            int col = (i == slideIndex) ? 0xFFFFE6A0 : 0x66BFC6D4;
            g.fill(dx, dotY, dx + dotSize, dotY + dotSize, col);
        }

        // 6. Bottom-right minimal loading readout
        currentProgress = Math.min(0.98f, currentProgress + 0.004f);
        int pct = Math.min(99, Math.round(currentProgress * 100f));
        String status = "Loading " + pct + "%";
        g.text(font, status, w - padX - font.width(status), barY - 20, 0xFFE6D5A8, true);

        // 7. Thin parchment-gold progress bar across the bottom
        int barW = w - padX * 2;
        g.fill(padX, barY, padX + barW, barY + barH, 0xAA161820);
        int fillW = Math.max(0, Math.min(barW, Math.round(barW * currentProgress)));
        if (fillW > 0) {
            g.fill(padX, barY, padX + fillW, barY + barH, 0xFFE6D5A8);
            g.fill(padX, barY, padX + fillW, barY + 1, 0xFFFFF4D6);
        }
    }
}
