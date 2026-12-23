package com.sushifishpirate.sushirpg.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-to-client packet instructing the client to open the RPG dialogue screen
 * for a specific Villager NPC.
 */
public record OpenDialoguePayload(
        int villagerId,
        String npcName,
        String questId,
        int dialogueState, // 0 = OFFER, 1 = IN_PROGRESS, 2 = READY_TO_TURN_IN, 3 = BUSY_WITH_OTHER
        List<String> dialogueLines
) implements CustomPacketPayload {

    public static final Type<OpenDialoguePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("sushirpg", "open_dialogue"));

    public static final StreamCodec<FriendlyByteBuf, OpenDialoguePayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public OpenDialoguePayload decode(FriendlyByteBuf buf) {
                    int villagerId = buf.readVarInt();
                    String npcName = buf.readUtf();
                    String questId = buf.readUtf();
                    int state = buf.readVarInt();
                    int lineCount = buf.readVarInt();
                    List<String> lines = new ArrayList<>(lineCount);
                    for (int i = 0; i < lineCount; i++) {
                        lines.add(buf.readUtf());
                    }
                    return new OpenDialoguePayload(villagerId, npcName, questId, state, lines);
                }

                @Override
                public void encode(FriendlyByteBuf buf, OpenDialoguePayload payload) {
                    buf.writeVarInt(payload.villagerId());
                    buf.writeUtf(payload.npcName());
                    buf.writeUtf(payload.questId());
                    buf.writeVarInt(payload.dialogueState());
                    buf.writeVarInt(payload.dialogueLines().size());
                    for (String line : payload.dialogueLines()) {
                        buf.writeUtf(line);
                    }
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
