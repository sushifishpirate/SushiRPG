package com.sushifishpirate.sushirpg.client.rpgclass;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.ClassChosenPayload;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import com.sushifishpirate.sushirpg.rpgclass.RpgClassDef;
import com.sushifishpirate.sushirpg.rpgclass.RpgClassRegistry;
import java.util.List;
import java.util.Random;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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
 * AAA RPG Class Selection Screen inspired by classic pixel RPG class menus.
 *
 * Visual Features:
 * - High-resolution custom pixel-art emblems for each class (Warrior broadsword, Archer elven bow, Mage arcane staff, Assassin dual daggers, Tank fortress shield)
 * - Custom signature ability icons in dedicated cards
 * - Single-pass pixel-sharp typography (no blurry double text)
 * - Floating neon tilted diamond frames (matching reference art)
 * - Wooden scroll rod framing with parchment scroll on the left
 * - Upper ribbon banner with class title
 * - Stat rating pips for Defense, Attack, Agility, Support, Range
 * - Weapon display slot and class lore quote
 * - Reliable bottom-left and bottom-right corner navigation arrows with generous hitboxes
 * - Class selection confirmation button with hover effects and audio
 * - Once selected, permanently locked (cannot unselect)
 */
public class ClassSelectionScreen extends Screen {

    private static final Identifier BG_PANORAMA = Sushirpg.id("textures/gui/title/bg_fantasy_panorama.png");

    // Textures for Class Emblems (128x192 PNGs)
    private static final Identifier EMBLEM_WARRIOR = Sushirpg.id("textures/gui/class/emblem_warrior.png");
    private static final Identifier EMBLEM_ARCHER = Sushirpg.id("textures/gui/class/emblem_archer.png");
    private static final Identifier EMBLEM_MAGE = Sushirpg.id("textures/gui/class/emblem_mage.png");
    private static final Identifier EMBLEM_ASSASSIN = Sushirpg.id("textures/gui/class/emblem_assassin.png");
    private static final Identifier EMBLEM_TANK = Sushirpg.id("textures/gui/class/emblem_tank.png");

    // Textures for Class Signature Abilities (64x64 PNGs)
    private static final Identifier ABILITY_WARRIOR = Sushirpg.id("textures/gui/class/ability_warrior.png");
    private static final Identifier ABILITY_ARCHER = Sushirpg.id("textures/gui/class/ability_archer.png");
    private static final Identifier ABILITY_MAGE = Sushirpg.id("textures/gui/class/ability_mage.png");
    private static final Identifier ABILITY_ASSASSIN = Sushirpg.id("textures/gui/class/ability_assassin.png");
    private static final Identifier ABILITY_TANK = Sushirpg.id("textures/gui/class/ability_tank.png");

    private static final int STAR_COUNT = 60;
    private static final int PARTICLE_COUNT = 45;

    // Bottom corner navigation button dimensions
    private static final int CORNER_BTN_W = 88;
    private static final int CORNER_BTN_H = 32;
    private static final int CORNER_MARGIN = 24;

    // Confirm button dimensions
    private static final int CONFIRM_W = 180;
    private static final int CONFIRM_H = 32;

    // Stat bar configurations
    private static final int STAT_MAX = 5;
    private static final int STAT_BOX_W = 12;
    private static final int STAT_BOX_H = 10;
    private static final int STAT_BOX_GAP = 4;

    private final List<RpgClassDef> classes;
    private int currentIndex = 0;
    private int tickCount = 0;

    // Hover state tracking (guarantees clicks always register)
    private boolean hoverPrev = false;
    private boolean hoverNext = false;
    private boolean hoverConfirm = false;

    // Parallax background stars & embers
    private final float[] starX = new float[STAR_COUNT];
    private final float[] starY = new float[STAR_COUNT];
    private final float[] starPhase = new float[STAR_COUNT];
    private final float[] starSpeed = new float[STAR_COUNT];

    private final float[] emberX = new float[PARTICLE_COUNT];
    private final float[] emberY = new float[PARTICLE_COUNT];
    private final float[] emberSpeedY = new float[PARTICLE_COUNT];
    private final float[] emberDrift = new float[PARTICLE_COUNT];
    private final float[] emberPhase = new float[PARTICLE_COUNT];
    private final float[] emberSize = new float[PARTICLE_COUNT];

