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

        // ── 0. Starter Quest: Journey to the Village ──────────────────────
        register(new Quest(
                "reach_village",
                "Sanctuary Ahead",
                "Head towards the nearby village to find shelter and allies.",
                List.of(
                        new QuestObjective("visit_village", ObjectiveType.VISIT, "Reach the Village", "minecraft:village", 1)
                ),
                15L,
                List.of("5x Bread", "3x Emerald")
        ), List.of(
                "Welcome to the realm! Smoke rises from the village chimneys not far from here.",
                "Follow the compass guide and find safe harbor before night falls."
        ));

        // ── 0b. Adam Quest: A New Beginning (Part 1 & Part 2) ────────────
        register(new Quest(
                "a_new_beginning",
                "A New Beginning",
                "Follow Adam to Sebastian, the Master Smith of Valehart, who will introduce you to the basics of weapons and armor.",
                List.of(
                        new QuestObjective("talk_sebastian", ObjectiveType.TALK, "Follow Adam to Sebastian", "sebastian", 1)
                ),
                25L,
                List.of("Starter Gear")
        ), List.of(
                "Follow me. I'll help you get started."
        ));

        // ── 0c. Adam Quest 2: Clearing the Threat ─────────────────────────
        register(new Quest(
                "clearing_the_threat",
                "Clearing the Threat",
                "Accompany Adam to the monster camps threatening the nearby settlements. Eliminate the monsters and return to Adam.",
                List.of(
                        new QuestObjective("follow_adam_camps", ObjectiveType.TALK, "Follow Adam to the monster camps", "adam", 1),
                        new QuestObjective("defeat_goblins", ObjectiveType.KILL, "Defeat 5 Goblins", "sushirpg:goblin", 5),
                        new QuestObjective("defeat_goblin_king", ObjectiveType.KILL, "Defeat the Goblin King", "sushirpg:goblin_king", 1),
                        new QuestObjective("return_to_adam", ObjectiveType.TALK, "Return to Adam and speak with him", "adam", 1)
                ),
                50L,
                List.of("50 XP")
        ), List.of(
                "Stay close. It's not exactly the safest place around here."
        ));

        // ── 1. Farmer Quest: Zombie Slayer ─────────────────────────────────
        register(new Quest(
                "zombie1",
                "Crop Ravagers",
                "Eliminate undead zombies trampling the farmland.",
                List.of(
                        new QuestObjective("kill_zombies", ObjectiveType.KILL, "Kill 10 Zombies", "sushirpg:zombie", 10)
                ),
                26L,
                List.of("5x Emerald", "16x Bread")
        ), List.of(
                "Traveler! Thank the stars you're here. Night after night, undead shamblers claw through our fences.",
                "They trample the wheat and rot our harvest. If someone doesn't cull their numbers, we face famine!",
                "Slay 10 zombies for us, and I'll reward you with emeralds and fresh provisions."
        ));

        // ── 2. Fletcher Quest: Skeleton Hunter ─────────────────────────────
        register(new Quest(
                "skeleton1",
                "Rattling Bones",
                "Defeat hostile skeletons lurking in the forest canopy.",
                List.of(
                        new QuestObjective("kill_skeletons", ObjectiveType.KILL, "Kill 5 Skeletons", "sushirpg:skeleton", 5)
                ),
                20L,
                List.of("16x Arrow", "1x Bow")
        ), List.of(
                "Keep your head down, stranger. Those accursed bone-walkers have taken over the woodland ridge.",
                "Their arrows pierce through the fog before you even hear them draw their strings. Our scouts are pinned down.",
                "Bring down 5 skeletons so we can reclaim the tree line. I'll furnish you with fine fletcher stock!"
        ));

        // ── 3. Butcher Quest: Slime Infestation ────────────────────────────
        register(new Quest(
                "slime1",
                "Jelly Menace",
                "Cleanse the pastures of bouncy green slimes.",
                List.of(
                        new QuestObjective("kill_slimes", ObjectiveType.KILL, "Kill 5 Slimes", "sushirpg:green_slime", 5)
                ),
                30L,
                List.of("4x Cooked Beef", "4x Emerald")
        ), List.of(
                "Oi, watch your step! Those squishy, gelatinous pests have invaded our grazing pastures!",
                "They scare the cattle and leave sticky residue all over the fences.",
                "Squash 5 green slimes for me, and I'll cut you our finest prime roast!"
        ));

        // ── 4. Blacksmith Quest: Spider Exterminator ───────────────────────
        register(new Quest(
                "spider1",
                "Web of Shadows",
                "Clear venomous spiders infesting the local mining shafts.",
                List.of(
                        new QuestObjective("kill_spiders", ObjectiveType.KILL, "Kill 8 Spiders", "sushirpg:spider", 8)
                ),
                25L,
                List.of("4x Iron Ingot", "8x Torches")
        ), List.of(
                "Adventurer! Just the capable soul I've been waiting for. The old iron quarry is crawling with eight-legged horrors.",
                "Their webs clog up our minecarts, and the venom leaves my apprentices paralyzed for days.",
                "Clear out 8 spiders from the shafts, and I'll forge you some genuine iron ingots straight from the kiln!"
        ));

        // ── 5. Cleric Quest: First Blood ───────────────────────────────────
        register(new Quest(
                "first_blood",
                "Cleansing the Night",
                "Purge the surrounding darkness by slaying 10 zombies and 5 skeletons.",
                List.of(
                        new QuestObjective("kill_zombies",   ObjectiveType.KILL, "Kill 10 Zombies",  "sushirpg:zombie",   10),
                        new QuestObjective("kill_skeletons", ObjectiveType.KILL, "Kill 5 Skeletons", "sushirpg:skeleton",  5)
                ),
                40L,
                List.of("1x Golden Apple", "1x Iron Sword")
        ), List.of(
                "Peace be with you, traveler. A foul shroud of unlife hangs heavily over this countryside.",
                "Zombies rise from the earth while skeletal warriors haunt the barrows. The sacred ground must be cleansed.",
                "Vanquish 10 zombies and 5 skeletons to restore sanctity to the valley. The church shall grant you sacred blessing!"
        ));

        // ── 6. Villager Quest: Goblin Menace ────────────────────────────────
        register(new Quest(
                "goblin1",
                "Goblin Menace",
                "Hunt down troublesome goblins raiding our storerooms.",
                List.of(
                        new QuestObjective("kill_goblins", ObjectiveType.KILL, "Kill 5 Goblins", "sushirpg:goblin", 5)
                ),
                35L,
                List.of("8x Emerald", "6x Iron Ingot")
        ), List.of(
                "Keep your voice down, traveler! A band of cunning goblins has set up camp nearby.",
                "They sneak into our granaries at twilight and snatch anything not bolted to the floor!",
                "Slay 5 goblins to drive the rest away. I will reward you generously from our village treasury!"
        ));
    }
}
