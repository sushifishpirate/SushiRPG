package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Client-to-server payload sent when the player triggers an ability cast.
 */
public record CastAbilityPayload(Identifier abilityId) implements CustomPacketPayload {

    public static final Type<CastAbilityPayload> TYPE = new Type<>(Sushirpg.id("cast_ability"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CastAbilityPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, CastAbilityPayload::abilityId,
            CastAbilityPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
