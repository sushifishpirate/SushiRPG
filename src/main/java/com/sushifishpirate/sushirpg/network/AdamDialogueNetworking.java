package com.sushifishpirate.sushirpg.network;

import com.sushifishpirate.sushirpg.quest.QuestManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class AdamDialogueNetworking {

    private AdamDialogueNetworking() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(OpenAdamDialoguePayload.TYPE, OpenAdamDialoguePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(FinishAdamDialoguePayload.TYPE, FinishAdamDialoguePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenAdamQuest2Stage1Payload.TYPE, OpenAdamQuest2Stage1Payload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StartMonsterCampCutscenePayload.TYPE, StartMonsterCampCutscenePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(FinishAdamQuest2Stage1Payload.TYPE, FinishAdamQuest2Stage1Payload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenSebastianDialoguePayload.TYPE, OpenSebastianDialoguePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(FinishSebastianDialoguePayload.TYPE, FinishSebastianDialoguePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenQuestLogPayload.TYPE, OpenQuestLogPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OpenQuestLogPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> com.sushifishpirate.sushirpg.quest.QuestLogMenu.openMain(context.player()));
        });

        ServerPlayNetworking.registerGlobalReceiver(FinishSebastianDialoguePayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                com.sushifishpirate.sushirpg.data.SushiDataManager.clearActiveDialogue(player);
                player.addTag("SEBASTIAN_QUEST_1_COMPLETED");
                QuestManager.assignQuest(player, "a_new_beginning");
                com.sushifishpirate.sushirpg.npc.SebForgeShopMenu.open(player);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(FinishAdamDialoguePayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                com.sushifishpirate.sushirpg.data.SushiDataManager.clearActiveDialogue(player);
                player.addTag("ADAM_QUEST_1_COMPLETED");
                QuestManager.assignQuest(player, "a_new_beginning");
                var npcs = player.level().getEntitiesOfClass(
                        com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class,
                        player.getBoundingBox().inflate(32.0));
                var walkPath = com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPath("adam_quest1_walk_to_seb_first_time");
                for (var npc : npcs) {
                    npc.setQuestStarted(true);
                    if (!walkPath.isEmpty()) {
                        npc.startTestWalk(walkPath);
                    }
                }
                com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.hideWaypoint(player.level(), "test");
                com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.showWaypoint(player.level(), "adam_waypoint_after_walking_up_to_sebastian");
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(FinishAdamQuest2Stage1Payload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                var player = context.player();
                com.sushifishpirate.sushirpg.data.SushiDataManager.clearActiveDialogue(player);
                player.addTag("ADAM_QUEST_2_STAGE1_COMPLETED");
                QuestManager.assignQuest(player, "clearing_the_threat");
                var npcs = player.level().getEntitiesOfClass(
                        com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class,
                        player.getBoundingBox().inflate(128.0));
                var lookingPath = com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPath("adam_quest2_looking_at_monster_camp");
                var walkCampPath = com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPath("adam_quest2_walk_to_monster_camp");
                for (var npc : npcs) {
                    npc.startChainedPaths(walkCampPath, 0.26 * 1.30, lookingPath, 0.26);
                    final var targetPlayer = player;
                    npc.setOnPathsFinished(() -> {
                        if (targetPlayer.entityTags().contains("ADAM_QUEST_2_STAGE2_COMPLETED")) return;
                        targetPlayer.addTag("ADAM_QUEST_2_STAGE2_COMPLETED");
                        targetPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bAdam §7> §fThere... that's the place."));
                        targetPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bAdam §7> §fJust as the gatherers described. Definitely not human."));
                        targetPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bAdam §7> §fBefore you head in, take this. It's a small health potion. You might need it out there."));
                        targetPlayer.getInventory().add(new net.minecraft.world.item.ItemStack(com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_SMALL));
                        targetPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bAdam §7> §fI'll stay back here. I don't want to get in your way."));
                        targetPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bAdam §7> §fYou're equipped now, so let's see what you can do."));
                        targetPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal("§bAdam §7> §fBe careful out there. I'll be waiting for you."));
                    });
                }
                com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.hideWaypoint(player.level(), "adam_waypoint_after_walking_up_to_sebastian");
                com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.showWaypoint(player.level(), "adam_waypoint_after_walking_up_to_monster_camp1");
            });
        });
    }
}
