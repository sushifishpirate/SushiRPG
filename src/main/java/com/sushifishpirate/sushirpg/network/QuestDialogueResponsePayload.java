package com.sushifishpirate.sushirpg.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Client-to-server response packet sent when the player clicks Accept Quest,
 * Decline Quest, or Claim Reward in the NPC dialogue screen.
 */
public record QuestDialogueResponsePayload(
        int villagerId,
        String questId,
        int action // 1 = ACCEPT, 0 = DECLINE, 2 = CLAIM_REWARD
) implements CustomPacketPayload {

    public static final Type<QuestDialogueResponsePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("sushirpg", "quest_dialogue_response"));

    public static final StreamCodec<FriendlyByteBuf, QuestDialogueResponsePayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public QuestDialogueResponsePayload decode(FriendlyByteBuf buf) {
                    return new QuestDialogueResponsePayload(
                            buf.readVarInt(),
                            buf.readUtf(),
                            buf.readVarInt()
                    );
                }

                @Override
                public void encode(FriendlyByteBuf buf, QuestDialogueResponsePayload payload) {
                    buf.writeVarInt(payload.villagerId());
                    buf.writeUtf(payload.questId());
                    buf.writeVarInt(payload.action());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
