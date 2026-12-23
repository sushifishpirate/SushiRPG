package com.sushifishpirate.sushirpg.mana;

import com.sushifishpirate.sushirpg.network.SyncManaPayload;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-side Mana manager tracking player mana pools and passive regeneration.
 */
public final class PlayerManaManager {

    private static final Map<UUID, PlayerManaData> MANA_MAP = new ConcurrentHashMap<>();
    private static int tickCounter = 0;

    private PlayerManaManager() {}

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            PlayerManaData data = getOrCreate(player.getUUID());
            syncToClient(player, data);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            // Keep in memory or remove on session end
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            boolean secondPassed = (tickCounter % 20 == 0);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PlayerManaData data = getOrCreate(player.getUUID());
                boolean changed = data.tick();
                if (changed || secondPassed) {
                    syncToClient(player, data);
                }
            }
        });
    }

    public static PlayerManaData getOrCreate(UUID uuid) {
        return MANA_MAP.computeIfAbsent(uuid, k -> new PlayerManaData(100f, 100f, 3.5f));
    }

    public static boolean consumeMana(ServerPlayer player, float amount) {
        PlayerManaData data = getOrCreate(player.getUUID());
        if (data.consume(amount)) {
            syncToClient(player, data);
            return true;
        }
        return false;
    }

    public static void restoreMana(ServerPlayer player, float amount) {
        PlayerManaData data = getOrCreate(player.getUUID());
        data.restore(amount);
        syncToClient(player, data);
    }

    public static float getCurrentMana(UUID uuid) {
        return getOrCreate(uuid).getCurrentMana();
    }

    public static float getMaxMana(UUID uuid) {
        return getOrCreate(uuid).getMaxMana();
    }

    public static void syncToClient(ServerPlayer player, PlayerManaData data) {
        if (player.connection != null) {
            ServerPlayNetworking.send(player, new SyncManaPayload(data.getCurrentMana(), data.getMaxMana()));
        }
    }
}
