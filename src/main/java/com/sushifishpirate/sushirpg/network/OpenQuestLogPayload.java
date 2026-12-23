package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> Server: player pressed L to open the Story Quest Log GUI. */
public record OpenQuestLogPayload() implements CustomPacketPayload {

    public static final Type<OpenQuestLogPayload> TYPE = new Type<>(Sushirpg.id("open_quest_log"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenQuestLogPayload> CODEC =
            StreamCodec.unit(new OpenQuestLogPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
