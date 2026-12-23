package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: open the class selection screen. Carries no data. */
public record StartClassSelectionPayload() implements CustomPacketPayload {

    public static final Type<StartClassSelectionPayload> TYPE =
            new Type<>(Sushirpg.id("start_class_selection"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StartClassSelectionPayload> CODEC =
            StreamCodec.unit(new StartClassSelectionPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
