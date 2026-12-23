package com.sushifishpirate.sushirpg.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-to-client payload syncing active quest progress, ready-to-turn-in status, and rewards.
 */
public record SyncQuestPayload(List<QuestEntry> quests) implements CustomPacketPayload {

    public static final Type<SyncQuestPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("sushirpg", "sync_quests"));

    public record ObjectiveEntry(
            String id,
            String description,
            int progress,
            int required,
            boolean complete
    ) {}

    public record QuestEntry(
            String questId,
            String title,
            String description,
            boolean completed,
            boolean readyToTurnIn,
            List<ObjectiveEntry> objectives,
            long xpReward,
            List<String> itemRewards
    ) {}

    public static final StreamCodec<FriendlyByteBuf, SyncQuestPayload> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SyncQuestPayload decode(FriendlyByteBuf buf) {
                    int questCount = buf.readVarInt();
                    List<QuestEntry> quests = new ArrayList<>(questCount);
                    for (int i = 0; i < questCount; i++) {
                        String questId   = buf.readUtf();
                        String title     = buf.readUtf();
                        String desc      = buf.readUtf();
                        boolean done     = buf.readBoolean();
                        boolean ready    = buf.readBoolean();
                        int objCount     = buf.readVarInt();
                        List<ObjectiveEntry> objs = new ArrayList<>(objCount);
                        for (int j = 0; j < objCount; j++) {
                            objs.add(new ObjectiveEntry(
                                    buf.readUtf(),
                                    buf.readUtf(),
                                    buf.readVarInt(),
                                    buf.readVarInt(),
                                    buf.readBoolean()
                            ));
                        }
                        long xpReward = buf.readVarLong();
                        int itemCount = buf.readVarInt();
                        List<String> items = new ArrayList<>(itemCount);
                        for (int k = 0; k < itemCount; k++) {
                            items.add(buf.readUtf());
                        }
                        quests.add(new QuestEntry(questId, title, desc, done, ready, objs, xpReward, items));
                    }
                    return new SyncQuestPayload(quests);
                }

                @Override
                public void encode(FriendlyByteBuf buf, SyncQuestPayload payload) {
                    buf.writeVarInt(payload.quests().size());
                    for (QuestEntry q : payload.quests()) {
                        buf.writeUtf(q.questId());
                        buf.writeUtf(q.title());
                        buf.writeUtf(q.description());
                        buf.writeBoolean(q.completed());
                        buf.writeBoolean(q.readyToTurnIn());
                        buf.writeVarInt(q.objectives().size());
                        for (ObjectiveEntry obj : q.objectives()) {
                            buf.writeUtf(obj.id());
                            buf.writeUtf(obj.description());
                            buf.writeVarInt(obj.progress());
                            buf.writeVarInt(obj.required());
                            buf.writeBoolean(obj.complete());
                        }
                        buf.writeVarLong(q.xpReward());
                        buf.writeVarInt(q.itemRewards().size());
                        for (String item : q.itemRewards()) {
                            buf.writeUtf(item);
                        }
                    }
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
