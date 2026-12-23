package com.sushifishpirate.sushirpg.client.level;

import com.sushifishpirate.sushirpg.network.SyncLevelPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/**
 * Client-side level and XP state manager.
 * Receives server sync payloads and manages smooth animation interpolations.
 */
public final class ClientLevelManager {

    private static int level = 0;
    private static long currentXp = 0L;
    private static long requiredXp = 26L;
    private static int maxLevel = 1;
    private static float displayedProgress = 0.0f;
    private static float levelUpPulse = 0.0f;

    private ClientLevelManager() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncLevelPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> update(payload));
        });
    }

    private static void update(SyncLevelPayload payload) {
        level = payload.level();
        currentXp = payload.currentXp();
        requiredXp = Math.max(1L, payload.requiredXp());
        maxLevel = payload.maxLevel();

        if (payload.leveledUp()) {
            levelUpPulse = 1.0f;
            Minecraft mc = Minecraft.getInstance();
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.0f));
        }
    }

    public static int level() {
        return level;
    }

    public static long currentXp() {
        return currentXp;
    }

    public static long requiredXp() {
        return requiredXp;
    }

    public static int maxLevel() {
        return maxLevel;
    }

    public static boolean isMaxLevel() {
        return level >= maxLevel;
    }

    public static float targetProgress() {
        if (isMaxLevel()) {
            return 1.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float) currentXp / (float) requiredXp));
    }

    public static float updateAndGetDisplayedProgress(float delta) {
        float target = targetProgress();
        displayedProgress = Mth.lerp(Math.min(1.0f, delta * 8.0f), displayedProgress, target);
        if (Math.abs(displayedProgress - target) < 0.001f) {
            displayedProgress = target;
        }

        if (levelUpPulse > 0.0f) {
            levelUpPulse = Math.max(0.0f, levelUpPulse - delta * 1.5f);
        }

        return displayedProgress;
    }

    public static float levelUpPulse() {
        return levelUpPulse;
    }
}
