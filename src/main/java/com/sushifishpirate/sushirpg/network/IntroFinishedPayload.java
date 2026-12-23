package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "the introduction finished playing". The server validates it. */
public record IntroFinishedPayload() implements CustomPacketPayload {

    public static final Type<IntroFinishedPayload> TYPE = new Type<>(Sushirpg.id("intro_finished"));
    public static final StreamCodec<RegistryFriendlyByteBuf, IntroFinishedPayload> CODEC =
            StreamCodec.unit(new IntroFinishedPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
