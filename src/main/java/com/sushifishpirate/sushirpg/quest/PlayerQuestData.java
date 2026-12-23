package com.sushifishpirate.sushirpg.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Per-player persistent quest data stored via Fabric Attachment API.
 * Enforces at most 1 active quest at a time.
 */
public class PlayerQuestData {

    // ── Codec ─────────────────────────────────────────────────────────────
    private static final Codec<PlayerQuestData> CODEC =
            RecordCodecBuilder.create(inst -> inst.group(
                    Codec.unboundedMap(Codec.STRING, QuestProgress.CODEC)
                            .fieldOf("quests")
                            .forGetter(d -> d.activeQuests)
            ).apply(inst, PlayerQuestData::new));

    // ── Attachment Type ───────────────────────────────────────────────────
    public static final AttachmentType<PlayerQuestData> TYPE =
            AttachmentRegistry.<PlayerQuestData>create(
                    Identifier.fromNamespaceAndPath("sushirpg", "player_quests"),
                    builder -> builder
                            .initializer(PlayerQuestData::new)
                            .persistent(CODEC)
                            .copyOnDeath()
            );

    // ── Data ───────────────────────────────────────────────────────────────
    private final Map<String, QuestProgress> activeQuests;

    public PlayerQuestData() {
        this(new HashMap<>());
    }

    public PlayerQuestData(Map<String, QuestProgress> quests) {
        this.activeQuests = new HashMap<>(quests);
    }

    public Map<String, QuestProgress> getActiveQuests() {
        return activeQuests;
    }

    /** Whether the player currently has any incomplete active quest. */
    public boolean hasActiveQuest() {
        for (QuestProgress qp : activeQuests.values()) {
            if (!qp.isCompleted()) return true;
        }
        return false;
    }

    /** Returns the ID of the current incomplete quest, or null if none. */
    public String getActiveQuestId() {
        for (Map.Entry<String, QuestProgress> entry : activeQuests.entrySet()) {
            if (!entry.getValue().isCompleted()) return entry.getKey();
        }
        return null;
    }

    /**
     * Starts a quest for the player.
     * @return true if accepted, false if the player already has an active quest.
     */
    public boolean startQuest(String questId) {
        if (hasActiveQuest()) {
            return false;
        }
        activeQuests.put(questId, new QuestProgress());
        return true;
    }

    public QuestProgress getProgress(String questId) {
        return activeQuests.get(questId);
    }

    public boolean hasQuest(String questId) {
        return activeQuests.containsKey(questId);
    }

    public void removeQuest(String questId) {
        activeQuests.remove(questId);
    }

    public void clearAll() {
        activeQuests.clear();
    }

    public boolean hasAnyQuest() {
        return !activeQuests.isEmpty();
    }
}
