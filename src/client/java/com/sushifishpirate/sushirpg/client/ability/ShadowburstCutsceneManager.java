package com.sushifishpirate.sushirpg.client.ability;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.StartShadowburstCutscenePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/**
 * Client-side Cutscene Manager for Assassin Ability 2: Shadowburst.
 * Orbits the camera around the player for 200 ticks (10 seconds) with cinematic letterbox bars
 * so the player sees themselves perform the full 4-clip animation sequence.
 */
public final class ShadowburstCutsceneManager {

    private static boolean active = false;
    private static int ticksRemaining = 0;
    private static final int TOTAL_TICKS = 100; // 5.0 seconds (2x speed)
    private static CameraType previousCameraType = CameraType.FIRST_PERSON;

    private ShadowburstCutsceneManager() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StartShadowburstCutscenePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (!active) {
                    previousCameraType = mc.options.getCameraType();
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
                active = true;
                ticksRemaining = TOTAL_TICKS;
            });
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (active) {
                net.minecraft.client.KeyMapping.releaseAll();
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (active) {
                net.minecraft.client.KeyMapping.releaseAll();
                ticksRemaining--;
                if (ticksRemaining <= 0) {
                    active = false;
                    client.options.setCameraType(previousCameraType);
                }
            }
        });

        HudElementRegistry.addLast(Sushirpg.id("shadowburst_cutscene_hud"), (graphics, deltaTracker) -> {
            if (!active) return;

            int w = graphics.guiWidth();
            int h = graphics.guiHeight();

            // Cinematic black letterbox bars (40% smaller)
            int barH = Math.max(12, (int) (h / 8.0F * 0.6F));
            graphics.fill(0, 0, w, barH, 0xFF000000);
            graphics.fill(0, h - barH, w, h, 0xFF000000);
        });
    }

    public static boolean isActive() {
        return active;
    }

    public static float getProgress() {
        return 1.0F - (ticksRemaining / (float) TOTAL_TICKS);
    }
}
