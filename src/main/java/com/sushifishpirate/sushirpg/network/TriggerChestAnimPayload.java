package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server → Client packet: triggers the totem-pop full-screen animation
 * with a custom chest item (identified by string key, e.g. "riftwake").
 */
public record TriggerChestAnimPayload(String chestKey) implements CustomPacketPayload {

    public static final Type<TriggerChestAnimPayload> TYPE =
            new Type<>(Sushirpg.id("trigger_chest_anim"));

    public static final StreamCodec<FriendlyByteBuf, TriggerChestAnimPayload> CODEC = new StreamCodec<>() {
        @Override
        public TriggerChestAnimPayload decode(FriendlyByteBuf buf) {
            return new TriggerChestAnimPayload(buf.readUtf(64));
        }

        @Override
        public void encode(FriendlyByteBuf buf, TriggerChestAnimPayload payload) {
            buf.writeUtf(payload.chestKey(), 64);
        }
    };

    @Override
    public Type<TriggerChestAnimPayload> type() {
        return TYPE;
    }
}
