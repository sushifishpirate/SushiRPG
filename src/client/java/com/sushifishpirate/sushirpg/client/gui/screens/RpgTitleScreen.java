package com.sushifishpirate.sushirpg.client.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import com.sushifishpirate.sushirpg.Sushirpg;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * AAA Japanese Fantasy RPG Title Screen for SushiRPG.
 *
 * Style:
 * - Full scenic Japanese night panorama (Torii gates, pagodas, floating lanterns, moon)
 * - Drifting animated cherry blossom petals & golden embers
 * - Deluxe 3D RPG Logo (100% STATIC, no bobbing/floating)
 * - Sleek, frameless, minimalist text menu (Galactic Science style)
 * - 3D Player character on the right side with just their name
 */
public class RpgTitleScreen extends TitleScreen {

    private static final Identifier BG_PANORAMA = Sushirpg.id("textures/gui/title/bg_fantasy_panorama.png");
    private static final Identifier LOGO_DELUXE = Sushirpg.id("textures/gui/title/logo_sushirpg_deluxe.png");

    private static final int STAR_COUNT = 80;
    private static final int EMBER_COUNT = 45;

    private int tickCount = 0;

    // Stars
    private final float[] starX = new float[STAR_COUNT];
    private final float[] starY = new float[STAR_COUNT];
    private final float[] starTwinkle = new float[STAR_COUNT];
    private final float[] starPhase = new float[STAR_COUNT];

    // Embers / Petals
    private final float[] emberX = new float[EMBER_COUNT];
    private final float[] emberY = new float[EMBER_COUNT];
    private final float[] emberSpeedY = new float[EMBER_COUNT];
    private final float[] emberDrift = new float[EMBER_COUNT];
    private final float[] emberPhase = new float[EMBER_COUNT];

    // Menu interaction state
    private int hoveredMenuItem = -1;

    // 3D Player Character Widget on the Right
    private PlayerSkinWidget playerSkinWidget;
    private int playerAreaX = 0;
    private int playerAreaY = 0;
    private int playerAreaW = 0;

    // Menu bounds for hit detection
    private final int[] itemY0 = new int[4];
    private final int[] itemH = new int[4];
    private int menuLeftX = 0;
    private int menuWidth = 0;

