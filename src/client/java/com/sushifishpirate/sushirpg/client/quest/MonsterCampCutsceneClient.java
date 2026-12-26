package com.sushifishpirate.sushirpg.client.quest;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.StartMonsterCampCutscenePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;

/**
 * Client-side camera pan cutscene for the Quest 2 Monster Camp:
 * Pans smoothly over the 5 goblins and reveals the Goblin King waiting in the back.
 */
public final class MonsterCampCutsceneClient {

    public static final int TOTAL_TICKS = 180; // 9 seconds (5s goblins pan + cut + 4s Goblin King pan up)
    private static boolean active = false;
    private static int ticksRemaining = 0;
    private static boolean prevSmartCull = true;

    private MonsterCampCutsceneClient() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StartMonsterCampCutscenePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (!active) {
                    prevSmartCull = context.client().smartCull;
                }
                context.client().smartCull = false;
                active = true;
                ticksRemaining = TOTAL_TICKS;
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (active) {
                client.options.keyUp.setDown(false);
                client.options.keyDown.setDown(false);
                client.options.keyLeft.setDown(false);
                client.options.keyRight.setDown(false);
                client.options.keyJump.setDown(false);
                client.options.keyShift.setDown(false);
                client.options.keySprint.setDown(false);
                ticksRemaining--;
                if (ticksRemaining <= 0) {
                    active = false;
                    client.smartCull = prevSmartCull;
                }
            }
        });

        HudElementRegistry.addLast(Sushirpg.id("monster_camp_cutscene_hud"), (graphics, deltaTracker) -> {
            if (!active) return;
            Minecraft mc = Minecraft.getInstance();
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();
            int barH = Math.max(24, h / 8);
            // Cinematic black letterbox bars only (no text)
            graphics.fill(0, 0, w, barH, 0xFF000000);
            graphics.fill(0, h - barH, w, h, 0xFF000000);
        });
    }

    public static boolean isActive() {
        return active;
    }

    public static float getProgress() {
        if (!active) return 1.0f;
        return Math.max(0.0f, Math.min(1.0f, 1.0f - (ticksRemaining / (float) TOTAL_TICKS)));
    }
}
