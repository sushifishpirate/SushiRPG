package com.sushifishpirate.sushirpg.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Mutable tracking of a player's progress on a single quest instance.
 */
public class QuestProgress {

    public static final Codec<QuestProgress> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.unboundedMap(Codec.STRING, Codec.INT)
                    .fieldOf("progress")
                    .forGetter(qp -> qp.objectiveProgress),
            Codec.BOOL
                    .optionalFieldOf("completed", false)
                    .forGetter(qp -> qp.completed)
    ).apply(inst, QuestProgress::new));

    private final Map<String, Integer> objectiveProgress;
    private boolean completed;

    public QuestProgress() {
        this(new HashMap<>(), false);
    }

    public QuestProgress(Map<String, Integer> progress, boolean completed) {
        this.objectiveProgress = new HashMap<>(progress);
        this.completed = completed;
    }

    public int getProgress(String objectiveId) {
        return objectiveProgress.getOrDefault(objectiveId, 0);
    }

    public void setProgress(String objectiveId, int count) {
        objectiveProgress.put(objectiveId, count);
    }

    public void incrementProgress(String objectiveId) {
        objectiveProgress.merge(objectiveId, 1, Integer::sum);
    }

    public boolean isCompleted() {
        return completed;
    }

    public void markCompleted() {
        this.completed = true;
    }

    /** Whether every objective in the quest has reached its required count. */
    public boolean areAllObjectivesMet(Quest quest) {
        for (QuestObjective obj : quest.objectives()) {
            if (getProgress(obj.id()) < obj.requiredCount()) {
                return false;
            }
        }
        return true;
    }

    public boolean checkCompletion(Quest quest) {
        if (completed) return true;
        if (areAllObjectivesMet(quest)) {
            completed = true;
            return true;
        }
        return false;
    }
}
