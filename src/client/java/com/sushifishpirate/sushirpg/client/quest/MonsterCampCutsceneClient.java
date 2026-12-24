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

    public static final int TOTAL_TICKS = 120; // 6 seconds
    private static boolean active = false;
    private static int ticksRemaining = 0;

    private MonsterCampCutsceneClient() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StartMonsterCampCutscenePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                active = true;
                ticksRemaining = TOTAL_TICKS;
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (active) {
                ticksRemaining--;
                if (ticksRemaining <= 0) {
                    active = false;
                }
            }
        });

        HudElementRegistry.addLast(Sushirpg.id("monster_camp_cutscene_hud"), (graphics, deltaTracker) -> {
            if (!active) return;
            Minecraft mc = Minecraft.getInstance();
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();
            int barH = Math.max(24, h / 8);
            graphics.fill(0, 0, w, barH, 0xFF000000);
            graphics.fill(0, h - barH, w, h, 0xFF000000);

            float p = getProgress();
            if (p < 0.55f) {
                graphics.centeredText(mc.font, "§c§lThe Monster Camp", w / 2, h - barH + 6, 0xFFFFFFFF);
                graphics.centeredText(mc.font, "§eEliminate all 5 goblins!", w / 2, h - barH + 18, 0xFFFFE082);
            } else {
                graphics.centeredText(mc.font, "§4§lGoblin King", w / 2, h - barH + 6, 0xFFFFFFFF);
                graphics.centeredText(mc.font, "§7Watches from the shadows...", w / 2, h - barH + 18, 0xFFCCCCCC);
            }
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
