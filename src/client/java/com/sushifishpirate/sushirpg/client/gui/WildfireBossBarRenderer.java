package com.sushifishpirate.sushirpg.client.gui;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.BossEvent;

/**
 * Custom Deluxe Boss Bar Renderer for the Wildfire Boss.
 * Inspired by the majestic winged pixel-art boss bars.
 */
public final class WildfireBossBarRenderer {

    private static final Identifier FRAME_TEXTURE = Sushirpg.id("textures/gui/bossbar/wildfire_bossbar_frame.png");
    private static final Identifier FILL_TEXTURE = Sushirpg.id("textures/gui/bossbar/wildfire_bossbar_fill.png");
    private static final Identifier HEAD_TEXTURE = Sushirpg.id("textures/gui/bossbar/wildfire_bossbar_head.png");

    public static final int FRAME_WIDTH = 270;
    public static final int FRAME_HEIGHT = 88;

    public static final int FILL_OFFSET_X = 39;
    public static final int FILL_OFFSET_Y = 37;
    public static final int FILL_WIDTH = 193;
    public static final int FILL_HEIGHT = 7;

    public static final int HEAD_OFFSET_X = 125;
    public static final int HEAD_OFFSET_Y = 28;
    public static final int HEAD_WIDTH = 20;
    public static final int HEAD_HEIGHT = 22;

    public static boolean isWildfireBoss(BossEvent event) {
        String name = event.getName().getString();
        return name.contains("Wildfire") || name.contains("Infernal Sovereign");
    }

    public static void render(GuiGraphicsExtractor graphics, int centerX, int topY, BossEvent event) {
        int x0 = centerX - FRAME_WIDTH / 2;
        int y0 = topY;
        int x1 = x0 + FRAME_WIDTH;
        int y1 = y0 + FRAME_HEIGHT;

        // 1. Draw Main Frame (Banners, Blazing Wings, Shields, Runes & Empty Tray)
        graphics.blit(FRAME_TEXTURE, x0, y0, x1, y1, 0.0F, 1.0F, 0.0F, 1.0F);

        // 2. Draw Health Fill (Molten Lava/Flame core)
        float progress = Math.max(0.0F, Math.min(1.0F, event.getProgress()));
        if (progress > 0.0F) {
            int fillW = Math.max(1, (int) (FILL_WIDTH * progress));
            int fx0 = x0 + FILL_OFFSET_X;
            int fy0 = y0 + FILL_OFFSET_Y;
            int fx1 = fx0 + fillW;
            int fy1 = fy0 + FILL_HEIGHT;
            float maxU = (float) fillW / (float) FILL_WIDTH;

            graphics.blit(FILL_TEXTURE, fx0, fy0, fx1, fy1, 0.0F, maxU, 0.0F, 1.0F);
        }

        // 3. Draw Boss Head / Portrait over the center of the bar
        int hx0 = x0 + HEAD_OFFSET_X;
        int hy0 = y0 + HEAD_OFFSET_Y;
        int hx1 = hx0 + HEAD_WIDTH;
        int hy1 = hy0 + HEAD_HEIGHT;
        graphics.blit(HEAD_TEXTURE, hx0, hy0, hx1, hy1, 0.0F, 1.0F, 0.0F, 1.0F);
    }

    private WildfireBossBarRenderer() {}
}
