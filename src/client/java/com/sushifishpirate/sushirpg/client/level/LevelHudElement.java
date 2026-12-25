package com.sushifishpirate.sushirpg.client.level;

import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Custom HUD element rendering the player's Level badge and XP progress bar
 * in the top-left corner of the screen.
 *
 * Visually inspired by sleek RPG interfaces:
 * - A golden hexagonal badge containing the player's level number
 * - An attached capsule progress bar tracking custom XP with smooth glide interpolation
 */
public class LevelHudElement implements HudElement {

    private static final int BADGE_X = 10;
    private static final int BADGE_Y = 10;
    private static final int BADGE_W = 28;
    private static final int BADGE_H = 28;

    private static final int BAR_OFFSET_X = 22;
    private static final int BAR_OFFSET_Y = 5;
    private static final int BAR_W = 120;
    private static final int BAR_H = 18;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || IntroManager.isActive() || mc.debugEntries.isOverlayVisible()) {
            return;
        }

        float deltaSeconds = Math.min(0.1f, deltaTracker.getRealtimeDeltaTicks() / 20.0f);
        float progress = ClientLevelManager.updateAndGetDisplayedProgress(deltaSeconds);
        float pulse = ClientLevelManager.levelUpPulse();

        Font font = mc.font;
        int barX0 = BADGE_X + BAR_OFFSET_X;
        int barY0 = BADGE_Y + BAR_OFFSET_Y;
        int barX1 = barX0 + BAR_W;
        int barY1 = barY0 + BAR_H;

        // 1. Draw XP progress bar background & border
        drawBarBackground(graphics, barX0, barY0, barX1, barY1, pulse);

        // 2. Draw XP fill inside bar
        drawBarProgress(graphics, barX0, barY0, barX1, barY1, progress);

        // 3. Draw XP text inside bar
        drawBarText(graphics, font, barX0, barY0, barX1, barY1);

        // 4. Draw Hexagonal Level Badge over the bar left edge
        drawBadge(graphics, font, BADGE_X, BADGE_Y, BADGE_W, BADGE_H, pulse);
    }

    private void drawBarBackground(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float pulse) {
        int trayColor = 0xDD0B0F19; // Deep dark navy/obsidian
        int borderColor = pulse > 0.0f
                ? lerpColor(0xFFD4A017, 0xFFFFFBEB, pulse)
                : 0xFFB4831B; // Warm antique gold

        // Tray fill
        graphics.fill(x0 + 4, y0 + 1, x1 - 3, y1 - 1, trayColor);
        graphics.fill(x1 - 3, y0 + 2, x1 - 1, y1 - 2, trayColor);

        // Top & bottom borders
        graphics.fill(x0 + 4, y0, x1 - 3, y0 + 1, borderColor);
        graphics.fill(x0 + 4, y1 - 1, x1 - 3, y1, borderColor);

        // Right rounded end cap
        graphics.fill(x1 - 3, y0 + 1, x1 - 1, y0 + 2, borderColor);
        graphics.fill(x1 - 1, y0 + 2, x1, y1 - 2, borderColor);
        graphics.fill(x1 - 3, y1 - 2, x1 - 1, y1 - 1, borderColor);
    }

    private void drawBarProgress(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float progress) {
        if (progress <= 0.001f) {
            return;
        }

        int innerX0 = x0 + 6;
        int innerY0 = y0 + 2;
        int innerY1 = y1 - 2;
        int maxInnerW = (x1 - 4) - innerX0;
        int fillW = Math.max(1, Math.min(maxInnerW, Math.round(maxInnerW * progress)));
        int fillX1 = innerX0 + fillW;

        boolean isMax = ClientLevelManager.isMaxLevel();
        int topColor = isMax ? 0xFF34D399 : 0xFFFBBF24;    // Emerald / Radiant Gold
        int bottomColor = isMax ? 0xFF059669 : 0xFFD97706; // Deep Emerald / Warm Amber

        // Smooth gradient fill
        int midY = (innerY0 + innerY1) / 2;
        graphics.fill(innerX0, innerY0, fillX1, midY, topColor);
        graphics.fill(innerX0, midY, fillX1, innerY1, bottomColor);

        // Subtle top glass shine
        graphics.fill(innerX0, innerY0, fillX1, innerY0 + 2, 0x40FFFFFF);

        // Leading edge bright glow line
        int glowColor = isMax ? 0xFFD1FAE5 : 0xFFFFFBEB;
        graphics.fill(fillX1 - 1, innerY0, fillX1, innerY1, glowColor);
    }

    private void drawBarText(GuiGraphicsExtractor graphics, Font font, int x0, int y0, int x1, int y1) {
        String text;
        int color;
        if (ClientLevelManager.isMaxLevel()) {
            text = "MAX LEVEL";
            color = 0xFFFCD34D;
        } else {
            text = ClientLevelManager.currentXp() + " / " + ClientLevelManager.requiredXp() + " XP";
            color = 0xFFF8FAFC;
        }

        // Center text in visible section of the bar
        int centerX = x0 + 12 + (x1 - (x0 + 12)) / 2;
        int centerY = y0 + (y1 - y0 - font.lineHeight) / 2 + 1;
        graphics.centeredText(font, text, centerX, centerY, color);
    }

    private void drawBadge(GuiGraphicsExtractor graphics, Font font, int x0, int y0, int w, int h, float pulse) {
        int borderColor = pulse > 0.0f
                ? lerpColor(0xFFF5B726, 0xFFFFFFFF, pulse)
                : 0xFFF5B726; // Bright golden amber

        int bodyTop = 0xFFF59E0B;
        int bodyBottom = 0xFFB45309;

        // Draw hexagonal pointy badge layer by layer
        for (int y = 0; y < h; y++) {
            float distFromCenter = Math.abs(y - (h / 2.0f));
            int indent = (int) Math.round(distFromCenter * 0.46f);
            int rx0 = x0 + indent;
            int rx1 = x0 + w - indent;

            int bodyColor = y < h / 2 ? bodyTop : bodyBottom;
            graphics.fill(rx0 + 1, y0 + y, rx1 - 1, y0 + y + 1, bodyColor);

            // Left and right border points
            graphics.fill(rx0, y0 + y, rx0 + 1, y0 + y + 1, borderColor);
            graphics.fill(rx1 - 1, y0 + y, rx1, y0 + y + 1, borderColor);
        }

        // Top & bottom horizontal border lines
        int topIndent = (int) Math.round((h / 2.0f) * 0.46f);
        graphics.fill(x0 + topIndent, y0, x0 + w - topIndent, y0 + 1, borderColor);
        graphics.fill(x0 + topIndent, y0 + h - 1, x0 + w - topIndent, y0 + h, borderColor);

        // "LVL" subtitle tag
        graphics.pose().pushMatrix();
        float scale = 0.55f;
        float tagX = (x0 + w / 2.0f) / scale;
        float tagY = (y0 + 4.0f) / scale;
        graphics.pose().scale(scale, scale);
        graphics.centeredText(font, "LVL", Math.round(tagX), Math.round(tagY), 0xFFFEF3C7);
        graphics.pose().popMatrix();

        // Big level number
        String levelStr = String.valueOf(ClientLevelManager.level());
        graphics.pose().pushMatrix();
        float numScale = 1.25f;
        float numX = (x0 + w / 2.0f) / numScale;
        float numY = (y0 + 11.5f) / numScale;
        graphics.pose().scale(numScale, numScale);
        graphics.centeredText(font, levelStr, Math.round(numX), Math.round(numY), 0xFFFFFFFF);
        graphics.pose().popMatrix();
    }

    private static int lerpColor(int c0, int c1, float t) {
        int a0 = (c0 >> 24) & 0xFF, r0 = (c0 >> 16) & 0xFF, g0 = (c0 >> 8) & 0xFF, b0 = c0 & 0xFF;
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a = Math.round(a0 + (a1 - a0) * t);
        int r = Math.round(r0 + (r1 - r0) * t);
        int g = Math.round(g0 + (g1 - g0) * t);
        int b = Math.round(b0 + (b1 - b0) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
