package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client payload synchronizing custom level, XP progress, and level-up events.
 */
public record SyncLevelPayload(int level, long currentXp, long requiredXp, int maxLevel, boolean leveledUp)
        implements CustomPacketPayload {

    public static final Type<SyncLevelPayload> TYPE = new Type<>(Sushirpg.id("sync_level"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncLevelPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncLevelPayload::level,
            ByteBufCodecs.VAR_LONG, SyncLevelPayload::currentXp,
            ByteBufCodecs.VAR_LONG, SyncLevelPayload::requiredXp,
            ByteBufCodecs.VAR_INT, SyncLevelPayload::maxLevel,
            ByteBufCodecs.BOOL, SyncLevelPayload::leveledUp,
            SyncLevelPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
