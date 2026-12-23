package com.sushifishpirate.sushirpg.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Registers S2C networking payloads for the Dungeon System.
 */
public final class DungeonNetworking {

    private DungeonNetworking() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(
                StartDungeonCutscenePayload.TYPE,
                StartDungeonCutscenePayload.CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
                StartShadowburstCutscenePayload.TYPE,
                StartShadowburstCutscenePayload.CODEC
        );
    }
}
