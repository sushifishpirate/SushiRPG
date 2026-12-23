package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client-to-server payload sent when allocating a stat point into a stat.
 */
public record AllocateStatPayload(int statOrdinal) implements CustomPacketPayload {

    public static final Type<AllocateStatPayload> TYPE = new Type<>(Sushirpg.id("allocate_stat"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AllocateStatPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AllocateStatPayload::statOrdinal,
            AllocateStatPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
