package com.sushifishpirate.sushirpg.quest;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * In-memory registry of all quest definitions with flavorful dialogue.
 */
public final class QuestRegistry {

    private static final Map<String, Quest> QUESTS = new LinkedHashMap<>();
    private static final Map<String, List<String>> QUEST_DIALOGUES = new LinkedHashMap<>();

    private QuestRegistry() {}

    public static void register(Quest quest, List<String> offerDialogue) {
        String key = quest.id().toLowerCase(Locale.ROOT);
        QUESTS.put(key, quest);
        QUEST_DIALOGUES.put(key, offerDialogue);
    }

    public static Quest get(String id) {
        if (id == null) return null;
        return QUESTS.get(id.toLowerCase(Locale.ROOT));
    }

    public static List<String> getOfferDialogue(String id) {
        if (id == null) return List.of("Greetings, traveler. Stay safe out there.");
        return QUEST_DIALOGUES.getOrDefault(id.toLowerCase(Locale.ROOT),
                List.of("Greetings, traveler. I have a task that requires an able-bodied adventurer.",
                        "Will you lend our village a hand?"));
    }

    public static Collection<Quest> getAll() {
        return Collections.unmodifiableCollection(QUESTS.values());
    }

    public static Set<String> getAllIds() {
        return Collections.unmodifiableSet(QUESTS.keySet());
    }

    /** Registers starter quests bundled with the mod. */
    public static void registerDefaultQuests() {
        QUESTS.clear();
        QUEST_DIALOGUES.clear();
        // All quests cleared for full remake.
    }
}
