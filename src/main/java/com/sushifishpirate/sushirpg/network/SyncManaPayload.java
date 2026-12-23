package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-client payload synchronizing current mana and max mana.
 */
public record SyncManaPayload(float currentMana, float maxMana) implements CustomPacketPayload {

    public static final Type<SyncManaPayload> TYPE = new Type<>(Sushirpg.id("sync_mana"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncManaPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SyncManaPayload::currentMana,
            ByteBufCodecs.FLOAT, SyncManaPayload::maxMana,
            SyncManaPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
