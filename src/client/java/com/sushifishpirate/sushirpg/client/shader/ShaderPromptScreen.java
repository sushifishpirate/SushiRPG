package com.sushifishpirate.sushirpg.client.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Prompts the player on world join to enable the built-in SuperDuperVanilla shader pack
 * (High profile) if it is not already active in Iris.
 */
public class ShaderPromptScreen extends Screen {

    private static final int PANEL_W = 360;
    private static final int PANEL_H = 166;

    private int btnYesX, btnYesY, btnW, btnH;
    private int btnNoX, btnNoY;

    public ShaderPromptScreen() {
        super(Component.literal("Recommended Shaders"));
    }

    @Override
    protected void init() {
        super.init();
        int panelX = (this.width - PANEL_W) / 2;
        int panelY = (this.height - PANEL_H) / 2;

        btnW = 154;
        btnH = 26;
        int gap = 16;
        int totalW = btnW * 2 + gap;
        btnYesX = panelX + (PANEL_W - totalW) / 2;
        btnYesY = panelY + PANEL_H - btnH - 22;
        btnNoX = btnYesX + btnW + gap;
        btnNoY = btnYesY;

        this.addRenderableWidget(new ColoredChoiceButton(
            btnYesX, btnYesY, btnW, btnH,
            Component.literal("Yes, Immersive gameplay"),
            0xFF1F7A3D, 0xFF28A050, 0xFF55FF88,
            btn -> {
                Minecraft.getInstance().gui.setScreen(null);
                ShaderPromptManager.enableSuperDuperVanillaHigh();
            }
        ));

        this.addRenderableWidget(new ColoredChoiceButton(
            btnNoX, btnNoY, btnW, btnH,
            Component.literal("No, I have a potato PC"),
            0xFF8C2323, 0xFFB83232, 0xFFFF6666,
            btn -> Minecraft.getInstance().gui.setScreen(null)
        ));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Dimmed backdrop
        g.fill(0, 0, this.width, this.height, 0xB0080B14);

        int panelX = (this.width - PANEL_W) / 2;
        int panelY = (this.height - PANEL_H) / 2;

        // Outer gold border + dark slate RPG panel
        g.fill(panelX - 2, panelY - 2, panelX + PANEL_W + 2, panelY + PANEL_H + 2, 0xFFD6B25E);
        g.fill(panelX - 1, panelY - 1, panelX + PANEL_W + 1, panelY + PANEL_H + 1, 0xFF121622);
        g.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xF01C2233);
        g.fill(panelX + 4, panelY + 4, panelX + PANEL_W - 4, panelY + PANEL_H - 4, 0xF0161B29);

        // Header accent bar
        g.fill(panelX + 4, panelY + 4, panelX + PANEL_W - 4, panelY + 34, 0xFF232B42);
        g.fill(panelX + 16, panelY + 34, panelX + PANEL_W - 16, panelY + 35, 0xFFD6B25E);

        // Title
        String title = "✦ Recommended Shaders ✦";
        int titleW = this.font.width(title);
        g.text(this.font, title, panelX + (PANEL_W - titleW) / 2, panelY + 14, 0xFFFFDF8A, true);

        // Body message
        Component body = Component.literal(
            "For the most immersive Sushi RPG experience, we strongly recommend enabling the built-in " +
            "SuperDuperVanilla shaders (High profile). Would you like to turn them on now?"
        );
        List<FormattedCharSequence> lines = this.font.split(body, PANEL_W - 44);
        int textY = panelY + 50;
        for (FormattedCharSequence line : lines) {
            int lw = this.font.width(line);
            g.text(this.font, line, panelX + (PANEL_W - lw) / 2, textY, 0xFFEAEFF8, true);
            textY += 13;
        }

        // Small subtitle note
        String note = "You can always change or disable shaders in Video Settings → Shader Packs.";
        int noteW = this.font.width(note);
        if (noteW < PANEL_W - 24) {
            g.text(this.font, note, panelX + (PANEL_W - noteW) / 2, btnYesY - 17, 0xFF8E9AB5, false);
        }

        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    /** Custom flat RPG-styled colored button for Yes (green) / No (red). */
    private static final class ColoredChoiceButton extends Button {
        private final int baseColor;
        private final int hoverColor;
        private final int borderColor;

        ColoredChoiceButton(int x, int y, int w, int h, Component message,
                            int baseColor, int hoverColor, int borderColor, OnPress onPress) {
            super(x, y, w, h, message, onPress, DEFAULT_NARRATION);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.borderColor = borderColor;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            int bg = this.isHoveredOrFocused() ? hoverColor : baseColor;
            int br = this.isHoveredOrFocused() ? 0xFFFFFFFF : borderColor;
            g.fill(this.getX() - 1, this.getY() - 1, this.getX() + this.width + 1, this.getY() + this.height + 1, br);
            g.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
            var font = Minecraft.getInstance().font;
            int tw = font.width(this.getMessage());
            int tx = this.getX() + (this.width - tw) / 2;
            int ty = this.getY() + (this.height - 8) / 2;
            g.text(font, this.getMessage(), tx, ty, 0xFFFFFFFF, true);
        }
    }
}
