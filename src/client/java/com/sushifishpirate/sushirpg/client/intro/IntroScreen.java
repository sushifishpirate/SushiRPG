package com.sushifishpirate.sushirpg.client.intro;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.intro.Backdrop;
import com.sushifishpirate.sushirpg.intro.IntroLine;
import com.sushifishpirate.sushirpg.intro.IntroScene;
import com.sushifishpirate.sushirpg.intro.IntroSequence;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * AAA Cinematic Prologue Screen for SushiRPG.
 *
 * Core Design:
 * - 100% Mod-Asset Cohesion: Uses the official SushiRPG pixel-art pixel panorama (bg_fantasy_panorama.png)
 *   with subtle slow camera panning, gentle atmospheric tinting per scene (Void = dark indigo, Rebirth = golden dawn,
 *   Trials = crimson, Prophecy = twilight cyan).
 * - Multi-layer animated pixel particles: floating sakura blossom petals, golden embers, and distant twinkling stars.
 * - Cinematic 21:9 letterbox bars with golden filigree dividers.
 * - Dialogue banner rendered with smooth gradient falloff and illuminated, perfectly centered subtitles.
 * - Grand Deluxe SushiRPG logo centerpiece on the title card.
 * - Skip Line and Skip All buttons styled with Japanese obsidian & crimson lacquer.
 */
public class IntroScreen extends Screen {

    // 100% Mod-Originated Assets (Pixel Art & Official Panorama)
    private static final Identifier BG_PANORAMA = Sushirpg.id("textures/gui/title/bg_fantasy_panorama.png");
    private static final Identifier BG_VOID = Sushirpg.id("textures/gui/intro/bg_scene_void.png");
    private static final Identifier BG_REBIRTH = Sushirpg.id("textures/gui/intro/bg_scene_rebirth.png");
    private static final Identifier BG_DESTINY = Sushirpg.id("textures/gui/intro/bg_scene_destiny.png");
    private static final Identifier BG_PROPHECY = Sushirpg.id("textures/gui/intro/bg_scene_prophecy.png");

    private static final Identifier LOGO_DELUXE = Sushirpg.id("textures/gui/title/logo_sushirpg_deluxe.png");
    private static final Identifier FILIGREE_DIVIDER = Sushirpg.id("textures/gui/intro/filigree_divider.png");
    private static final Identifier DIALOGUE_BANNER = Sushirpg.id("textures/gui/intro/dialogue_banner.png");

    private static final int SAKURA_COUNT = 32;
    private static final int EMBER_COUNT = 40;
    private static final int STAR_COUNT = 50;

    // Palette
    private static final int GOLD_BRIGHT = 0xFFE082;
    private static final int GOLD_DEEP   = 0xD4A017;
    private static final int GOLD_CORE   = 0xFFFFF0;
    private static final int CYAN_GLOW   = 0x5EEAFF;

    private static final int SKIP_WIDTH = 108;
    private static final int SKIP_HEIGHT = 28;
    private static final int SKIP_MARGIN = 20;

    private static final int SKIPALL_WIDTH = 108;
    private static final int SKIPALL_HEIGHT = 28;

    // Sakura Petals
    private final float[] sakuraX = new float[SAKURA_COUNT];
    private final float[] sakuraY = new float[SAKURA_COUNT];
    private final float[] sakuraSpeedY = new float[SAKURA_COUNT];
    private final float[] sakuraDrift = new float[SAKURA_COUNT];
    private final float[] sakuraPhase = new float[SAKURA_COUNT];
    private final float[] sakuraSize = new float[SAKURA_COUNT];

    // Embers
    private final float[] emberX = new float[EMBER_COUNT];
    private final float[] emberY = new float[EMBER_COUNT];
    private final float[] emberSpeedY = new float[EMBER_COUNT];
    private final float[] emberDriftSpeed = new float[EMBER_COUNT];
    private final float[] emberPhase = new float[EMBER_COUNT];
    private final float[] emberSize = new float[EMBER_COUNT];

    // Stars
    private final float[] starX = new float[STAR_COUNT];
    private final float[] starY = new float[STAR_COUNT];
    private final float[] starSpeed = new float[STAR_COUNT];
    private final float[] starPhase = new float[STAR_COUNT];

