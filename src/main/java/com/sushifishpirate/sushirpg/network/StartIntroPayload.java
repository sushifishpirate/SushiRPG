package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: "play the introduction now". Carries no data. */
public record StartIntroPayload() implements CustomPacketPayload {

    public static final Type<StartIntroPayload> TYPE = new Type<>(Sushirpg.id("start_intro"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StartIntroPayload> CODEC =
            StreamCodec.unit(new StartIntroPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
