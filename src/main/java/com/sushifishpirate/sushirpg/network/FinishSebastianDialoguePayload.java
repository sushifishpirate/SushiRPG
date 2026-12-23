package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> Server: player finished Sebastian's Quest 1 dialogue. */
public record FinishSebastianDialoguePayload() implements CustomPacketPayload {

    public static final Type<FinishSebastianDialoguePayload> TYPE = new Type<>(Sushirpg.id("finish_sebastian_dialogue"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FinishSebastianDialoguePayload> CODEC =
            StreamCodec.unit(new FinishSebastianDialoguePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