    private float lastOverlay = 1.0f;
    private boolean hoveringSkip;
    private boolean hoveringSkipAll;

    public IntroScreen() {
        super(Component.empty());
        Random rnd = new Random(8888L);

        for (int i = 0; i < SAKURA_COUNT; i++) {
            sakuraX[i] = rnd.nextFloat();
            sakuraY[i] = rnd.nextFloat();
            sakuraSpeedY[i] = 0.20f + rnd.nextFloat() * 0.35f;
            sakuraDrift[i] = 0.015f + rnd.nextFloat() * 0.035f;
            sakuraPhase[i] = rnd.nextFloat() * 6.28f;
            sakuraSize[i] = rnd.nextFloat() < 0.35f ? 2.5f : 1.5f;
        }

        for (int i = 0; i < EMBER_COUNT; i++) {
            emberX[i] = rnd.nextFloat();
            emberY[i] = rnd.nextFloat();
            emberSpeedY[i] = 0.25f + rnd.nextFloat() * 0.45f;
            emberDriftSpeed[i] = 0.02f + rnd.nextFloat() * 0.04f;
            emberPhase[i] = rnd.nextFloat() * 6.28f;
            emberSize[i] = rnd.nextFloat() < 0.3f ? 2f : 1f;
        }

        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = rnd.nextFloat();
            starY[i] = rnd.nextFloat();
            starSpeed[i] = 0.04f + rnd.nextFloat() * 0.08f;
            starPhase[i] = rnd.nextFloat() * 6.28f;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        // Player cannot dismiss via Esc; only via Skip button or completion
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == 0) {
            if (lastOverlay > 0.4f) {
                if (hoveringSkipAll || isOverSkipAllButton(event.x(), event.y())) {
                    triggerSkipAll();
                    return true;
                }
                if (hoveringSkip || isOverSkipButton(event.x(), event.y())) {
                    triggerSkip();
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keycode = event.keycode();
        int scancode = event.key();
        if (event.isConfirmation()
                || keycode == InputConstants.KEY_SPACE || keycode == InputConstants.KEY_RETURN
                || keycode == InputConstants.KEY_NUMPADENTER || keycode == InputConstants.KEY_RIGHT
                || scancode == 32 || scancode == 257 || scancode == 335 || scancode == 262) {
            triggerSkip();
        }
        return true;
    }

    private void triggerSkip() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.15f));
        IntroManager.skip(mc);
    }

    private void triggerSkipAll() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.9f));
        IntroManager.skipAll(mc);
    }

    private boolean isOverSkipButton(double x, double y) {
        int x0 = width - SKIP_MARGIN - SKIP_WIDTH;
        int y0 = height - SKIP_MARGIN - SKIP_HEIGHT;
        return x >= x0 && x <= x0 + SKIP_WIDTH && y >= y0 && y <= y0 + SKIP_HEIGHT;
    }

    private boolean isOverSkipAllButton(double x, double y) {
        int x0 = width - SKIP_MARGIN - SKIPALL_WIDTH;
        int y0 = height - SKIP_MARGIN - SKIP_HEIGHT - 6 - SKIPALL_HEIGHT;
        return x >= x0 && x <= x0 + SKIPALL_WIDTH && y >= y0 && y <= y0 + SKIPALL_HEIGHT;
    }

    @Override
    public void removed() {
        IntroManager.onScreenRemoved(this);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        try {
            float tick = IntroManager.elapsedTicks() + partialTick;
            float outroStart = IntroSequence.totalTicks() - IntroSequence.OUTRO_TICKS;

            // 1. Solid black base (prevents world bleed)
            if (tick < outroStart) {
                graphics.fill(0, 0, width, height, 0xFF000000);
            } else {
                float outroProgress = Math.max(0f, (IntroSequence.totalTicks() - tick) / (float) IntroSequence.OUTRO_TICKS);
                int blackAlpha = Math.max(0, Math.min(255, Math.round(outroProgress * 255f)));
                if (blackAlpha > 0) {
                    graphics.fill(0, 0, width, height, (blackAlpha << 24));
                }
            }

            float overlay = IntroSequence.overlayAlpha(tick);
            Backdrop backdrop = IntroSequence.backdropAt(tick);
            lastOverlay = overlay;

            if (overlay <= 0.001f) {
                return;
            }

            // 2. Official Pixel Art Panorama with smooth pan & scene color grading
            drawThematicPanorama(graphics, tick, overlay, backdrop);

            // 3. Multi-layer floating particles (Sakura, Embers, Stars)
            drawAtmosphericParticles(graphics, tick, overlay);

            // 4. Widescreen Letterbox Bars with Gold Filigree Divider
            drawLetterbox(graphics, overlay, backdrop);

            // 5. Narrative Text & Master Title Card
            drawCinematicText(graphics, tick, backdrop);

            // 6. Interactive Skip Buttons
            hoveringSkip = isOverSkipButton(mouseX, mouseY);
            hoveringSkipAll = isOverSkipAllButton(mouseX, mouseY);
            drawSkipButton(graphics, mouseX, mouseY, tick, overlay, backdrop);
            drawSkipAllButton(graphics, mouseX, mouseY, tick, overlay, backdrop);

        } catch (RuntimeException e) {
            Sushirpg.LOGGER.error("Introduction rendering error; aborting intro cleanly.", e);
            IntroManager.requestAbort();
        }
    }

    // ─── OFFICIAL PIXEL ART PANORAMA & SCENE BACKDROPS WITH CAMERA PAN ─────

    private void drawThematicPanorama(GuiGraphicsExtractor graphics, float tick, float overlay, Backdrop backdrop) {
        IntroScene scene = IntroSequence.sceneAt(tick);
        float progress = IntroSequence.sceneProgress(tick);

        // Smooth camera drift (Ken Burns slow pan)
        float zoom = 1.05f + 0.02f * (float) Math.sin(progress * Math.PI);
        float panX = (progress - 0.5f) * 20f;
        float panY = (float) Math.sin(tick * 0.015f) * 4f;

        float drawnW = width * zoom;
        float drawnH = height * zoom;
        float x0 = (width - drawnW) / 2f + panX;
        float y0 = (height - drawnH) / 2f + panY;

        // Select the appropriate atmospheric backdrop per scene
        Identifier bgTexture;
        switch (scene.name()) {
            case "void" -> bgTexture = BG_VOID;
            case "rebirth" -> bgTexture = BG_REBIRTH;
            case "destiny" -> bgTexture = BG_DESTINY;
            case "warning" -> bgTexture = BG_PROPHECY;
            default -> bgTexture = BG_PANORAMA; // Scene 3 (new_world): The Grand Torii Isle Panorama
        }

        graphics.blit(bgTexture, (int) x0, (int) y0, (int) (x0 + drawnW), (int) (y0 + drawnH), 0.0f, 1.0f, 0.0f, 1.0f);

        // Dynamic Color Grading Overlay by Scene Theme
        int tintR, tintG, tintB;
        float tintAlpha;

        switch (scene.name()) {
            case "void" -> {
                tintR = 5; tintG = 4; tintB = 14;
                tintAlpha = 0.35f;
            }
            case "rebirth" -> {
                tintR = 40; tintG = 24; tintB = 8;
                tintAlpha = 0.25f;
            }
            case "destiny" -> {
                tintR = 45; tintG = 8; tintB = 6;
                tintAlpha = 0.25f;
            }
            case "warning" -> {
                tintR = 6; tintG = 18; tintB = 35;
                tintAlpha = 0.30f;
            }
            default -> { // new_world (Legends Isle title card)
                tintR = 10; tintG = 12; tintB = 26;
                tintAlpha = 0.30f;
            }
        }

        int sceneTint = (Math.round(overlay * tintAlpha * 255f) << 24) | (tintR << 16) | (tintG << 8) | tintB;
        graphics.fill(0, 0, width, height, sceneTint);

        // Overall fade-in/fade-out black overlay
        int fadeBlack = Math.round((1.0f - overlay) * 255f);
        if (fadeBlack > 0) {
            graphics.fill(0, 0, width, height, (fadeBlack << 24));
        }
    }

    // ─── PARTICLES (SAKURA, EMBERS, STARS) ───────────────────────────────

    private void drawAtmosphericParticles(GuiGraphicsExtractor graphics, float tick, float overlay) {
        if (overlay < 0.05f) return;

        // 1. Distant Twinkling Stars
        for (int i = 0; i < STAR_COUNT; i++) {
            float twinkle = 0.35f + 0.65f * (float) Math.sin(tick * starSpeed[i] + starPhase[i]);
            int a = Math.round(255f * overlay * twinkle);
            if (a < 12) continue;

            int sx = (int) (starX[i] * width);
            int sy = (int) (starY[i] * height);
            int col = (i % 3 == 0) ? 0xFFE082 : 0xFFFFFF;
            graphics.fill(sx, sy, sx + 1, sy + 1, (a << 24) | col);
        }

        // 2. Floating Sakura Petals
        for (int i = 0; i < SAKURA_COUNT; i++) {
            float y = ((sakuraY[i] * height + tick * sakuraSpeedY[i] * 10f) % (height + 20)) - 10;
            float sway = (float) Math.sin(tick * sakuraDrift[i] + sakuraPhase[i]) * 25f;
            float x = ((sakuraX[i] * width + sway) % width);
            if (x < 0) x += width;

            float pulse = 0.5f + 0.5f * (float) Math.sin(tick * 0.04f + sakuraPhase[i]);
            int a = Math.round(overlay * 200f * pulse);
            if (a < 10) continue;

            int ix = (int) x;
            int iy = (int) y;
            float sz = sakuraSize[i];
            int col = (i % 2 == 0) ? 0xFF80AB : 0xFFF48FB1;

            graphics.fill(ix, iy, (int) (ix + sz), (int) (iy + sz), (a << 24) | col);
        }

        // 3. Golden Sparks / Embers
        for (int i = 0; i < EMBER_COUNT; i++) {
            float y = height - ((emberY[i] * height + tick * emberSpeedY[i] * 12f) % height);
            float sway = (float) Math.cos(tick * emberDriftSpeed[i] + emberPhase[i]) * 18f;
            float x = ((emberX[i] * width + sway) % width);
            if (x < 0) x += width;

            float flicker = 0.45f + 0.55f * (float) Math.sin(tick * 0.08f + emberPhase[i]);
            int a = Math.round(overlay * 210f * flicker);
            if (a < 10) continue;

            int ix = (int) x;
            int iy = (int) y;
            float sz = emberSize[i];
            int col = (i % 2 == 0) ? 0xFFFFD54F : 0xFFFFEE58;

            graphics.fill(ix, iy, (int) (ix + sz), (int) (iy + sz), (a << 24) | col);
        }
    }

    // ─── WIDESCREEN CINEMATIC LETTERBOX ──────────────────────────────────

    private void drawLetterbox(GuiGraphicsExtractor graphics, float overlay, Backdrop backdrop) {
        int barHeight = Math.max(24, Math.round(height * 0.10f));
        int barColor = argb(overlay * 0.98f, 0x020408);

        // Top & Bottom solid black bars
        graphics.fill(0, 0, width, barHeight, barColor);
        graphics.fill(0, height - barHeight, width, height, barColor);

        // Golden Filigree Dividers along the letterbox edges
        int dividerW = Math.min(width, 700);
        int dividerH = 14;
        int dx = (width - dividerW) / 2;

        graphics.blit(FILIGREE_DIVIDER, dx, barHeight - 7, dx + dividerW, barHeight + 7, 0.0f, 1.0f, 0.0f, 1.0f);
        graphics.blit(FILIGREE_DIVIDER, dx, height - barHeight - 7, dx + dividerW, height - barHeight + 7, 0.0f, 1.0f, 0.0f, 1.0f);
    }

    // ─── CINEMATIC TYPOGRAPHY & TITLE CARD ───────────────────────────────

    private void drawCinematicText(GuiGraphicsExtractor graphics, float tick, Backdrop backdrop) {
        for (IntroSequence.ScheduledLine scheduled : IntroSequence.schedule()) {
            IntroLine line = scheduled.line();
            float age = tick - scheduled.startTick();
            if (age < 0 || age > line.durationTicks()) {
                continue;
            }

            float alpha = IntroSequence.lineAlpha(line, age);
            float progress = age / line.durationTicks();
            float floatOffset = (1f - Math.min(1f, age / (float) line.fadeTicks())) * 6f;

            switch (line.style()) {
                case TITLE -> drawMasterTitle(graphics, line.text(), progress, alpha, floatOffset);
                case SUBTITLE -> drawSubtitleBadge(graphics, line.text(), alpha, floatOffset);
                default -> drawNarrativeLine(graphics, line.text(), alpha, floatOffset, backdrop);
            }
        }
    }

    /** Majestic Centerpiece Title Card with Grand Deluxe Logo & Clean Proportional Typography. */
    private void drawMasterTitle(GuiGraphicsExtractor graphics, String title, float progress, float alpha, float floatOffset) {
        float cy = height * 0.46f + floatOffset;
        float midX = width / 2f;

        // 1. Grand Deluxe Mod Logo Centerpiece (Positioned above center with true aspect ratio)
        int logoW = Math.min(width - 60, 360);
        int logoH = Math.round(logoW * (544f / 1300f)); // ~150px
        int lx = (int) (midX - logoW / 2f);
        int ly = (int) (cy - logoH - 15);
        graphics.blit(LOGO_DELUXE, lx, ly, lx + logoW, ly + logoH, 0.0f, 1.0f, 0.0f, 1.0f);

        // 2. Filigree Spine Divider neatly separating the logo and the title text
        int filW = Math.min(width - 80, 380);
        int fx = (int) (midX - filW / 2f);
        graphics.blit(FILIGREE_DIVIDER, fx, (int) cy - 5, fx + filW, (int) cy + 7, 0.0f, 1.0f, 0.0f, 1.0f);

        // 3. Proportional Glowing Gold Title ("LEGENDS ISLE") placed below divider
        float scale = 2.4f * (1f + 0.02f * progress);
        Component text = Component.literal(title).withStyle(ChatFormatting.BOLD);
        float textY = cy + 22f;

        // Outer deep gold halo
        drawText(graphics, text, midX - 1.5f, textY, scale, GOLD_DEEP, alpha * 0.50f);
        drawText(graphics, text, midX + 1.5f, textY, scale, GOLD_DEEP, alpha * 0.50f);
        drawText(graphics, text, midX, textY - 1.5f, scale, GOLD_DEEP, alpha * 0.50f);
        drawText(graphics, text, midX, textY + 1.5f, scale, GOLD_DEEP, alpha * 0.50f);

        // Inner bright gold glow
        drawText(graphics, text, midX - 1f, textY, scale, GOLD_BRIGHT, alpha * 0.85f);
        drawText(graphics, text, midX + 1f, textY, scale, GOLD_BRIGHT, alpha * 0.85f);
        drawText(graphics, text, midX, textY - 1f, scale, GOLD_BRIGHT, alpha * 0.85f);
        drawText(graphics, text, midX, textY + 1f, scale, GOLD_BRIGHT, alpha * 0.85f);

        // Crisp luminous core
        drawText(graphics, text, midX, textY, scale, GOLD_CORE, alpha);
    }

    /** Subtitle card rendered in a sleek translucent golden badge comfortably below the title. */
    private void drawSubtitleBadge(GuiGraphicsExtractor graphics, String subtitle, float alpha, float floatOffset) {
        float cy = height * 0.46f + 54f + floatOffset;
        Component text = Component.literal(subtitle).withStyle(ChatFormatting.ITALIC);
        int textWidth = this.font.width(text);
        float s = 1.25f;
        int badgeW = Math.round(textWidth * s) + 36;
        int badgeH = 20;
        int bx0 = (width - badgeW) / 2;
        int by0 = (int) (cy - badgeH / 2f);

        int bgAlpha = Math.round(alpha * 180f);
        if (bgAlpha > 5) {
            graphics.fill(bx0, by0, bx0 + badgeW, by0 + badgeH, (bgAlpha << 24) | 0x060A14);
            int borderAlpha = Math.round(alpha * 220f);
            int borderColor = (borderAlpha << 24) | GOLD_DEEP;
            graphics.fill(bx0, by0, bx0 + badgeW, by0 + 1, borderColor);
            graphics.fill(bx0, by0 + badgeH - 1, bx0 + badgeW, by0 + badgeH, borderColor);
            graphics.fill(bx0, by0, bx0 + 1, by0 + badgeH, borderColor);
            graphics.fill(bx0 + badgeW - 1, by0, bx0 + badgeW, by0 + badgeH, borderColor);
        }

        drawText(graphics, text, width / 2f, cy, s, GOLD_BRIGHT, alpha);
    }

    /** Narrative story lines with translucent gradient backing and crisp illuminated text. */
    private void drawNarrativeLine(GuiGraphicsExtractor graphics, String lineText, float alpha, float floatOffset, Backdrop backdrop) {
        float cy = height * 0.76f + floatOffset;
        Component text = Component.literal(lineText);

        // 1. Translucent gradient dialogue banner
        int bannerW = Math.min(width - 20, 860);
        int bannerH = 68;
        int bx = (width - bannerW) / 2;
        int by = (int) (cy - bannerH / 2f);
        graphics.blit(DIALOGUE_BANNER, bx, by, bx + bannerW, by + bannerH, 0.0f, 1.0f, 0.0f, 1.0f);

        // 2. Decorative narrator crest
        int glyphAlpha = Math.round(alpha * 220f);
        if (glyphAlpha > 8) {
            Component glyph = Component.literal("✦ ◆ ✦").withStyle(ChatFormatting.BOLD);
            drawText(graphics, glyph, width / 2f, cy - 16f, 1.05f, GOLD_BRIGHT, alpha * 0.85f);
        }

        // 3. Drop shadow for sharp readability
        drawText(graphics, text, width / 2f + 1.5f, cy + 5f + 1.5f, 1.80f, 0x000000, alpha * 0.95f);

        // 4. Soft golden atmospheric glow
        drawText(graphics, text, width / 2f - 1f, cy + 5f, 1.80f, 0xFFE082, alpha * 0.30f);
        drawText(graphics, text, width / 2f + 1f, cy + 5f, 1.80f, 0xFFE082, alpha * 0.30f);

        // 5. Crisp, luminous ivory story text
        drawText(graphics, text, width / 2f, cy + 5f, 1.80f, 0xFFFFFF, alpha);
    }

    // ─── SKIP BUTTONS ────────────────────────────────────────────────────

    private void drawSkipAllButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick, float overlay, Backdrop backdrop) {
        if (overlay < 0.15f) return;

        boolean hover = isOverSkipAllButton(mouseX, mouseY);
        float pulse = 0.5f + 0.5f * (float) Math.sin(tick * 0.12f + 1.5f);

        int x0 = width - SKIP_MARGIN - SKIPALL_WIDTH;
        int y0 = height - SKIP_MARGIN - SKIP_HEIGHT - 6 - SKIPALL_HEIGHT;
        int x1 = x0 + SKIPALL_WIDTH;
        int y1 = y0 + SKIPALL_HEIGHT;

        int bgCol = argb(overlay * (hover ? 0.92f : 0.78f), hover ? 0x3A1010 : 0x1A0808);
        graphics.fill(x0 + 2, y0, x1 - 2, y1, bgCol);
        graphics.fill(x0, y0 + 2, x1, y1 - 2, bgCol);

        int borderCol = argb(overlay * (hover ? 1.0f : 0.65f + 0.20f * pulse), hover ? GOLD_BRIGHT : 0xFF6B6B);
        graphics.fill(x0 + 2, y0, x1 - 2, y0 + 1, borderCol);
        graphics.fill(x0 + 2, y1 - 1, x1 - 2, y1, borderCol);
        graphics.fill(x0, y0 + 2, x0 + 1, y1 - 2, borderCol);
        graphics.fill(x1 - 1, y0 + 2, x1, y1 - 2, borderCol);

        graphics.fill(x0 + 1, y0 + 1, x0 + 2, y0 + 2, borderCol);
        graphics.fill(x1 - 2, y0 + 1, x1 - 1, y0 + 2, borderCol);
        graphics.fill(x0 + 1, y1 - 2, x0 + 2, y1 - 1, borderCol);
        graphics.fill(x1 - 2, y1 - 2, x1 - 1, y1 - 1, borderCol);

        if (hover) {
            float sweepProgress = (tick * 0.08f) % 1.0f;
            int sweepX = (int) (x0 + 4 + (SKIPALL_WIDTH - 24) * sweepProgress);
            graphics.fill(sweepX, y1 - 2, sweepX + 16, y1 - 1, argb(overlay * 0.95f, 0xFFFFFF));
        }

        Component label = Component.literal(hover ? "❯ SKIP ALL ❯❯" : "SKIP ALL ❯❯").withStyle(ChatFormatting.BOLD);
        drawText(graphics, label, x0 + SKIPALL_WIDTH / 2f, y0 + SKIPALL_HEIGHT / 2f, 1.15f, hover ? 0xFFFFFF : 0xFFD4D4, overlay);
    }

    private void drawSkipButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick, float overlay, Backdrop backdrop) {
        if (overlay < 0.15f) return;

        boolean hover = isOverSkipButton(mouseX, mouseY);
        float pulse = 0.5f + 0.5f * (float) Math.sin(tick * 0.12f);

        int x0 = width - SKIP_MARGIN - SKIP_WIDTH;
        int y0 = height - SKIP_MARGIN - SKIP_HEIGHT;
        int x1 = x0 + SKIP_WIDTH;
        int y1 = y0 + SKIP_HEIGHT;

        int bgCol = argb(overlay * (hover ? 0.92f : 0.78f), hover ? 0x0C223A : 0x050E1A);
        graphics.fill(x0 + 2, y0, x1 - 2, y1, bgCol);
        graphics.fill(x0, y0 + 2, x1, y1 - 2, bgCol);

        int borderCol = argb(overlay * (hover ? 1.0f : 0.65f + 0.20f * pulse), hover ? GOLD_BRIGHT : CYAN_GLOW);
        graphics.fill(x0 + 2, y0, x1 - 2, y0 + 1, borderCol);
        graphics.fill(x0 + 2, y1 - 1, x1 - 2, y1, borderCol);
        graphics.fill(x0, y0 + 2, x0 + 1, y1 - 2, borderCol);
        graphics.fill(x1 - 1, y0 + 2, x1, y1 - 2, borderCol);

        graphics.fill(x0 + 1, y0 + 1, x0 + 2, y0 + 2, borderCol);
        graphics.fill(x1 - 2, y0 + 1, x1 - 1, y0 + 2, borderCol);
        graphics.fill(x0 + 1, y1 - 2, x0 + 2, y1 - 1, borderCol);
        graphics.fill(x1 - 2, y1 - 2, x1 - 1, y1 - 1, borderCol);

        if (hover) {
            float sweepProgress = (tick * 0.08f) % 1.0f;
            int sweepX = (int) (x0 + 4 + (SKIP_WIDTH - 24) * sweepProgress);
            graphics.fill(sweepX, y1 - 2, sweepX + 16, y1 - 1, argb(overlay * 0.95f, 0xFFFFFF));
        }

        Component label = Component.literal(hover ? "❯ SKIP INTRO ❯❯" : "SKIP INTRO ❯❯").withStyle(ChatFormatting.BOLD);
        drawText(graphics, label, x0 + SKIP_WIDTH / 2f, y0 + SKIP_HEIGHT / 2f, 1.15f, hover ? 0xFFFFFF : 0xCBEBFF, overlay);
    }

    // ─── UTILITIES ───────────────────────────────────────────────────────

    private void drawText(GuiGraphicsExtractor graphics, Component text, float cx, float cy, float scale, int rgb, float alpha) {
        int a = Math.round(alpha * 255f);
        if (a < 6) return;

        int textW = Math.max(1, this.font.width(text));
        float maxAllowedW = width * 0.88f;
        float fitScale = (textW * scale > maxAllowedW) ? (maxAllowedW / textW) : scale;

        graphics.pose().pushMatrix();
        graphics.pose().translate(cx, cy);
        graphics.pose().scale(fitScale, fitScale);
        graphics.centeredText(this.font, text, 0, -(this.font.lineHeight / 2), (a << 24) | rgb);
        graphics.pose().popMatrix();
    }

    private static int argb(float alpha, int rgb) {
        return (Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f) << 24) | rgb;
    }
}
