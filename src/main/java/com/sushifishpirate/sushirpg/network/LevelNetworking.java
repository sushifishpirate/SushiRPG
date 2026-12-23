package com.sushifishpirate.sushirpg.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Common payload registrations for the leveling and quest systems.
 */
public final class LevelNetworking {

    private LevelNetworking() {}

    public static void register() {
        // S2C
        PayloadTypeRegistry.clientboundPlay().register(SyncLevelPayload.TYPE, SyncLevelPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncQuestPayload.TYPE, SyncQuestPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenDialoguePayload.TYPE, OpenDialoguePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WaypointPayload.TYPE, WaypointPayload.STREAM_CODEC);

        // C2S
        PayloadTypeRegistry.serverboundPlay().register(QuestDialogueResponsePayload.TYPE, QuestDialogueResponsePayload.STREAM_CODEC);
    }
}
