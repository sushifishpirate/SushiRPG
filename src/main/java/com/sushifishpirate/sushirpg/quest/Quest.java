package com.sushifishpirate.sushirpg.quest;

import java.util.List;

/**
 * Immutable definition of a quest.
 *
 * @param id          Unique quest id (e.g. "zombie1").
 * @param title       Display title shown in the HUD.
 * @param description Short flavour description.
 * @param objectives  Ordered list of objectives the player must complete.
 * @param xpReward    XP awarded to the player upon completion.
 * @param itemRewards Display labels for item/gear/gold rewards.
 */
public record Quest(
        String id,
        String title,
        String description,
        List<QuestObjective> objectives,
        long xpReward,
        List<String> itemRewards
) {
    public Quest(String id, String title, String description, List<QuestObjective> objectives, long xpReward) {
        this(id, title, description, objectives, xpReward, List.of());
    }

    public Quest(String id, String title, String description, List<QuestObjective> objectives) {
        this(id, title, description, objectives, 0L, List.of());
    }
}
