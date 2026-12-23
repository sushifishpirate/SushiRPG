package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> Client: opens Adam's voiced RPG dialogue screen. */
public record OpenAdamDialoguePayload() implements CustomPacketPayload {

    public static final Type<OpenAdamDialoguePayload> TYPE = new Type<>(Sushirpg.id("open_adam_dialogue"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenAdamDialoguePayload> CODEC =
            StreamCodec.unit(new OpenAdamDialoguePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
