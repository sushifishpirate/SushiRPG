package com.sushifishpirate.sushirpg.client.mana;

import com.sushifishpirate.sushirpg.network.SyncCooldownPayload;
import com.sushifishpirate.sushirpg.network.SyncManaPayload;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.resources.Identifier;

/**
 * Client-side Mana and Cooldown cache.
 */
public final class ClientManaManager {

    private static float currentMana = 100f;
    private static float maxMana = 100f;

    // Remaining ticks and max ticks for cooldown animations
    public record CooldownInfo(int remainingTicks, int maxTicks, long receivedTimestamp) {}
    private static final Map<Identifier, CooldownInfo> COOLDOWNS = new ConcurrentHashMap<>();

    private ClientManaManager() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncManaPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                currentMana = payload.currentMana();
                maxMana = payload.maxMana();
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncCooldownPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (payload.cooldownTicks() <= 0) {
                    COOLDOWNS.remove(payload.abilityId());
                } else {
                    COOLDOWNS.put(payload.abilityId(),
                            new CooldownInfo(payload.cooldownTicks(), payload.maxCooldownTicks(), System.currentTimeMillis()));
                }
            });
        });
    }

    public static float getCurrentMana() {
        return currentMana;
    }

    public static float getMaxMana() {
        return maxMana;
    }

    public static CooldownInfo getCooldown(Identifier id) {
        return COOLDOWNS.get(id);
    }
}
