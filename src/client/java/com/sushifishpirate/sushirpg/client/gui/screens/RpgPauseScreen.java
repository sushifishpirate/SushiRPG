package com.sushifishpirate.sushirpg.client.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.level.ClientLevelManager;
import com.sushifishpirate.sushirpg.client.quest.ClientQuestManager;
import com.sushifishpirate.sushirpg.network.SyncQuestPayload;
import java.util.List;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * Authentic Japanese Fantasy Shrine Custom-GUI In-Game Pause Menu for SushiRPG.
 *
 * Modeled after the iconic server GUI reference screens:
 * - Deluxe 3D SushiRPG Golden Logo on top of an ornate Japanese Shrine Pagoda Roof
 * - Centered vertical menu rig with crimson lacquer & gold filigree buttons
 * - Top wide button: "RESUME ADVENTURE"
 * - 2-Column middle buttons:
 *     Row 1: [ World Options ]  [ Settings & Audio ]
 *     Row 2: [ Active Quests ]  [ Community / Help ]
 * - Bottom wide button: "SAVE & EXIT TO TITLE"
 * - Hanging crimson swallowtail flags on left & right flanks
 * - Iron chain links connecting to the Bottom Shrine Placard
 * - Bottom Placard displaying 2D player skin portrait, Level/Status, and Discord info
 * - Animated hanging red paper lanterns on bottom left and right
 * - Live real-time world rendering ("No Pause") with ambient drifting sakura petals & embers
 */
public class RpgPauseScreen extends PauseScreen {

    private static final Identifier LOGO_DELUXE = Sushirpg.id("textures/gui/title/logo_sushirpg_deluxe.png");
    private static final Identifier SHRINE_ROOF = Sushirpg.id("textures/gui/pause/shrine_header_roof.png");
    private static final Identifier BTN_WIDE_NORM = Sushirpg.id("textures/gui/pause/shrine_btn_wide_norm.png");
    private static final Identifier BTN_WIDE_HOVER = Sushirpg.id("textures/gui/pause/shrine_btn_wide_hover.png");
    private static final Identifier BTN_HALF_NORM = Sushirpg.id("textures/gui/pause/shrine_btn_half_norm.png");
    private static final Identifier BTN_HALF_HOVER = Sushirpg.id("textures/gui/pause/shrine_btn_half_hover.png");
    private static final Identifier SIDE_FLAG = Sushirpg.id("textures/gui/pause/shrine_side_flag.png");
    private static final Identifier CHAIN_LINK = Sushirpg.id("textures/gui/pause/shrine_chain_link.png");
    private static final Identifier BOTTOM_PLACARD = Sushirpg.id("textures/gui/pause/shrine_bottom_placard.png");
    private static final Identifier LANTERN = Sushirpg.id("textures/gui/pause/shrine_lantern.png");

    private static final int EMBER_COUNT = 36;
    private int tickCount = 0;

    // Drifting Sakura Petals & Embers
    private final float[] emberX = new float[EMBER_COUNT];
    private final float[] emberY = new float[EMBER_COUNT];
    private final float[] emberSpeedY = new float[EMBER_COUNT];
    private final float[] emberDrift = new float[EMBER_COUNT];
    private final float[] emberPhase = new float[EMBER_COUNT];

    // Button Geometry & Hover State
    // 0 = Resume Adventure (wide)
    // 1 = World Options (half left)
    // 2 = Settings & Audio (half right)
    // 3 = Active Quests (half left)
    // 4 = Community & Help (half right)
    // 5 = Save & Exit to Title (wide)
    private int hoveredButton = -1;
    private final int[] btnX = new int[6];
    private final int[] btnY = new int[6];
    private final int[] btnW = new int[6];
    private final int[] btnH = new int[6];

    private String notificationMessage = null;
    private int notificationTicks = 0;

