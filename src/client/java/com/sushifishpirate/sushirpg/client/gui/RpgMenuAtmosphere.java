package com.sushifishpirate.sushirpg.client.gui;

import com.sushifishpirate.sushirpg.Sushirpg;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Shared ambient visual atmosphere (Japanese fantasy panorama, drifting sakura petals, and embers)
 * used across all screens to ensure complete aesthetic cohesion.
 */
public class RpgMenuAtmosphere {

    public static final Identifier BG_PANORAMA = Sushirpg.id("textures/gui/title/bg_fantasy_panorama.png");

    private static final int EMBER_COUNT = 32;
    private static final float[] emberX = new float[EMBER_COUNT];
    private static final float[] emberY = new float[EMBER_COUNT];
    private static final float[] emberSpeedY = new float[EMBER_COUNT];
    private static final float[] emberDrift = new float[EMBER_COUNT];
    private static final float[] emberPhase = new float[EMBER_COUNT];

    static {
        Random rnd = new Random(3333L);
        for (int i = 0; i < EMBER_COUNT; i++) {
            emberX[i] = rnd.nextFloat();
            emberY[i] = rnd.nextFloat();
            emberSpeedY[i] = 0.20f + rnd.nextFloat() * 0.40f;
            emberDrift[i] = 0.02f + rnd.nextFloat() * 0.04f;
            emberPhase[i] = rnd.nextFloat() * 6.28f;
        }
    }

    public static void drawAtmosphere(GuiGraphicsExtractor g, int width, int height, float partialTick) {
        long time = System.currentTimeMillis();
        float tick = (time % 1000000L) / 50.0f;

        for (int i = 0; i < EMBER_COUNT; i++) {
            float y = height - ((emberY[i] * height + tick * emberSpeedY[i] * 16f) % height);
            float x = (emberX[i] * width + (float) Math.sin(tick * emberDrift[i] + emberPhase[i]) * 20f) % width;
            if (x < 0) x += width;

            float flicker = 0.45f + 0.55f * (float) Math.sin(tick * 0.08f + emberPhase[i]);
            int alpha = Math.round(flicker * 180f);

            int col = (i % 2 == 0) ? 0xFF80AB : 0xFFD54F;
            int sz = (i % 4 == 0) ? 2 : 1;
            g.fill((int) x, (int) y, (int) x + sz, (int) y + sz, (alpha << 24) | col);
        }
    }
}
