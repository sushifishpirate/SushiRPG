package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenAdamQuest2Stage1Payload() implements CustomPacketPayload {

    public static final Type<OpenAdamQuest2Stage1Payload> TYPE =
            new Type<>(Sushirpg.id("open_adam_quest2_stage1"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenAdamQuest2Stage1Payload> CODEC =
            StreamCodec.unit(new OpenAdamQuest2Stage1Payload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
