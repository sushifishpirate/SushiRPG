package com.sushifishpirate.sushirpg.quest;

/**
 * Immutable definition of a single quest objective.
 *
 * @param id            Unique id within the parent quest (e.g. "kill_zombies").
 * @param type          What kind of action fulfils this objective.
 * @param description   Human-readable label shown in the HUD (e.g. "Kill 10 Zombies").
 * @param target        Entity / item / location id (e.g. "minecraft:zombie").
 * @param requiredCount How many times the action must be performed.
 */
public record QuestObjective(
        String id,
        ObjectiveType type,
        String description,
        String target,
        int requiredCount
) {}
