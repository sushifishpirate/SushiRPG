package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server-to-Client packet that tells the client what RPG class the player currently has.
 * An empty string means no class chosen yet.
 */
public record SyncClassPayload(String className) implements CustomPacketPayload {

    public static final Type<SyncClassPayload> TYPE =
            new Type<>(Sushirpg.id("sync_class"));

    public static final StreamCodec<FriendlyByteBuf, SyncClassPayload> CODEC = new StreamCodec<>() {
        @Override
        public SyncClassPayload decode(FriendlyByteBuf buf) {
            return new SyncClassPayload(buf.readUtf(64));
        }

        @Override
        public void encode(FriendlyByteBuf buf, SyncClassPayload payload) {
            buf.writeUtf(payload.className(), 64);
        }
    };

    @Override
    public Type<SyncClassPayload> type() {
        return TYPE;
    }
}
