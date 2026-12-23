package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FinishAdamQuest2Stage1Payload() implements CustomPacketPayload {

    public static final Type<FinishAdamQuest2Stage1Payload> TYPE =
            new Type<>(Sushirpg.id("finish_adam_quest2_stage1"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FinishAdamQuest2Stage1Payload> CODEC =
            StreamCodec.unit(new FinishAdamQuest2Stage1Payload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