    public RpgTitleScreen() {
        super(false);

        Random rnd = new Random(7777L);
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = rnd.nextFloat();
            starY[i] = rnd.nextFloat();
            starTwinkle[i] = 0.03f + rnd.nextFloat() * 0.07f;
            starPhase[i] = rnd.nextFloat() * 6.28f;
        }
        for (int i = 0; i < EMBER_COUNT; i++) {
            emberX[i] = rnd.nextFloat();
            emberY[i] = rnd.nextFloat();
            emberSpeedY[i] = 0.25f + rnd.nextFloat() * 0.55f;
            emberDrift[i] = 0.02f + rnd.nextFloat() * 0.04f;
            emberPhase[i] = rnd.nextFloat() * 6.28f;
        }
    }

    @Override
    protected void init() {
        this.clearWidgets();

        // Initialize 3D Player Character Widget
        try {
            com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(
                    this.minecraft.getUser().getProfileId(),
                    this.minecraft.getUser().getName()
            );
            Supplier<PlayerSkin> skinSupplier = this.minecraft.getSkinManager()
                    .createLookup(profile, true);

            int skinW = 120;
            int skinH = 190;
            this.playerSkinWidget = new PlayerSkinWidget(skinW, skinH, this.minecraft.getEntityModels(), skinSupplier);
            this.addRenderableWidget(this.playerSkinWidget);
        } catch (Throwable t) {
            Sushirpg.LOGGER.error("Failed to initialize PlayerSkinWidget", t);
        }
    }

    @Override
    public void tick() {
        super.tick();
        tickCount++;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Suppress default vanilla dirt panorama
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        float tick = tickCount + partialTick;

        // 1. Draw Full Scenic Japanese Fantasy Night Panorama
        g.blit(BG_PANORAMA, 0, 0, width, height, 0.0f, 1.0f, 0.0f, 1.0f);

        // 2. Ambient Floating Embers & Sakura Petals
        drawStarfield(g, tick);
        drawEmbers(g, tick);

        // 3. Soft ambient left vignette to ground the menu typography & eliminate empty space
        int vignetteW = Math.max(280, (int) (width * 0.42f));
        for (int i = 0; i < vignetteW; i += 6) {
            float ratio = 1.0f - (float) i / vignetteW;
            int alpha = (int) (80 * ratio * ratio);
            g.fill(i, 0, Math.min(i + 6, vignetteW), height, (alpha << 24));
        }

        // 4. STATIC Deluxe RPG Logo (NO bobbing animation, 100% static)
        int logoW = Math.min(width - 60, 390);
        int logoH = (int) (logoW * (544.0f / 1300.0f));
        int logoX = (width - logoW) / 2;
        int logoY = Math.max(14, (int) (height * 0.05f));
        g.blit(LOGO_DELUXE, logoX, logoY, logoX + logoW, logoY + logoH, 0.0f, 1.0f, 0.0f, 1.0f);

        // 5. Layout coordinates (Grounded RPG composition)
        int menuStartY = Math.max(logoY + logoH + 22, (int) (height * 0.40f));
        menuLeftX = Math.max(48, (int) (width * 0.10f));
        menuWidth = Math.min(300, (int) (width * 0.36f));

        int skinW = 125;
        int skinH = 195;
        playerAreaW = 150;
        playerAreaX = width - playerAreaW - Math.max(48, (int) (width * 0.10f));
        playerAreaY = height - skinH - 50; // Grounded right on the shoreline/dock

        // 6. Position 3D Player Widget naturally on the right
        if (playerSkinWidget != null) {
            playerSkinWidget.setSize(skinW, skinH);
            playerSkinWidget.setX(playerAreaX + (playerAreaW - skinW) / 2);
            playerSkinWidget.setY(playerAreaY + 16);
        }

        // 7. Draw Scaled Frameless Minimalist Menu Text (Galactic Science style)
        drawMinimalistMenuText(g, menuLeftX, menuStartY, menuWidth, mouseX, mouseY);

        // 8. Draw Player Name, Grounded Shrine Dock & Lanterns on the right
        drawPlayerShowcase(g, playerAreaX, playerAreaY, playerAreaW, skinH, tick);

        // 9. Render ONLY the Player Widget (DO NOT call super.extractRenderState which draws the Minecraft logo)
        if (this.playerSkinWidget != null) {
            this.playerSkinWidget.extractRenderState(g, mouseX, mouseY, partialTick);
        }

        // 10. Bottom Status / Version Footer (No bottom-right prompt)
        drawBottomFooter(g);

        // 11. Title Screen Music Player
        com.sushifishpirate.sushirpg.client.gui.TitleMusicPlayerOverlay.render(g, this.width, this.height, mouseX, mouseY);
    }

    // ─── AMBIENT PARTICLES ──────────────────────────────────────────────────

    private void drawStarfield(GuiGraphicsExtractor g, float tick) {
        for (int i = 0; i < STAR_COUNT; i++) {
            float twinkle = 0.35f + 0.65f * (float) Math.sin(tick * starTwinkle[i] + starPhase[i]);
            int alpha = Math.max(0, Math.min(255, Math.round(twinkle * 220f)));
            int px = (int) (starX[i] * width);
            int py = (int) (starY[i] * height);
            g.fill(px, py, px + 1, py + 1, (alpha << 24) | 0xDFEFFF);
        }
    }

    private void drawEmbers(GuiGraphicsExtractor g, float tick) {
        for (int i = 0; i < EMBER_COUNT; i++) {
            float y = height - ((emberY[i] * height + tick * emberSpeedY[i] * 18f) % height);
            float x = (emberX[i] * width + (float) Math.sin(tick * emberDrift[i] + emberPhase[i]) * 24f) % width;
            if (x < 0) x += width;

            float flicker = 0.45f + 0.55f * (float) Math.sin(tick * 0.08f + emberPhase[i]);
            int alpha = Math.round(flicker * 210f);

            int col = (i % 3 == 0) ? 0xFF80AB : (i % 3 == 1 ? 0xFFD54F : 0xFFAB91);
            int sz = (i % 4 == 0) ? 2 : 1;
            g.fill((int) x, (int) y, (int) x + sz, (int) y + sz, (alpha << 24) | col);
        }
    }

    // ─── FRAMELESS MINIMALIST MENU TEXT (GALACTIC SCIENCE STYLE) ─────────────

    private void drawMinimalistMenuText(GuiGraphicsExtractor g, int x, int startY, int w, int mouseX, int mouseY) {
        hoveredMenuItem = -1;

        String[] labels = {
                "Start Your Adventure",
                "Co-op Realms",
                "Options & Audio",
                "Quit to Desktop"
        };

        float textScale = 1.45f;
        int curY = startY + 6;
        int lineSpacing = 36;

        for (int i = 0; i < labels.length; i++) {
            // Extra vertical gap before "Quit to Desktop"
            if (i == 3) {
                curY += 16;
            }

            int h = (int) (this.font.lineHeight * textScale);
            itemY0[i] = curY - 2;
            itemH[i] = h + 6;

            int rawTextW = this.font.width(labels[i]);
            int scaledTextW = (int) (rawTextW * textScale);

            boolean hover = mouseX >= x - 8 && mouseX <= x + scaledTextW + 30 && mouseY >= itemY0[i] && mouseY <= itemY0[i] + itemH[i];
            if (hover) {
                hoveredMenuItem = i;
            }

            // Draw Scaled Text with Drop Shadow
            g.pose().pushMatrix();
            if (hover) {
                g.pose().translate(x + 6, curY);
                g.pose().scale(textScale, textScale);
                Component hoverText = Component.literal("› " + labels[i]).withStyle(ChatFormatting.GOLD);
                g.text(this.font, hoverText, 0, 0, 0xFFFFEE55, true);
            } else {
                g.pose().translate(x, curY);
                g.pose().scale(textScale, textScale);
                Component normalText = Component.literal(labels[i]);
                g.text(this.font, normalText, 0, 0, 0xFFF5F5F5, true);
            }
            g.pose().popMatrix();

            curY += lineSpacing;
        }
    }

    // ─── 3D PLAYER SHOWCASE (RIGHT SIDE) ────────────────────────────────────

    private void drawPlayerShowcase(GuiGraphicsExtractor g, int x, int y, int w, int skinH, float tick) {
        // Player's Name above head (scaled 1.25x, clean & bold)
        String playerName = Minecraft.getInstance().getUser().getName();
        Component userText = Component.literal(playerName);
        float nameScale = 1.25f;
        int nameW = (int) (this.font.width(userText) * nameScale);
        int nameX = x + (w - nameW) / 2;

        g.pose().pushMatrix();
        g.pose().translate(nameX, y - 6);
        g.pose().scale(nameScale, nameScale);
        g.text(this.font, userText, 0, 0, 0xFFFFF5D6, true);
        g.pose().popMatrix();

        // Grounded Shrine Dock Platform under player's feet
        int feetY = y + 16 + skinH - 3;
        int dockW = w + 26;
        int dockX = x - 13;
        int dockH = 12;

        // Ambient lantern glow reflection
        float pulse = 0.85f + 0.15f * (float) Math.sin(tick * 0.12f);
        int glowA = (int) (55 * pulse);
        g.fill(dockX - 8, feetY, dockX + dockW + 8, feetY + dockH + 6, (glowA << 24) | 0xE68A00);

        // Solid wood dock planks (Mahogany / Redwood tones)
        g.fill(dockX, feetY, dockX + dockW, feetY + 3, 0xFF653A17);       // Top edge bevel
        g.fill(dockX, feetY + 3, dockX + dockW, feetY + dockH, 0xFF351F0D); // Base planking
        g.fill(dockX, feetY + dockH, dockX + dockW, feetY + dockH + 2, 0xFF190F06); // Shadow under dock

        // Gold corner caps
        g.fill(dockX, feetY, dockX + 5, feetY + dockH, 0xFFD4AF37);
        g.fill(dockX + dockW - 5, feetY, dockX + dockW, feetY + dockH, 0xFFD4AF37);

        // Japanese garden lanterns on both corners of the dock
        drawGardenLantern(g, dockX - 4, feetY - 16, pulse);
        drawGardenLantern(g, dockX + dockW - 10, feetY - 16, pulse);
    }

    private void drawGardenLantern(GuiGraphicsExtractor g, int lx, int ly, float pulse) {
        // Wooden lantern cap & base
        g.fill(lx - 1, ly, lx + 15, ly + 2, 0xFF1E1108);      // Roof overhanging
        g.fill(lx + 1, ly + 2, lx + 13, ly + 4, 0xFF351F0D);  // Lantern roof
        g.fill(lx + 1, ly + 14, lx + 13, ly + 16, 0xFF2A180A);// Lantern base

        // Lantern glowing window
        int winAlpha = (int) (220 + 35 * (float) Math.sin(pulse * 6.28f));
        int winCol = (winAlpha << 24) | 0xFFB300;
        int centerCol = (winAlpha << 24) | 0xFFF9C4;
        g.fill(lx + 2, ly + 4, lx + 12, ly + 14, winCol);
        g.fill(lx + 4, ly + 6, lx + 10, ly + 12, centerCol); // Hot flame center

        // Delicate wooden struts
        g.fill(lx + 1, ly + 4, lx + 3, ly + 14, 0xFF1E1108);  // Left strut
        g.fill(lx + 11, ly + 4, lx + 13, ly + 14, 0xFF1E1108);// Right strut
        g.fill(lx + 6, ly + 4, lx + 8, ly + 14, 0x881E1108);  // Center divider
    }

    private void drawBottomFooter(GuiGraphicsExtractor g) {
        int footY = height - 16;
        g.text(this.font, Component.literal("SushiRPG v1.0 • Fabric 26.3 • Java 26"), 12, footY, 0xFF9E9E9E, true);
    }

    // ─── USER INTERACTION ───────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != 0) {
            return true;
        }
        if (com.sushifishpirate.sushirpg.client.gui.TitleMusicPlayerOverlay.handleClick(event.x(), event.y(), this.width, this.height)) {
            return true;
        }

        switch (hoveredMenuItem) {
            case 0 -> {
                playClickSound(1.1f);
                this.minecraft.gui.setScreen(new SelectWorldScreen(this));
                return true;
            }
            case 1 -> {
                playClickSound(1.1f);
                this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
                return true;
            }
            case 2 -> {
                playClickSound(1.0f);
                this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options));
                return true;
            }
            case 3 -> {
                playClickSound(0.9f);
                this.minecraft.stop();
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int kc = event.keycode();
        if (kc == InputConstants.KEY_1) {
            this.minecraft.gui.setScreen(new SelectWorldScreen(this));
            return true;
        } else if (kc == InputConstants.KEY_2) {
            this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
            return true;
        } else if (kc == InputConstants.KEY_3) {
            this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options));
            return true;
        } else if (kc == InputConstants.KEY_4) {
            this.minecraft.stop();
            return true;
        }

        return super.keyPressed(event);
    }

    private void playClickSound(float pitch) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }
}
