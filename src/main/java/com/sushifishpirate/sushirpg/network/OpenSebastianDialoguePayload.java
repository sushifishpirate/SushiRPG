package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> Client: opens Sebastian's Quest 1 dialogue screen. */
public record OpenSebastianDialoguePayload() implements CustomPacketPayload {

    public static final Type<OpenSebastianDialoguePayload> TYPE = new Type<>(Sushirpg.id("open_sebastian_dialogue"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSebastianDialoguePayload> CODEC =
            StreamCodec.unit(new OpenSebastianDialoguePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
