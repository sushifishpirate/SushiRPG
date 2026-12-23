package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server-to-client payload updating cooldown status of an ability.
 */
public record SyncCooldownPayload(Identifier abilityId, int cooldownTicks, int maxCooldownTicks)
        implements CustomPacketPayload {

    public static final Type<SyncCooldownPayload> TYPE = new Type<>(Sushirpg.id("sync_cooldown"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncCooldownPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, SyncCooldownPayload::abilityId,
            ByteBufCodecs.VAR_INT, SyncCooldownPayload::cooldownTicks,
            ByteBufCodecs.VAR_INT, SyncCooldownPayload::maxCooldownTicks,
            SyncCooldownPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