    public ClassSelectionScreen() {
        super(Component.literal("Choose Your Class"));
        this.classes = RpgClassRegistry.all();

        Random rnd = new Random(1337L);
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = rnd.nextFloat();
            starY[i] = rnd.nextFloat();
            starPhase[i] = rnd.nextFloat() * 6.28f;
            starSpeed[i] = 0.03f + rnd.nextFloat() * 0.05f;
        }
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            emberX[i] = rnd.nextFloat();
            emberY[i] = rnd.nextFloat();
            emberSpeedY[i] = 0.12f + rnd.nextFloat() * 0.35f;
            emberDrift[i] = 0.02f + rnd.nextFloat() * 0.04f;
            emberPhase[i] = rnd.nextFloat() * 6.28f;
            emberSize[i] = rnd.nextFloat() < 0.25f ? 2f : 1f;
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
        // Player cannot dismiss; must choose a class
    }

    @Override
    public void tick() {
        tickCount++;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != 0) {
            return true;
        }

        double mx = event.x();
        double my = event.y();

        if (isOverConfirmButton(mx, my)) {
            confirmSelection();
        } else if (isOverNextArrow(mx, my)) {
            navigateNext();
        } else if (isOverPrevArrow(mx, my)) {
            navigatePrev();
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int kc = event.keycode();
        if (kc == InputConstants.KEY_LEFT || kc == InputConstants.KEY_A) {
            navigatePrev();
        } else if (kc == InputConstants.KEY_RIGHT || kc == InputConstants.KEY_D) {
            navigateNext();
        } else if (kc == InputConstants.KEY_RETURN || kc == InputConstants.KEY_NUMPADENTER || kc == InputConstants.KEY_SPACE) {
            confirmSelection();
        }
        return true;
    }

    private void navigatePrev() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.95f));
        currentIndex = (currentIndex - 1 + classes.size()) % classes.size();
    }

    private void navigateNext() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.15f));
        currentIndex = (currentIndex + 1) % classes.size();
    }

    private void confirmSelection() {
        RpgClassDef cls = classes.get(currentIndex);
        Sushirpg.LOGGER.info("Player confirmed class: {}", cls.rpgClass().name());
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.25f));
        ClientPlayNetworking.send(new ClassChosenPayload(cls.rpgClass().name()));
        // Immediately start the intro with NO delay - skip the network round-trip wait
        // The IntroManager.startImmediate() opens the IntroScreen instantly so
        // the player never sees the world between class selection and intro.
        com.sushifishpirate.sushirpg.client.intro.IntroManager.startImmediate(Minecraft.getInstance());
    }

    // ─── HIT TESTING (WITH GENEROUS PADDING) ───────────────────────────────

    private boolean isOverPrevArrow(double mx, double my) {
        int x0 = CORNER_MARGIN - 8;
        int y0 = height - CORNER_MARGIN - CORNER_BTN_H - 8;
        return mx >= x0 && mx <= x0 + CORNER_BTN_W + 16 && my >= y0 && my <= y0 + CORNER_BTN_H + 16;
    }

    private boolean isOverNextArrow(double mx, double my) {
        int x0 = width - CORNER_MARGIN - CORNER_BTN_W - 8;
        int y0 = height - CORNER_MARGIN - CORNER_BTN_H - 8;
        return mx >= x0 && mx <= x0 + CORNER_BTN_W + 16 && my >= y0 && my <= y0 + CORNER_BTN_H + 16;
    }

    private boolean isOverConfirmButton(double mx, double my) {
        int bx = (width - CONFIRM_W) / 2 - 8;
        int by = height - 52 - 6;
        return mx >= bx && mx <= bx + CONFIRM_W + 16 && my >= by && my <= by + CONFIRM_H + 12;
    }

    // ─── RENDER LOOP ─────────────────────────────────────────────────────

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        try {
            float tick = tickCount + partialTick;
            RpgClassDef cls = classes.get(currentIndex);

            // Update hover flags on every drawn frame with actual mouse coords
            hoverPrev = isOverPrevArrow(mouseX, mouseY);
            hoverNext = isOverNextArrow(mouseX, mouseY);
            hoverConfirm = isOverConfirmButton(mouseX, mouseY);

            // 1. Dynamic background & atmosphere
            drawBackground(g, cls, tick);
            drawStarfield(g, tick);
            drawEmbers(g, cls, tick);

            // 2. Floating tilted neon diamond frames (as in reference art)
            drawFloatingDiamonds(g, cls, tick);

            // 3. Cinematic letterbox bars
            drawLetterbox(g, cls);

            // 4. Central RPG scroll frame with class stats, emblem, and ability
            drawClassBoard(g, cls, tick);

            // 5. Bottom corner custom navigation arrows
            drawCornerArrows(g, cls, tick);

            // 6. Central confirm button
            drawConfirmButton(g, cls, tick);

            // 7. Page indicator dots
            drawPageIndicator(g, cls);

        } catch (RuntimeException e) {
            Sushirpg.LOGGER.error("Class selection rendering error.", e);
        }
    }

    // ─── BACKGROUND ATMOSPHERE ───────────────────────────────────────────

    private void drawBackground(GuiGraphicsExtractor g, RpgClassDef cls, float tick) {
        // Draw cinematic twilight fantasy panorama
        g.blit(BG_PANORAMA, 0, 0, width, height, 0.0f, 1.0f, 0.0f, 1.0f);

        // Soft class accent vignette over background
        int r = (cls.accentColor() >> 16) & 0xFF;
        int gr = (cls.accentColor() >> 8) & 0xFF;
        int b = cls.accentColor() & 0xFF;
        g.fill(0, 0, width, height, 0x66000000);
        g.fill(0, 0, width, height, (0x33 << 24) | (r << 16) | (gr << 8) | b);
    }

    private void drawStarfield(GuiGraphicsExtractor g, float tick) {
        for (int i = 0; i < STAR_COUNT; i++) {
            float twinkle = 0.35f + 0.65f * (float) Math.sin(tick * starSpeed[i] + starPhase[i]);
            int alpha = Math.round(255f * 0.45f * twinkle);
            if (alpha < 10) continue;
            int px = (int) (starX[i] * width);
            int py = (int) (starY[i] * height);
            g.fill(px, py, px + 1, py + 1, (alpha << 24) | 0xDFEEFF);
        }
    }

    private void drawEmbers(GuiGraphicsExtractor g, RpgClassDef cls, float tick) {
        int pr = Math.min(255, ((cls.accentColor() >> 16) & 0xFF) + 60);
        int pg = Math.min(255, ((cls.accentColor() >> 8) & 0xFF) + 60);
        int pb = Math.min(255, (cls.accentColor() & 0xFF) + 60);

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float y = height - ((emberY[i] * height + tick * emberSpeedY[i]) % height);
            float x = emberX[i] * width + (float) Math.sin(tick * emberDrift[i] + emberPhase[i]) * 18f;
            float flicker = 0.4f + 0.6f * (float) Math.sin(tick * 0.08f + emberPhase[i]);
            int alpha = Math.round(255f * 0.45f * flicker);
            if (alpha < 8) continue;
            int size = (int) emberSize[i];
            g.fill((int) x, (int) y, (int) x + size, (int) y + size, (alpha << 24) | (pr << 16) | (pg << 8) | pb);
        }
    }

    // ─── FLOATING NEON DIAMONDS (REFERENCE ART STYLE) ────────────────────

    private void drawFloatingDiamonds(GuiGraphicsExtractor g, RpgClassDef cls, float tick) {
        float bob = (float) Math.sin(tick * 0.04f) * 6f;
        int accent = cls.accentColor();
        int dark = cls.darkAccent();

        // Left diamond pair (intersecting the scroll)
        int leftCenterX = (int) (width * 0.16f);
        int leftCenterY = (int) (height * 0.50f + bob);
        drawRotatedDiamondFrame(g, leftCenterX, leftCenterY, 80, accent, dark, 0.65f);
        drawRotatedDiamondFrame(g, leftCenterX - 24, leftCenterY + 18, 58, dark, accent, 0.45f);

        // Right diamond pair (intersecting ability card)
        int rightCenterX = (int) (width * 0.84f);
        int rightCenterY = (int) (height * 0.52f - bob);
        drawRotatedDiamondFrame(g, rightCenterX, rightCenterY, 84, accent, dark, 0.65f);
        drawRotatedDiamondFrame(g, rightCenterX + 26, rightCenterY + 16, 62, dark, accent, 0.45f);
    }

    private void drawRotatedDiamondFrame(GuiGraphicsExtractor g, int cx, int cy, int radius, int color1, int color2, float alpha) {
        int a = Math.round(alpha * 240);
        if (a < 8) return;

        int c1 = (a << 24) | color1;
        int c2 = (a << 24) | color2;

        for (int thickness = 0; thickness < 3; thickness++) {
            int r = radius - thickness;
            for (int i = 0; i <= r; i++) {
                int col = (i < r / 2) ? c1 : c2;
                g.fill(cx - r + i, cy - i, cx - r + i + 1, cy - i + 1, col);
                g.fill(cx + i, cy - r + i, cx + i + 1, cy - r + i + 1, col);
                g.fill(cx + r - i, cy + i, cx + r - i + 1, cy + i + 1, col);
                g.fill(cx - i, cy + r - i, cx - i + 1, cy + r - i + 1, col);
            }
        }
    }

    private void drawLetterbox(GuiGraphicsExtractor g, RpgClassDef cls) {
        int barH = Math.max(16, Math.round(height * 0.055f));
        g.fill(0, 0, width, barH, 0xF2020408);
        g.fill(0, height - barH, width, height, 0xF2020408);

        int lineCol = (0x99 << 24) | cls.darkAccent();
        g.fill(0, barH - 1, width, barH, lineCol);
        g.fill(0, height - barH, width, height - barH + 1, lineCol);
    }

    // ─── CENTRAL RPG BOARD & SCROLL FRAME ────────────────────────────────

    private void drawClassBoard(GuiGraphicsExtractor g, RpgClassDef cls, float tick) {
        int boardW = Math.min(560, width - 40);
        int boardH = Math.min(290, height - 68);
        int bx = (width - boardW) / 2;
        int by = (height - boardH) / 2 - 14;

        // Top and bottom wooden frame rods
        drawWoodenRods(g, bx - 14, by - 6, boardW + 28, boardH + 12);

        // Board backing
        g.fill(bx, by, bx + boardW, by + boardH, 0xF00A0F1A);

        // Board border
        int borderCol = 0xDE3D2817;
        g.fill(bx, by, bx + boardW, by + 2, borderCol);
        g.fill(bx, by + boardH - 2, bx + boardW, by + boardH, borderCol);
        g.fill(bx, by, bx + 2, by + boardH, borderCol);
        g.fill(bx + boardW - 2, by, bx + boardW, by + boardH, borderCol);

        // Left section (Parchment Scroll): 33% width
        int leftW = Math.min(180, (int) (boardW * 0.33f));
        drawLeftScroll(g, cls, bx + 4, by + 4, leftW - 6, boardH - 8, tick);

        // Right section: Top Ribbon, Stats, Weapons, Quote, Ability
        int rightX = bx + leftW + 6;
        int rightW = boardW - leftW - 12;
        drawRightSection(g, cls, rightX, by + 4, rightW, boardH - 8, tick);
    }

    private void drawWoodenRods(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        int woodDark = 0xF02A180E;
        int woodLight = 0xF04E301D;
        int capColor = 0xF07A4C2E;

        // Top rod
        g.fill(x + 8, y, x + w - 8, y + 6, woodLight);
        g.fill(x + 8, y + 4, x + w - 8, y + 6, woodDark);
        g.fill(x, y - 2, x + 8, y + 8, capColor);
        g.fill(x + w - 8, y - 2, x + w, y + 8, capColor);

        // Bottom rod
        g.fill(x + 8, y + h - 6, x + w - 8, y + h, woodLight);
        g.fill(x + 8, y + h - 2, x + w - 8, y + h, woodDark);
        g.fill(x, y + h - 8, x + 8, y + h + 2, capColor);
        g.fill(x + w - 8, y + h - 8, x + w, y + h + 2, capColor);
    }

    // ─── LEFT PARCHMENT SCROLL & WEAPON EMBLEM ───────────────────────────

    private void drawLeftScroll(GuiGraphicsExtractor g, RpgClassDef cls, int x, int y, int w, int h, float tick) {
        int parchBg = 0xF0C8B896;
        int parchShadow = 0xF0A49070;
        int parchEdge = 0xF06E5B3D;

        // Rolled curl at top of scroll
        g.fill(x + 4, y, x + w - 4, y + 14, parchShadow);
        g.fill(x + 6, y + 2, x + w - 6, y + 10, parchBg);
        g.fill(x + 4, y, x + w - 4, y + 1, parchEdge);
        g.fill(x + 4, y + 13, x + w - 4, y + 14, parchEdge);

        // Red ribbon tied around scroll curl
        int ribbonRed = 0xF0BD2E2E;
        g.fill(x + w / 2 - 8, y - 4, x + w / 2 + 8, y + 16, ribbonRed);
        g.fill(x + w / 2 - 6, y - 6, x + w / 2 + 6, y - 4, 0xF0E74C3C);

        // Scroll paper body
        g.fill(x + 4, y + 14, x + w - 4, y + h - 6, parchBg);
        g.fill(x + w - 8, y + 14, x + w - 4, y + h - 6, parchShadow);
        g.fill(x + 4, y + 14, x + 5, y + h - 6, parchEdge);
        g.fill(x + w - 4, y + 14, x + w - 3, y + h - 6, parchEdge);

        // Bottom scroll edge curl
        g.fill(x + 4, y + h - 6, x + w - 4, y + h - 2, parchShadow);
        g.fill(x + 4, y + h - 3, x + w - 4, y + h - 2, parchEdge);

        // Watermark text in upper left of parchment ("RPG CLASS" - Single-pass clean ink)
        Component watermark = Component.literal("RPG CLASS").withStyle(ChatFormatting.BOLD);
        drawText(g, watermark, x + 10, y + 24, 0.85f, 0x4D3622, false, false);

        // RENDER CUSTOM HIGH-RESOLUTION PIXEL-ART EMBLEM
        Identifier emblemId = getEmblemTexture(cls.rpgClass());
        int emblemW = Math.min(w - 20, 116);
        int emblemH = (int) (emblemW * (192.0f / 128.0f));
        int maxH = h - 65;
        if (emblemH > maxH) {
            emblemH = maxH;
            emblemW = (int) (emblemH * (128.0f / 192.0f));
        }
        int emblemX = x + (w - emblemW) / 2;
        int emblemY = y + 26 + (maxH - emblemH) / 2;

        // Blit emblem texture with correct (u0=0, u1=1, v0=0, v1=1) UV coordinates!
        g.blit(emblemId, emblemX, emblemY, emblemX + emblemW, emblemY + emblemH, 0.0f, 1.0f, 0.0f, 1.0f);

        // Bottom Nameplate Card on Scroll
        int nameCardW = w - 24;
        int nameCardH = 18;
        int nameCardX = x + 12;
        int nameCardY = y + h - 24;
        g.fill(nameCardX, nameCardY, nameCardX + nameCardW, nameCardY + nameCardH, 0xF024180E);
        g.fill(nameCardX, nameCardY, nameCardX + nameCardW, nameCardY + 1, 0xF0D4A017);
        g.fill(nameCardX, nameCardY + nameCardH - 1, nameCardX + nameCardW, nameCardY + nameCardH, 0xF0D4A017);

        // Class Name inside plaque (Crisp Bright Gold, No Double Text)
        Component tag = Component.literal(cls.displayName().toUpperCase()).withStyle(ChatFormatting.BOLD);
        drawText(g, tag, x + w / 2f, nameCardY + nameCardH / 2f, 1.15f, 0xFFE082, true, false);
    }

    private Identifier getEmblemTexture(RpgClass cls) {
        return switch (cls) {
            case WARRIOR -> EMBLEM_WARRIOR;
            case ARCHER -> EMBLEM_ARCHER;
            case MAGE -> EMBLEM_MAGE;
            case ASSASSIN -> EMBLEM_ASSASSIN;
            case TANK -> EMBLEM_TANK;
        };
    }

    private Identifier getAbilityTexture(RpgClass cls) {
        return switch (cls) {
            case WARRIOR -> ABILITY_WARRIOR;
            case ARCHER -> ABILITY_ARCHER;
            case MAGE -> ABILITY_MAGE;
            case ASSASSIN -> ABILITY_ASSASSIN;
            case TANK -> ABILITY_TANK;
        };
    }

    // ─── RIGHT SECTION (RIBBON, STATS, ABILITY, QUOTE) ───────────────────

    private void drawRightSection(GuiGraphicsExtractor g, RpgClassDef cls, int x, int y, int w, int h, float tick) {
        // 1. Top Ribbon Banner with Class Title
        int ribbonH = 30;
        drawRibbonBanner(g, cls, x, y, w, ribbonH);

        // 2. Stats Block (Defense, Attack, Agility, Support, Range)
        int statsY = y + ribbonH + 8;
        drawStatBars(g, cls, x + 4, statsY, w - 8);

        // 3. Playstyle Lore Card (High Contrast Dark Slate Card)
        int quoteY = statsY + 84;
        int quoteH = 42;
        drawParchmentCard(g, x + 4, quoteY, w - 8, quoteH);
        drawWrappedText(g, "\"" + cls.description() + "\"", x + 10, quoteY + 6, w - 20, 0xFFFFFF, true);

        // 4. Armor / Class Signature Ability Card (With Custom Ability Icon)
        int abilY = quoteY + quoteH + 6;
        int abilH = h - (abilY - y);
        drawAbilityCard(g, cls, x + 4, abilY, w - 8, abilH);
    }

    private void drawRibbonBanner(GuiGraphicsExtractor g, RpgClassDef cls, int x, int y, int w, int h) {
        int ribbonRed = 0xF09E2A2B;
        int ribbonBorder = 0xF0D4A017;

        // Ribbon body
        g.fill(x + 14, y, x + w - 14, y + h, ribbonRed);
        g.fill(x + 14, y, x + w - 14, y + 2, ribbonBorder);
        g.fill(x + 14, y + h - 2, x + w - 14, y + h, ribbonBorder);

        // Ribbon dovetail cuts at ends
        g.fill(x, y + 4, x + 14, y + h - 4, 0xF06E1D1E);
        g.fill(x + w - 14, y + 4, x + w, y + h - 4, 0xF06E1D1E);

        // Class Title in golden lettering (Single-pass crisp text)
        Component title = Component.literal(cls.displayName().toUpperCase()).withStyle(ChatFormatting.BOLD);
        drawText(g, title, x + w / 2f, y + h / 2f, 1.55f, 0xFFE082, true, true);
    }

    private void drawStatBars(GuiGraphicsExtractor g, RpgClassDef cls, int x, int y, int w) {
        int rowH = 14;
        drawStatRow(g, "DEFENSE", cls.defense(), cls, x, y);
        drawStatRow(g, "ATTACK", cls.attack(), cls, x, y + rowH);
        drawStatRow(g, "AGILITY", cls.agility(), cls, x, y + rowH * 2);
        drawStatRow(g, "SUPPORT", cls.support(), cls, x, y + rowH * 3);
        drawStatRow(g, "RANGE", cls.range(), cls, x, y + rowH * 4);

        // Weapon indicator (Bold & Clear)
        int weaponY = y + rowH * 5 + 4;
        Component wLabel = Component.literal("WEAPON:").withStyle(ChatFormatting.BOLD);
        drawText(g, wLabel, x + 4, weaponY, 1.0f, 0xFFE082, false, true);
        int labelW = this.font.width(wLabel);
        drawText(g, Component.literal(" " + cls.weapon()).withStyle(ChatFormatting.BOLD), x + 4 + labelW, weaponY, 1.0f, 0xFFFFFF, false, true);
    }

    private void drawStatRow(GuiGraphicsExtractor g, String name, int val, RpgClassDef cls, int x, int y) {
        Component label = Component.literal(name + ":").withStyle(ChatFormatting.BOLD);
        drawText(g, label, x + 4, y + 2, 0.95f, 0xFFFFFF, false, true);

        int barX = x + 82;
        for (int i = 0; i < STAT_MAX; i++) {
            int bx = barX + i * (STAT_BOX_W + STAT_BOX_GAP);
            int by = y + 1;
            if (i < val) {
                // Filled Pip
                g.fill(bx, by, bx + STAT_BOX_W, by + STAT_BOX_H, 0xFF000000 | cls.accentColor());
                // Pip top highlight
                g.fill(bx + 1, by + 1, bx + STAT_BOX_W - 1, by + 3, 0xDEFFFFFF);
            } else {
                // Empty Pip
                g.fill(bx, by, bx + STAT_BOX_W, by + STAT_BOX_H, 0x64141E2A);
                // Pip border
                g.fill(bx, by, bx + STAT_BOX_W, by + 1, 0x8C485A6E);
                g.fill(bx, by + STAT_BOX_H - 1, bx + STAT_BOX_W, by + STAT_BOX_H, 0x8C485A6E);
                g.fill(bx, by, bx + 1, by + STAT_BOX_H, 0x8C485A6E);
                g.fill(bx + STAT_BOX_W - 1, by, bx + STAT_BOX_W, by + STAT_BOX_H, 0x8C485A6E);
            }
        }
    }

    private void drawParchmentCard(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        // Rich dark slate backing
        g.fill(x, y, x + w, y + h, 0xF00D1726);
        int border = 0xF05C4A34;
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);
    }

    private void drawAbilityCard(GuiGraphicsExtractor g, RpgClassDef cls, int x, int y, int w, int h) {
        drawParchmentCard(g, x, y, w, h);

        // Ability Icon Box on the left (Renders actual 64x64 Ability Icon)
        int iconSize = Math.min(46, h - 8);
        int ix = x + 6;
        int iy = y + (h - iconSize) / 2;

        int goldBorder = 0xF0D4A017;
        g.fill(ix, iy, ix + iconSize, iy + iconSize, 0xF01A0E08);
        g.fill(ix, iy, ix + iconSize, iy + 1, goldBorder);
        g.fill(ix, iy + iconSize - 1, ix + iconSize, iy + iconSize, goldBorder);
        g.fill(ix, iy, ix + 1, iy + iconSize, goldBorder);
        g.fill(ix + iconSize - 1, iy, ix + iconSize, iy + iconSize, goldBorder);

        // Blit Custom Ability Icon PNG with correct (0, 1, 0, 1) UV coordinates!
        Identifier abilityId = getAbilityTexture(cls.rpgClass());
        g.blit(abilityId, ix + 2, iy + 2, ix + iconSize - 2, iy + iconSize - 2, 0.0f, 1.0f, 0.0f, 1.0f);

        // Text beside icon: Header + Description
        int textX = ix + iconSize + 10;
        int textW = w - (textX - x) - 8;

        // Signature Ability Name (Crisp Gold)
        Component header = Component.literal("ABILITY: " + cls.abilityName().toUpperCase()).withStyle(ChatFormatting.BOLD);
        drawText(g, header, textX, iy + 2, 1.05f, 0xFFD700, false, true);

        // Ability Description (Single-pass Native 1:1 Scale Crisp Text)
        drawWrappedText(g, cls.abilityDesc(), textX, iy + 15, textW, 0xF0F6FC, true);
    }

    // ─── BOTTOM CORNER CUSTOM NAVIGATION ARROWS ──────────────────────────

    private void drawCornerArrows(GuiGraphicsExtractor g, RpgClassDef cls, float tick) {
        // Bottom-left corner: PREV CLASS
        int prevX0 = CORNER_MARGIN;
        int prevY0 = height - CORNER_MARGIN - CORNER_BTN_H;
        drawCornerButton(g, prevX0, prevY0, CORNER_BTN_W, CORNER_BTN_H, "« PREV", cls, hoverPrev, tick);

        // Bottom-right corner: NEXT CLASS
        int nextX0 = width - CORNER_MARGIN - CORNER_BTN_W;
        int nextY0 = height - CORNER_MARGIN - CORNER_BTN_H;
        drawCornerButton(g, nextX0, nextY0, CORNER_BTN_W, CORNER_BTN_H, "NEXT »", cls, hoverNext, tick);
    }

    private void drawCornerButton(GuiGraphicsExtractor g, int x, int y, int w, int h, String text, RpgClassDef cls, boolean hover, float tick) {
        float pulse = 0.6f + 0.4f * (float) Math.sin(tick * 0.12f);

        // Background
        int bgCol = hover ? 0xF20F243E : 0xDD08101E;
        g.fill(x + 2, y, x + w - 2, y + h, bgCol);
        g.fill(x, y + 2, x + w, y + h - 2, bgCol);

        // Border (accent color with pulse)
        int borderCol = hover ? 0xFFFFFFFF : (Math.round(220 * pulse) << 24) | cls.accentColor();
        g.fill(x + 2, y, x + w - 2, y + 1, borderCol);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, borderCol);
        g.fill(x, y + 2, x + 1, y + h - 2, borderCol);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, borderCol);

        // Chamfered corner pixels
        g.fill(x + 1, y + 1, x + 2, y + 2, borderCol);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, borderCol);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, borderCol);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, borderCol);

        // Text (Crisp 1.15f Scale)
        Component label = Component.literal(text).withStyle(ChatFormatting.BOLD);
        drawText(g, label, x + w / 2f, y + h / 2f, 1.15f, hover ? 0xFFFFFF : 0xCBE8FF, true, false);
    }

    // ─── CONFIRM SELECTION BUTTON ────────────────────────────────────────

    private void drawConfirmButton(GuiGraphicsExtractor g, RpgClassDef cls, float tick) {
        int bx = (width - CONFIRM_W) / 2;
        int by = height - 52;
        boolean hover = hoverConfirm;
        float pulse = 0.5f + 0.5f * (float) Math.sin(tick * 0.12f);

        // Button background
        int bgCol = hover ? 0xF50D243C : 0xEB06101C;
        g.fill(bx + 2, by, bx + CONFIRM_W - 2, by + CONFIRM_H, bgCol);
        g.fill(bx, by + 2, bx + CONFIRM_W, by + CONFIRM_H - 2, bgCol);

        // Border
        int borderCol = hover ? 0xFFFFFFFF : 0xF0000000 | cls.accentColor();
        g.fill(bx + 2, by, bx + CONFIRM_W - 2, by + 1, borderCol);
        g.fill(bx + 2, by + CONFIRM_H - 1, bx + CONFIRM_W - 2, by + CONFIRM_H, borderCol);
        g.fill(bx, by + 2, bx + 1, by + CONFIRM_H - 2, borderCol);
        g.fill(bx + CONFIRM_W - 1, by + 2, bx + CONFIRM_W, by + CONFIRM_H - 2, borderCol);

        // Corner chamfers
        g.fill(bx + 1, by + 1, bx + 2, by + 2, borderCol);
        g.fill(bx + CONFIRM_W - 2, by + 1, bx + CONFIRM_W - 1, by + 2, borderCol);
        g.fill(bx + 1, by + CONFIRM_H - 2, bx + 2, by + CONFIRM_H - 1, borderCol);
        g.fill(bx + CONFIRM_W - 2, by + CONFIRM_H - 2, bx + CONFIRM_W - 1, by + CONFIRM_H - 1, borderCol);

        // Shimmer sweep on hover
        if (hover) {
            float sweep = (tick * 0.07f) % 1.0f;
            int sx = bx + 4 + (int) ((CONFIRM_W - 24) * sweep);
            g.fill(sx, by + CONFIRM_H - 2, sx + 16, by + CONFIRM_H - 1, 0xFFFFFFFF);
        }

        // Label (Crisp & Grand)
        Component label = Component.literal("SELECT CLASS").withStyle(ChatFormatting.BOLD);
        drawText(g, label, bx + CONFIRM_W / 2f, by + CONFIRM_H / 2f, 1.30f, hover ? 0xFFFFFF : 0xD8EDFF, true, false);
    }

    // ─── PAGE INDICATOR DOTS ─────────────────────────────────────────────

    private void drawPageIndicator(GuiGraphicsExtractor g, RpgClassDef cls) {
        int dotSize = 6;
        int dotGap = 10;
        int totalW = classes.size() * dotSize + (classes.size() - 1) * dotGap;
        int startX = (width - totalW) / 2;
        int y = height - 16;

        for (int i = 0; i < classes.size(); i++) {
            int dx = startX + i * (dotSize + dotGap);
            boolean active = (i == currentIndex);
            int color = active ? (0xFF000000 | cls.accentColor()) : 0x55556677;
            g.fill(dx, y, dx + dotSize, y + dotSize, color);
        }
    }

    // ─── TEXT RENDERING HELPERS (SINGLE-PASS, ZERO DOUBLING) ─────────────

    private void drawText(GuiGraphicsExtractor g, Component text, float cx, float cy, float scale, int rgb, boolean centered, boolean shadow) {
        int textW = Math.max(1, this.font.width(text));
        float maxW = width * 0.94f;
        float fitScale = (textW * scale > maxW) ? (maxW / textW) : scale;

        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(fitScale, fitScale);

        int textColor = 0xFF000000 | rgb;

        if (centered) {
            g.centeredText(this.font, text, 0, -(this.font.lineHeight / 2), textColor);
        } else {
            g.text(this.font, text, 0, -(this.font.lineHeight / 2), textColor, shadow);
        }
        g.pose().popMatrix();
    }

    /**
     * Renders word-wrapped text at crisp 1:1 pixel font scale without doubling.
     */
    private void drawWrappedText(GuiGraphicsExtractor g, String text, int x, int y, int maxWidth, int rgb, boolean shadow) {
        int textColor = 0xFF000000 | rgb;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineY = y;
        int lineSpacing = this.font.lineHeight + 2;

        for (String word : words) {
            String test = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(test) > maxWidth && !line.isEmpty()) {
                g.text(this.font, Component.literal(line.toString()), x, lineY, textColor, shadow);
                lineY += lineSpacing;
                line = new StringBuilder(word);
            } else {
                if (!line.isEmpty()) line.append(" ");
                line.append(word);
            }
        }
        if (!line.isEmpty()) {
            g.text(this.font, Component.literal(line.toString()), x, lineY, textColor, shadow);
        }
    }

    private static int clamp255(float v) {
        return Math.max(0, Math.min(255, Math.round(v)));
    }
}