    public RpgPauseScreen(boolean showPauseMenu) {
        super(showPauseMenu);

        Random rnd = new Random(8888L);
        for (int i = 0; i < EMBER_COUNT; i++) {
            emberX[i] = rnd.nextFloat();
            emberY[i] = rnd.nextFloat();
            emberSpeedY[i] = 0.20f + rnd.nextFloat() * 0.45f;
            emberDrift[i] = 0.02f + rnd.nextFloat() * 0.04f;
            emberPhase[i] = rnd.nextFloat() * 6.28f;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Live "No Pause" gameplay
    }

    @Override
    protected void init() {
        this.clearWidgets();
    }

    @Override
    public void tick() {
        super.tick();
        tickCount++;
        if (notificationTicks > 0) {
            notificationTicks--;
            if (notificationTicks == 0) {
                notificationMessage = null;
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Deep twilight ambient dimming so live world gameplay remains clearly visible
        graphics.fill(0, 0, width, height, 0x88050810);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        float tick = tickCount + partialTick;

        // 1. Ambient Floating Sakura Petals & Embers
        drawAmbientParticles(g, tick);

        // 2. Compute Centered Coordinates
        int cx = width / 2;

        int wideBtnW = 240;
        int wideBtnH = 26;
        int halfBtnW = 116;
        int halfBtnH = 24;
        int gap = 8;
        int rowGap = 4;

        int roofW = 280;
        int roofH = 38;
        int placardW = 256;
        int placardH = 60;

        // Total menu rig height:
        // logo (90) + roof (38) + topBtn (26) + midRow1 (24) + midRow2 (24) + botBtn (26) + chains (10) + placard (60)
        int logoW = 215;
        int logoH = (int) (logoW * (544.0f / 1300.0f)); // approx 90px

        int totalRigH = logoH + 6 + roofH + 6 + wideBtnH + rowGap + halfBtnH + rowGap + halfBtnH + rowGap + wideBtnH + 10 + placardH;
        int startY = Math.max(6, (height - totalRigH) / 2);

        // A. DELUXE SUSHI RPG LOGO (Brought up slightly with generous breathing room)
        int logoX = cx - logoW / 2;
        int logoY = startY;
        g.blit(LOGO_DELUXE, logoX, logoY, logoX + logoW, logoY + logoH, 0.0f, 1.0f, 0.0f, 1.0f);

        // B. SHRINE PAGODA ROOF (Sits cleanly right beneath the logo)
        int roofX = cx - roofW / 2;
        int roofY = logoY + logoH - 4;
        g.blit(SHRINE_ROOF, roofX, roofY, roofX + roofW, roofY + roofH, 0.0f, 1.0f, 0.0f, 1.0f);

        // C. BUTTONS ASSEMBLY
        int curY = roofY + roofH - 4;
        hoveredButton = -1;

        // Button 0: RESUME ADVENTURE (Wide Top)
        btnX[0] = cx - wideBtnW / 2;
        btnY[0] = curY;
        btnW[0] = wideBtnW;
        btnH[0] = wideBtnH;
        drawWideButton(g, 0, "✦  RESUME ADVENTURE  ✦", mouseX, mouseY);

        curY += wideBtnH + rowGap;

        // Button 1: WORLD OPTIONS (Half Left)
        btnX[1] = cx - wideBtnW / 2;
        btnY[1] = curY;
        btnW[1] = halfBtnW;
        btnH[1] = halfBtnH;
        drawHalfButton(g, 1, "World Options", mouseX, mouseY);

        // Button 2: SETTINGS & AUDIO (Half Right)
        btnX[2] = cx - wideBtnW / 2 + halfBtnW + gap;
        btnY[2] = curY;
        btnW[2] = halfBtnW;
        btnH[2] = halfBtnH;
        drawHalfButton(g, 2, "Settings & Audio", mouseX, mouseY);

        curY += halfBtnH + rowGap;

        // Button 3: ACTIVE QUESTS (Half Left)
        btnX[3] = cx - wideBtnW / 2;
        btnY[3] = curY;
        btnW[3] = halfBtnW;
        btnH[3] = halfBtnH;
        drawHalfButton(g, 3, "Quest Log", mouseX, mouseY);

        // Button 4: COMMUNITY / HELP (Half Right)
        btnX[4] = cx - wideBtnW / 2 + halfBtnW + gap;
        btnY[4] = curY;
        btnW[4] = halfBtnW;
        btnH[4] = halfBtnH;
        drawHalfButton(g, 4, "Discord Server", mouseX, mouseY);

        curY += halfBtnH + rowGap;

        // Button 5: SAVE & EXIT TO TITLE (Wide Bottom)
        btnX[5] = cx - wideBtnW / 2;
        btnY[5] = curY;
        btnW[5] = wideBtnW;
        btnH[5] = wideBtnH;
        drawWideButton(g, 5, "Save & Exit to Title", mouseX, mouseY);

        // D. HANGING CRIMSON SIDE FLAGS
        int flagW = 16;
        int flagH = 34;
        int flagLeftX = cx - wideBtnW / 2 - flagW - 3;
        int flagRightX = cx + wideBtnW / 2 + 3;
        int flagY = btnY[1] + 4;
        g.blit(SIDE_FLAG, flagLeftX, flagY, flagLeftX + flagW, flagY + flagH, 0.0f, 1.0f, 0.0f, 1.0f);
        g.blit(SIDE_FLAG, flagRightX, flagY, flagRightX + flagW, flagY + flagH, 0.0f, 1.0f, 0.0f, 1.0f);

        // E. HANGING CHAINS
        int chainW = 6;
        int chainH = 14;
        int chainY = btnY[5] + wideBtnH - 2;
        int chainLeftX = cx - 64;
        int chainRightX = cx + 58;
        g.blit(CHAIN_LINK, chainLeftX, chainY, chainLeftX + chainW, chainY + chainH, 0.0f, 1.0f, 0.0f, 1.0f);
        g.blit(CHAIN_LINK, chainRightX, chainY, chainRightX + chainW, chainY + chainH, 0.0f, 1.0f, 0.0f, 1.0f);

        // F. BOTTOM SHUTTER / PLACARD BANNER
        int placardX = cx - placardW / 2;
        int placardY = chainY + chainH - 4;
        g.blit(BOTTOM_PLACARD, placardX, placardY, placardX + placardW, placardY + placardH, 0.0f, 1.0f, 0.0f, 1.0f);

        // Draw Player Head Avatar in Left Frame Box
        drawPlayerAvatar(g, placardX + 16, placardY + 14, 32);

        // Draw Placard Information Text
        int textLeft = placardX + 56;
        Component welcomeComp = Component.literal("WELCOME TO SUSHIRPG")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        g.text(this.font, welcomeComp, textLeft, placardY + 13, 0xFFFFE082, true);

        String playerName = this.minecraft.player != null ? this.minecraft.player.getName().getString() : "Hero";
        int playerLevel = ClientLevelManager.level();
        Component statusComp = Component.literal(playerName + "  •  Level " + playerLevel + " Adventurer")
                .withStyle(ChatFormatting.WHITE);
        g.text(this.font, statusComp, textLeft, placardY + 26, 0xFFEEEEEE, true);

        // Active Quest or Notification
        if (notificationMessage != null) {
            Component notif = Component.literal("✔ " + notificationMessage).withStyle(ChatFormatting.GREEN);
            g.text(this.font, notif, textLeft, placardY + 39, 0xFF81C784, true);
        } else {
            List<SyncQuestPayload.QuestEntry> quests = ClientQuestManager.getActiveQuests();
            String questLine = (!quests.isEmpty())
                    ? "Quest: " + quests.get(0).title()
                    : "Community & Updates: /discord";
            if (questLine.length() > 32) questLine = questLine.substring(0, 29) + "...";
            Component questComp = Component.literal(questLine).withStyle(ChatFormatting.AQUA);
            g.text(this.font, questComp, textLeft, placardY + 39, 0xFF80DEEA, true);
        }

        // G. HANGING LANTERNS (With gentle sway animation)
        float sway = (float) Math.sin(tick * 0.06f) * 2.0f;
        int lanternW = 22;
        int lanternH = 40;
        int lanternLeftX = placardX - lanternW - 4;
        int lanternRightX = placardX + placardW + 4;
        int lanternY = placardY + 8 + (int) sway;
        g.blit(LANTERN, lanternLeftX, lanternY, lanternLeftX + lanternW, lanternY + lanternH, 0.0f, 1.0f, 0.0f, 1.0f);
        g.blit(LANTERN, lanternRightX, lanternY, lanternRightX + lanternW, lanternY + lanternH, 0.0f, 1.0f, 0.0f, 1.0f);

        // Ambient Lantern Glow halos
        g.fill(lanternLeftX + 5, lanternY + 18, lanternLeftX + 17, lanternY + 30, 0x22FFA000);
        g.fill(lanternRightX + 5, lanternY + 18, lanternRightX + 17, lanternY + 30, 0x22FFA000);
    }

    private void drawWideButton(GuiGraphicsExtractor g, int index, String text, int mouseX, int mouseY) {
        int x = btnX[index];
        int y = btnY[index];
        int w = btnW[index];
        int h = btnH[index];

        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        if (hover) {
            hoveredButton = index;
        }

        Identifier tex = hover ? BTN_WIDE_HOVER : BTN_WIDE_NORM;
        g.blit(tex, x, y, x + w, y + h, 0.0f, 1.0f, 0.0f, 1.0f);

        int textColor = hover ? 0xFFFFEE55 : (index == 0 ? 0xFFFFF59D : 0xFFF5F5F5);
        Component comp = Component.literal(text).withStyle(hover ? ChatFormatting.BOLD : ChatFormatting.RESET);
        g.centeredText(this.font, comp, x + w / 2, y + (h - 8) / 2, textColor);
    }

    private void drawHalfButton(GuiGraphicsExtractor g, int index, String text, int mouseX, int mouseY) {
        int x = btnX[index];
        int y = btnY[index];
        int w = btnW[index];
        int h = btnH[index];

        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        if (hover) {
            hoveredButton = index;
        }

        Identifier tex = hover ? BTN_HALF_HOVER : BTN_HALF_NORM;
        g.blit(tex, x, y, x + w, y + h, 0.0f, 1.0f, 0.0f, 1.0f);

        int textColor = hover ? 0xFFFFEE55 : 0xFFE0E0E0;
        Component comp = Component.literal(text).withStyle(hover ? ChatFormatting.BOLD : ChatFormatting.RESET);
        g.centeredText(this.font, comp, x + w / 2, y + (h - 8) / 2, textColor);
    }

    private void drawPlayerAvatar(GuiGraphicsExtractor g, int x, int y, int size) {
        if (this.minecraft.player == null) return;
        try {
            Identifier skin = this.minecraft.player.getSkin().body().id();
            // Draw Base Head (8..16 x 8..16 on 64x64 skin)
            float u0 = 8.0f / 64.0f;
            float u1 = 16.0f / 64.0f;
            float v0 = 8.0f / 64.0f;
            float v1 = 16.0f / 64.0f;
            g.blit(skin, x, y, x + size, y + size, u0, u1, v0, v1);

            // Draw Hat Layer (40..48 x 8..16 on 64x64 skin)
            float hu0 = 40.0f / 64.0f;
            float hu1 = 48.0f / 64.0f;
            float hv0 = 8.0f / 64.0f;
            float hv1 = 16.0f / 64.0f;
            g.blit(skin, x, y, x + size, y + size, hu0, hu1, hv0, hv1);
        } catch (Throwable ignored) {
        }
    }

    private void drawAmbientParticles(GuiGraphicsExtractor g, float tick) {
        for (int i = 0; i < EMBER_COUNT; i++) {
            float y = height - ((emberY[i] * height + tick * emberSpeedY[i] * 16f) % height);
            float x = (emberX[i] * width + (float) Math.sin(tick * emberDrift[i] + emberPhase[i]) * 22f) % width;
            if (x < 0) x += width;

            float flicker = 0.45f + 0.55f * (float) Math.sin(tick * 0.08f + emberPhase[i]);
            int alpha = Math.round(flicker * 190f);

            int col = (i % 2 == 0) ? 0xFF80AB : 0xFFD54F;
            int sz = (i % 4 == 0) ? 2 : 1;
            g.fill((int) x, (int) y, (int) x + sz, (int) y + sz, (alpha << 24) | col);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        switch (hoveredButton) {
            case 0 -> { // Resume Adventure
                playClickSound(1.1f);
                this.minecraft.gui.setScreen(null);
                return true;
            }
            case 1 -> { // World Options
                playClickSound(1.0f);
                if (this.minecraft.level != null) {
                    this.minecraft.gui.setScreen(new WorldOptionsScreen(this, this.minecraft.level));
                }
                return true;
            }
            case 2 -> { // Settings & Audio
                playClickSound(1.0f);
                this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options));
                return true;
            }
            case 3 -> { // Quest Log
                playClickSound(1.05f);
                List<SyncQuestPayload.QuestEntry> quests = ClientQuestManager.getActiveQuests();
                if (!quests.isEmpty()) {
                    notificationMessage = "Quest: " + quests.get(0).title();
                } else {
                    notificationMessage = "No active quests found!";
                }
                notificationTicks = 100;
                return true;
            }
            case 4 -> { // Discord Server
                playClickSound(1.05f);
                try {
                    this.minecraft.keyboardHandler.setClipboard("https://discord.gg/sushirpg");
                    notificationMessage = "Discord link copied to clipboard!";
                    notificationTicks = 100;
                } catch (Throwable ignored) {
                }
                return true;
            }
            case 5 -> { // Save & Exit to Title
                playClickSound(0.9f);
                this.minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return super.keyPressed(event);
    }

    private void playClickSound(float pitch) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }
}
