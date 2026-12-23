package com.sushifishpirate.sushirpg.client.gui;

import com.sushifishpirate.sushirpg.client.sound.TitleMusicManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/**
 * Renders the bottom-middle music player widget on menu screens (when not in a world):
 * - Track name
 * - Artist name ("sushifishpirate") in smaller font below it
 * - Previous, Play/Pause, Next buttons
 */
public final class TitleMusicPlayerOverlay {

    private static final int BTN_SIZE = 16;
    private static final int PLAY_BTN_SIZE = 20;
    private static final int BTN_GAP = 10;

    private TitleMusicPlayerOverlay() {
    }

    public static void render(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        int centerX = screenWidth / 2;
        int bottomY = screenHeight - 6;

        // Controls row (bottom-most)
        int controlsCenterY = bottomY - PLAY_BTN_SIZE / 2;
        int playX = centerX - PLAY_BTN_SIZE / 2;
        int playY = controlsCenterY - PLAY_BTN_SIZE / 2;

        int prevX = playX - BTN_GAP - BTN_SIZE;
        int prevY = controlsCenterY - BTN_SIZE / 2;

        int nextX = playX + PLAY_BTN_SIZE + BTN_GAP;
        int nextY = controlsCenterY - BTN_SIZE / 2;

        // Artist name (smaller font) above controls
        String artist = TitleMusicManager.ARTIST;
        float artistScale = 0.75f;
        int artistY = playY - 12;
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, artistY);
        graphics.pose().scale(artistScale, artistScale);
        int artistWidth = font.width(artist);
        graphics.text(font, artist, -artistWidth / 2, 0, 0xFFB8B8C8, true);
        graphics.pose().popMatrix();

        // Track name above artist
        String track = TitleMusicManager.getCurrentTrackName();
        int trackWidth = font.width(track);
        int trackY = artistY - 12;
        graphics.text(font, track, centerX - trackWidth / 2, trackY, 0xFFFFFFFF, true);

        // Previous button (|<)
        boolean hoverPrev = isHovered(mouseX, mouseY, prevX, prevY, BTN_SIZE, BTN_SIZE);
        drawPrevIcon(graphics, prevX, prevY, BTN_SIZE, hoverPrev ? 0xFFFFFFFF : 0xFFD0D0D8);

        // Play / Pause button (circle + icon)
        boolean hoverPlay = isHovered(mouseX, mouseY, playX, playY, PLAY_BTN_SIZE, PLAY_BTN_SIZE);
        int circleBg = hoverPlay ? 0xCC2A2A35 : 0xAA16161E;
        int circleBorder = hoverPlay ? 0xFFFFFFFF : 0xAAFFFFFF;
        drawCircleButton(graphics, playX, playY, PLAY_BTN_SIZE, circleBg, circleBorder);
        if (TitleMusicManager.isPaused()) {
            drawPlayIcon(graphics, playX, playY, PLAY_BTN_SIZE, 0xFFFFFFFF);
        } else {
            drawPauseIcon(graphics, playX, playY, PLAY_BTN_SIZE, 0xFFFFFFFF);
        }

        // Next button (>|)
        boolean hoverNext = isHovered(mouseX, mouseY, nextX, nextY, BTN_SIZE, BTN_SIZE);
        drawNextIcon(graphics, nextX, nextY, BTN_SIZE, hoverNext ? 0xFFFFFFFF : 0xFFD0D0D8);
    }

    public static boolean handleClick(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        int centerX = screenWidth / 2;
        int bottomY = screenHeight - 6;
        int controlsCenterY = bottomY - PLAY_BTN_SIZE / 2;

        int playX = centerX - PLAY_BTN_SIZE / 2;
        int playY = controlsCenterY - PLAY_BTN_SIZE / 2;
        int prevX = playX - BTN_GAP - BTN_SIZE;
        int prevY = controlsCenterY - BTN_SIZE / 2;
        int nextX = playX + PLAY_BTN_SIZE + BTN_GAP;
        int nextY = controlsCenterY - BTN_SIZE / 2;

        if (isHovered((int) mouseX, (int) mouseY, playX, playY, PLAY_BTN_SIZE, PLAY_BTN_SIZE)) {
            playClickSound();
            TitleMusicManager.togglePause();
            return true;
        }
        if (isHovered((int) mouseX, (int) mouseY, prevX, prevY, BTN_SIZE, BTN_SIZE)) {
            playClickSound();
            TitleMusicManager.previous();
            return true;
        }
        if (isHovered((int) mouseX, (int) mouseY, nextX, nextY, BTN_SIZE, BTN_SIZE)) {
            playClickSound();
            TitleMusicManager.next();
            return true;
        }
        return false;
    }

    private static void playClickSound() {
        Minecraft.getInstance().getSoundManager().play(
            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f)
        );
    }

    private static boolean isHovered(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void drawCircleButton(GuiGraphicsExtractor g, int x, int y, int size, int fill, int border) {
        g.fill(x + 2, y + 1, x + size - 2, y + size - 1, fill);
        g.fill(x + 1, y + 2, x + size - 1, y + size - 2, fill);
        // Subtle top/bottom/side border
        g.fill(x + 3, y, x + size - 3, y + 1, border);
        g.fill(x + 3, y + size - 1, x + size - 3, y + size, border);
        g.fill(x, y + 3, x + 1, y + size - 3, border);
        g.fill(x + size - 1, y + 3, x + size, y + size - 3, border);
    }

    private static void drawPlayIcon(GuiGraphicsExtractor g, int x, int y, int size, int color) {
        int cx = x + size / 2 - 2;
        int cy = y + size / 2;
        for (int i = 0; i < 6; i++) {
            int halfH = Math.max(1, 5 - i);
            g.fill(cx + i, cy - halfH, cx + i + 1, cy + halfH + 1, color);
        }
    }

    private static void drawPauseIcon(GuiGraphicsExtractor g, int x, int y, int size, int color) {
        int cx = x + size / 2;
        int cy = y + size / 2;
        g.fill(cx - 4, cy - 4, cx - 1, cy + 5, color);
        g.fill(cx + 1, cy - 4, cx + 4, cy + 5, color);
    }

    private static void drawPrevIcon(GuiGraphicsExtractor g, int x, int y, int size, int color) {
        int cx = x + size / 2;
        int cy = y + size / 2;
        // Vertical bar on left
        g.fill(cx - 5, cy - 4, cx - 3, cy + 5, color);
        // Left-pointing triangle
        for (int i = 0; i < 5; i++) {
            int halfH = i;
            g.fill(cx - 2 + i, cy - halfH, cx - 1 + i, cy + halfH + 1, color);
        }
    }

    private static void drawNextIcon(GuiGraphicsExtractor g, int x, int y, int size, int color) {
        int cx = x + size / 2;
        int cy = y + size / 2;
        // Right-pointing triangle
        for (int i = 0; i < 5; i++) {
            int halfH = 4 - i;
            g.fill(cx - 3 + i, cy - halfH, cx - 2 + i, cy + halfH + 1, color);
        }
        // Vertical bar on right
        g.fill(cx + 3, cy - 4, cx + 5, cy + 5, color);
    }
}
