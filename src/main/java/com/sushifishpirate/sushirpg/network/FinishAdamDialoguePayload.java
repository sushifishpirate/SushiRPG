package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> Server: player finished Adam's dialogue, force-start "A New Beginning". */
public record FinishAdamDialoguePayload() implements CustomPacketPayload {

    public static final Type<FinishAdamDialoguePayload> TYPE = new Type<>(Sushirpg.id("finish_adam_dialogue"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FinishAdamDialoguePayload> CODEC =
            StreamCodec.unit(new FinishAdamDialoguePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
