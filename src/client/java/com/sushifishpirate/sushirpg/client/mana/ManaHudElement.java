package com.sushifishpirate.sushirpg.client.mana;

import com.sushifishpirate.sushirpg.client.intro.IntroManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Custom Blue Mana Bar rendered directly above the player's Food / Armor bar on the right side.
 *
 * Style:
 * - Clean dark obsidian tray with gold borders
 * - Vibrant electric cyan/blue mana gradient
 * - Shimmering highlight and crisp numerical readout (e.g. "100 / 100 MP")
 */
public class ManaHudElement implements HudElement {

    private static final int BAR_WIDTH = 81;
    private static final int BAR_HEIGHT = 11; // Taller bar

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator() || IntroManager.isActive()) {
            return;
        }

        // Only show if survival / adventure
        if (!mc.gameMode.canHurtPlayer()) {
            return;
        }

        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();

        // Position: Above food bar on the right side
        // Food bar is at (screenWidth / 2 + 10) to (screenWidth / 2 + 91), sitting at y = screenHeight - 39
        int x0 = screenWidth / 2 + 10;
        int y0 = screenHeight - 51; // Sits with nice breathing room above food/armor/air
        int x1 = x0 + BAR_WIDTH;
        int y1 = y0 + BAR_HEIGHT;

        float currentMana = ClientManaManager.getCurrentMana();
        float maxMana = Math.max(1f, ClientManaManager.getMaxMana());
        float ratio = Math.max(0f, Math.min(1f, currentMana / maxMana));

        // 1. Dark outer border & drop shadow
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF000000); // Black outer border
        graphics.fill(x0, y0, x1, y1, 0xEE0A1220); // Deep dark blue-black background

        // 2. Cobalt/steel inner rim
        int borderColor = 0xFF2A4365;
        graphics.fill(x0, y0, x1, y0 + 1, borderColor);
        graphics.fill(x0, y1 - 1, x1, y1, borderColor);
        graphics.fill(x0, y0 + 1, x0 + 1, y1 - 1, borderColor);
        graphics.fill(x1 - 1, y0 + 1, x1, y1 - 1, borderColor);

        // 3. Mana Fill
        int innerWidth = BAR_WIDTH - 2;
        int fillWidth = Math.round(innerWidth * ratio);

        if (fillWidth > 0) {
            int fillX0 = x0 + 1;
            int fillY0 = y0 + 1;
            int fillX1 = fillX0 + fillWidth;
            int fillY1 = y1 - 1;

            // Multi-layer gradient:
            // Top highlight line
            graphics.fill(fillX0, fillY0, fillX1, fillY0 + 2, 0xFF5CE1E6); // Bright sky cyan
            // Mid glow
            graphics.fill(fillX0, fillY0 + 2, fillX1, fillY0 + 5, 0xFF00B4D8); // Electric cyan
            // Bottom deep royal blue
            graphics.fill(fillX0, fillY0 + 5, fillX1, fillY1, 0xFF0077B6); // Deep mana blue

            // Shimmer notch on top edge
            graphics.fill(fillX0, fillY0, fillX1, fillY0 + 1, 0xAAFFFFFF);
        }

        // 4. White text with drop shadow INSIDE the bar (like XP bar text: "100 / 100 MP" or "100 MP")
        Font font = mc.font;
        String text = (int) currentMana + " / " + (int) maxMana + " MP";
        int textWidth = font.width(text);

        // Center text inside the bar vertically and horizontally
        float textX = x0 + (BAR_WIDTH - textWidth) / 2.0f;
        float textY = y0 + (BAR_HEIGHT - 8) / 2.0f; // font height is 8-9px

        graphics.pose().pushMatrix();
        graphics.pose().translate(textX, textY);
        // Draw crisp white text with default shadow
        graphics.text(font, text, 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }
}
