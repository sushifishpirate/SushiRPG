package com.sushifishpirate.sushirpg.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Common payload registrations for the Mana and Ability systems.
 */
public final class AbilityNetworking {

    private AbilityNetworking() {}

    public static void register() {
        // S2C
        PayloadTypeRegistry.clientboundPlay().register(SyncManaPayload.TYPE, SyncManaPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncCooldownPayload.TYPE, SyncCooldownPayload.CODEC);

        // C2S
        PayloadTypeRegistry.serverboundPlay().register(CastAbilityPayload.TYPE, CastAbilityPayload.CODEC);
    }
}
