package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client payload synchronizing all RPG stats and available stat points.
 */
public record SyncStatsPayload(
        int health,
        int strength,
        int critDamage,
        int critChance,
        int evasion,
        int intelligence,
        int defence,
        int availablePoints,
        int playerLevel
) implements CustomPacketPayload {

    public static final Type<SyncStatsPayload> TYPE = new Type<>(Sushirpg.id("sync_stats"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncStatsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncStatsPayload::health,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::strength,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::critDamage,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::critChance,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::evasion,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::intelligence,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::defence,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::availablePoints,
            ByteBufCodecs.VAR_INT, SyncStatsPayload::playerLevel,
            SyncStatsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
