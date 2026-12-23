package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: player has chosen a class. Carries the class name string. */
public record ClassChosenPayload(String className) implements CustomPacketPayload {

    public static final Type<ClassChosenPayload> TYPE =
            new Type<>(Sushirpg.id("class_chosen"));

    public static final StreamCodec<FriendlyByteBuf, ClassChosenPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public ClassChosenPayload decode(FriendlyByteBuf buf) {
                    return new ClassChosenPayload(buf.readUtf(64));
                }

                @Override
                public void encode(FriendlyByteBuf buf, ClassChosenPayload payload) {
                    buf.writeUtf(payload.className(), 64);
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
