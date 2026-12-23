package com.sushifishpirate.sushirpg.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Common payload registrations for the Stats system.
 */
public final class StatsNetworking {

    private StatsNetworking() {}

    public static void register() {
        // S2C
        PayloadTypeRegistry.clientboundPlay().register(SyncStatsPayload.TYPE, SyncStatsPayload.CODEC);

        // C2S
        PayloadTypeRegistry.serverboundPlay().register(AllocateStatPayload.TYPE, AllocateStatPayload.CODEC);
    }
}
