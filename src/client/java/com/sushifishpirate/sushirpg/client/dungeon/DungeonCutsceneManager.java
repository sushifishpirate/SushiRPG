package com.sushifishpirate.sushirpg.client.dungeon;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.StartDungeonCutscenePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;

/**
 * Handles the client-side Dungeon Boss Spawn Cutscene:
 * - Receives {@link StartDungeonCutscenePayload}
 * - Locks/pans the camera toward the spawning boss for 70 ticks (3.5s)
 * - Renders cinematic letterbox bars and boss title overlay
 * - Cuts back to the player when finished
 */
public final class DungeonCutsceneManager {

    private static boolean active = false;
    private static int ticksRemaining = 0;
    private static double bossX, bossY, bossZ;
    private static String bossTitle = "";
    private static String tierName = "";

    private DungeonCutsceneManager() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StartDungeonCutscenePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                active = true;
                ticksRemaining = 70;
                bossX = payload.bossX();
                bossY = payload.bossY();
                bossZ = payload.bossZ();
                bossTitle = payload.bossTitle();
                tierName = payload.tierName();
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

        HudElementRegistry.addLast(Sushirpg.id("dungeon_cutscene_hud"), (graphics, deltaTracker) -> {
            if (!active) return;

            Minecraft mc = Minecraft.getInstance();
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();

            // Cinematic black letterbox bars
            int barH = Math.max(24, h / 8);
            graphics.fill(0, 0, w, barH, 0xFF000000);
            graphics.fill(0, h - barH, w, h, 0xFF000000);

            // Boss title & tier subtitle
            graphics.centeredText(mc.font, "§6§l" + bossTitle, w / 2, h - barH + 6, 0xFFFFFFFF);
            graphics.centeredText(mc.font, "§c[" + tierName + " Dungeon Boss]", w / 2, h - barH + 18, 0xFFFF5555);
        });
    }

    public static boolean isActive() {
        return active;
    }

    public static double getBossX() {
        return bossX;
    }

    public static double getBossY() {
        return bossY;
    }

    public static double getBossZ() {
        return bossZ;
    }

    public static int getTicksRemaining() {
        return ticksRemaining;
    }
}
