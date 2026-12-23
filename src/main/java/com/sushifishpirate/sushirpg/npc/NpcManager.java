package com.sushifishpirate.sushirpg.npc;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.network.OpenDialoguePayload;
import com.sushifishpirate.sushirpg.network.QuestDialogueResponsePayload;
import com.sushifishpirate.sushirpg.quest.PlayerQuestData;
import com.sushifishpirate.sushirpg.quest.Quest;
import com.sushifishpirate.sushirpg.quest.QuestManager;
import com.sushifishpirate.sushirpg.quest.QuestProgress;
import com.sushifishpirate.sushirpg.quest.QuestRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;

import java.util.List;
import java.util.Optional;

/**
 * Server-side manager for Quest NPC Villagers.
 * <ul>
 *   <li>Marks 30% of villagers as Quest Givers with glowing outlines and dynamic names.</li>
 *   <li>Before interaction: Green glowing outline and bold green "???".</li>
 *   <li>After interaction: Green glowing outline and their actual name in green (e.g., "Villager Barnaby").</li>
 *   <li>When ready to turn in: Green glowing outline with "[!] <Name>".</li>
 *   <li>When a quest is completed, the villager permanently loses their glow and tag.</li>
 * </ul>
 */
public final class NpcManager {

    private static int tickCounter = 0;

    /** Scoreboard team name for the green glow on quest-giver villagers. */
    private static final String QUEST_GIVER_TEAM = "sushirpg_qg";

    private NpcManager() {}

    public static void register() {
        // Intercept right-click on villagers
        UseEntityCallback.EVENT.register((Player player, Level world, InteractionHand hand, Entity entity, EntityHitResult hitResult) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!(entity instanceof Villager villager)) return InteractionResult.PASS;

            // If the villager has already completed their quest, or is not a quest giver, let them be normal
            if (villager.entityTags().contains(NpcQuestData.TAG_COMPLETED) || !NpcQuestData.isQuestGiver(villager)) {
                return InteractionResult.PASS;
            }

            if (world.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            if (player instanceof ServerPlayer serverPlayer) {
                // Mark this villager as discovered by this player
                String discoverTag = getDiscoverTag(serverPlayer);
                if (!villager.entityTags().contains(discoverTag)) {
                    villager.addTag(discoverTag);
                }

                // Immediately update nametag to their actual name
                String npcName = NpcQuestData.getNpcName(villager);
                villager.setCustomName(Component.literal("§a" + npcName));
                villager.setCustomNameVisible(true);

                openNpcDialogue(serverPlayer, villager);
            }
            return InteractionResult.SUCCESS;
        });

