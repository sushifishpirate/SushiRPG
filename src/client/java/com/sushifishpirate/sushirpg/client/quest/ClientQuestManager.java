package com.sushifishpirate.sushirpg.client.quest;

import com.sushifishpirate.sushirpg.network.SyncQuestPayload;
import com.sushifishpirate.sushirpg.network.WaypointPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-side store for quest data received from the server.
 * Drives the {@link QuestHudElement}.
 */
public final class ClientQuestManager {

    private static List<SyncQuestPayload.QuestEntry> activeQuests = new ArrayList<>();

    private ClientQuestManager() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncQuestPayload.TYPE, (payload, context) ->
                context.client().execute(() ->
                        activeQuests = new ArrayList<>(payload.quests())
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(WaypointPayload.TYPE, (payload, context) ->
                context.client().execute(() ->
                        ClientWaypointManager.setTarget(payload.targetPos())
                )
        );
    }

    public static List<SyncQuestPayload.QuestEntry> getActiveQuests() {
        return activeQuests;
    }

    public static boolean hasQuests() {
        return !activeQuests.isEmpty();
    }
}
