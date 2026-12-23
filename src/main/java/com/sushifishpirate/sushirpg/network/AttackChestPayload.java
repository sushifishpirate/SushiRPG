package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/**
 * Client -> Server packet sent when the client attacks (left-clicks) an interaction entity for a dropped boss chest.
 */
public record AttackChestPayload(UUID interactionUuid) implements CustomPacketPayload {

    public static final Type<AttackChestPayload> TYPE =
            new Type<>(Sushirpg.id("attack_chest"));

    public static final StreamCodec<FriendlyByteBuf, AttackChestPayload> CODEC = new StreamCodec<>() {
        @Override
        public AttackChestPayload decode(FriendlyByteBuf buf) {
            return new AttackChestPayload(buf.readUUID());
        }

        @Override
        public void encode(FriendlyByteBuf buf, AttackChestPayload payload) {
            buf.writeUUID(payload.interactionUuid());
        }
    };

    @Override
    public Type<AttackChestPayload> type() {
        return TYPE;
    }
}