        // Listen for dialogue choices from the client
        ServerPlayNetworking.registerGlobalReceiver(QuestDialogueResponsePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                int action = payload.action();
                String questId = payload.questId();
                int villagerId = payload.villagerId();

                if (action == 1) { // ACCEPT
                    QuestManager.assignQuest(player, questId);
                } else if (action == 0) { // DECLINE
                    player.sendSystemMessage(Component.literal("§7You declined the quest."));
                } else if (action == 2) { // CLAIM_REWARD
                    boolean claimed = QuestManager.claimQuestReward(player, questId);
                    if (claimed) {
                        Entity entity = player.level().getEntity(villagerId);
                        if (entity instanceof Villager villager) {
                            // Permanently retire this villager as a quest giver!
                            villager.addTag(NpcQuestData.TAG_COMPLETED);
                            villager.setCustomName(null);
                            villager.setCustomNameVisible(false);
                            villager.setGlowingTag(false);
                            // Remove from green glow team
                            removeFromQuestTeam(player.level().getScoreboard(), villager);
                            Sushirpg.LOGGER.info("[SushiRPG] Villager {} completed quest '{}' and returned to normal.",
                                    villager.getId(), questId);
                        }
                    }
                }
            });
        });

        // Periodic overhead marker update
        ServerTickEvents.END_LEVEL_TICK.register(world -> {
            if (++tickCounter % 20 != 0) return; // run once per second

            // Ensure the green glow team exists
            Scoreboard scoreboard = world.getScoreboard();
            PlayerTeam team = scoreboard.getPlayerTeam(QUEST_GIVER_TEAM);
            if (team == null) {
                team = scoreboard.addPlayerTeam(QUEST_GIVER_TEAM);
                team.setColor(Optional.of(TeamColor.GREEN));
                team.setNameTagVisibility(Team.Visibility.ALWAYS);
            }

            for (ServerPlayer player : world.players()) {
                AABB box = player.getBoundingBox().inflate(32.0);
                List<Villager> villagers = world.getEntitiesOfClass(Villager.class, box);
                PlayerQuestData questData = player.getAttachedOrCreate(PlayerQuestData.TYPE);
                String discoverTag = getDiscoverTag(player);

                for (Villager villager : villagers) {
                    // If completed, ensure custom name tag and glow are cleared and skip
                    if (villager.entityTags().contains(NpcQuestData.TAG_COMPLETED)) {
                        if (villager.isCustomNameVisible()) {
                            villager.setCustomName(null);
                            villager.setCustomNameVisible(false);
                        }
                        if (villager.hasGlowingTag()) {
                            villager.setGlowingTag(false);
                            removeFromQuestTeam(scoreboard, villager);
                        }
                        continue;
                    }

                    if (!NpcQuestData.isQuestGiver(villager)) continue;

                    String questId = NpcQuestData.getAssignedQuestId(villager);
                    Quest quest = QuestRegistry.get(questId);
                    QuestProgress progress = questData.getProgress(questId);

                    boolean discovered = villager.entityTags().contains(discoverTag);

                    // Enable glowing outline (team color makes it green)
                    if (!villager.hasGlowingTag()) {
                        villager.setGlowingTag(true);
                    }
                    addToQuestTeam(scoreboard, villager);

                    String npcName = NpcQuestData.getNpcName(villager);

                    // Set the overhead text based on state
                    if (progress != null && quest != null && progress.areAllObjectivesMet(quest)) {
                        // Ready to turn in — bold green exclamation with name
                        villager.setCustomName(Component.literal("§a§l[!] " + npcName));
                    } else if (discovered) {
                        // Already spoken to — green actual name
                        villager.setCustomName(Component.literal("§a" + npcName));
                    } else {
                        // Never spoken to — green bold "???"
                        villager.setCustomName(Component.literal("§a§l???"));
                    }
                    villager.setCustomNameVisible(true);
                }
            }
        });
    }

    /** Generates a per-player discovery tag for a villager entity. */
    private static String getDiscoverTag(ServerPlayer player) {
        return "sushirpg:disc_" + player.getStringUUID().substring(0, 8);
    }

    /** Adds a villager to the green-glow scoreboard team. */
    private static void addToQuestTeam(Scoreboard scoreboard, Villager villager) {
        PlayerTeam team = scoreboard.getPlayerTeam(QUEST_GIVER_TEAM);
        if (team != null) {
            String entityScoreId = villager.getStringUUID();
            if (!team.getPlayers().contains(entityScoreId)) {
                scoreboard.addPlayerToTeam(entityScoreId, team);
            }
        }
    }

    /** Removes a villager from the green-glow scoreboard team. */
    private static void removeFromQuestTeam(Scoreboard scoreboard, Villager villager) {
        PlayerTeam team = scoreboard.getPlayerTeam(QUEST_GIVER_TEAM);
        if (team != null) {
            String entityScoreId = villager.getStringUUID();
            scoreboard.removePlayerFromTeam(entityScoreId, team);
        }
    }

    private static void openNpcDialogue(ServerPlayer player, Villager villager) {
        String questId = NpcQuestData.getAssignedQuestId(villager);
        Quest quest = QuestRegistry.get(questId);
        String npcName = NpcQuestData.getNpcName(villager);

        PlayerQuestData data = player.getAttachedOrCreate(PlayerQuestData.TYPE);
        QuestProgress progress = data.getProgress(questId);

        int dialogueState;
        List<String> lines;

        if (progress != null && quest != null) {
            if (progress.areAllObjectivesMet(quest)) {
                // State 2: Ready to turn in!
                dialogueState = 2;
                lines = List.of(
                        "By the heavens, you actually returned! You vanquished those fiends and made our lands safe again.",
                        "The entire village owes you a debt of gratitude. Take your reward—you've more than earned it, hero!"
                );
            } else {
                // State 1: In progress reminder
                dialogueState = 1;
                lines = List.of(
                        "How fares the hunt, traveler? Those monsters are still roaming nearby, terrorizing our people.",
                        "Remember your task and stay alert out there. Return to me once every beast is slain!"
                );
            }
        } else if (data.hasActiveQuest()) {
            // State 3: Already busy with another quest
            dialogueState = 3;
            String currentQuestId = data.getActiveQuestId();
            Quest currentQuest = QuestRegistry.get(currentQuestId);
            String currentTitle = (currentQuest != null) ? currentQuest.title() : "another mission";
            lines = List.of(
                    "Greetings, adventurer. I see you are already committed to '" + currentTitle + "'.",
                    "A true hero finishes what they begin! Complete your active quest first, then return to me."
            );
        } else {
            // State 0: Offer new quest
            dialogueState = 0;
            lines = QuestRegistry.getOfferDialogue(questId);
        }

        ServerPlayNetworking.send(player, new OpenDialoguePayload(
                villager.getId(),
                npcName,
                questId,
                dialogueState,
                lines
        ));
    }
}
