package com.sushifishpirate.sushirpg.client.ability;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.ability.assassin.ShadowStepAbility;
import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import com.sushifishpirate.sushirpg.client.mana.ClientManaManager;
import com.sushifishpirate.sushirpg.client.rpgclass.ClientClassManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Ability Action Bar HUD element showing currently equipped class ability,
 * mana cost, hotkey indicator [R], and sweeping cooldown overlay.
 *
 * Positioned to the right of the hotbar (same as before) but larger (32px).
 */
public class AbilityHudElement implements HudElement {

    private static final Identifier ICON_ASSASSIN_ABILITY = Sushirpg.id("textures/gui/class/ability_assassin.png");
    private static final int SLOT_SIZE = 32; // Bigger slot

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator() || IntroManager.isActive()) {
            return;
        }

        // Only display Assassin ability slot if player is an Assassin
        if (!ClientClassManager.isAssassin()) {
            return;
        }

        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();

        // Position: To the right of the hotbar, vertically centered with it
        // Standard vanilla hotbar ends at (screenWidth / 2 + 91), hotbar is 22px tall
        int x0 = screenWidth / 2 + 97;
        int y0 = screenHeight - 23 - SLOT_SIZE / 2; // Center with hotbar vertically
        int x1 = x0 + SLOT_SIZE;
        int y1 = y0 + SLOT_SIZE;

        // 1. Dark background slot with golden rim + outer shadow
        graphics.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0x88000000); // Outer shadow
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xDD000000); // Inner shadow
        graphics.fill(x0, y0, x1, y1, 0xEE111728);

        int rimColor = 0xFFC5A059; // Gold
        graphics.fill(x0, y0, x1, y0 + 1, rimColor);
        graphics.fill(x0, y1 - 1, x1, y1, rimColor);
        graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, rimColor);
        graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, rimColor);

        // 2. Ability Icon
        graphics.blit(ICON_ASSASSIN_ABILITY, x0 + 2, y0 + 2, x1 - 2, y1 - 2, 0.0f, 1.0f, 0.0f, 1.0f);

        // 3. Cooldown Sweep Overlay
        ClientManaManager.CooldownInfo cd = ClientManaManager.getCooldown(ShadowStepAbility.ID);
        if (cd != null && cd.maxTicks() > 0) {
            long elapsedMillis = System.currentTimeMillis() - cd.receivedTimestamp();
            float elapsedTicks = elapsedMillis / 50.0f;
            float currentRemaining = Math.max(0f, cd.remainingTicks() - elapsedTicks);

            if (currentRemaining > 0) {
                float cdRatio = currentRemaining / (float) cd.maxTicks();
                int sweepHeight = Math.round(SLOT_SIZE * cdRatio);

                // Dark translucent shade sweeping from bottom to top
                graphics.fill(x0, y1 - sweepHeight, x1, y1, 0xAA000000);

                // Cooldown number in center
                Font font = mc.font;
                String cdText = String.format("%.1f", currentRemaining / 20.0f);
                float scale = 0.85f;
                graphics.pose().pushMatrix();
                graphics.pose().translate(x0 + SLOT_SIZE / 2.0f, y0 + SLOT_SIZE / 2.0f - 4f);
                graphics.pose().scale(scale, scale);
                graphics.centeredText(font, cdText, 0, 0, 0xFFFFEE55);
                graphics.pose().popMatrix();
            }
        }

        // 4. Hotkey badge [R] at top left of icon
        Font font = mc.font;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x0 + 4, y0 + 3);
        graphics.pose().scale(0.7f, 0.7f);
        graphics.text(font, "R", 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();

        // 5. Mana cost indicator (25 MP) at bottom right
        graphics.pose().pushMatrix();
        graphics.pose().translate(x1 - 2, y1 - 7);
        graphics.pose().scale(0.6f, 0.6f);
        int textW = font.width("25");
        graphics.text(font, "25", -textW, 0, 0xFF00E5FF, true);
        graphics.pose().popMatrix();
    }
}
