package com.sushifishpirate.sushirpg.npc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.item.SushirpgItems;
import com.sushifishpirate.sushirpg.quest.QuestManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Manages Quest Starter Areas created with NPC_WALKING_PATH_QUEST_STARTING_STICK.
 * Selected blocks glow lime green (0x55FF55) until a player steps on them,
 * which unglows the blocks and starts/continues the configured quest & stage.
 */
public final class QuestStarterAreaManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("sushirpg_quest_starter_areas.json");

    public static final class AreaData {
        public String area;
        public String quest;
        public String stage;
        public List<int[]> blocks = new ArrayList<>();
    }

    private static final Map<UUID, List<BlockPos>> PENDING_SELECTIONS = new HashMap<>();
    private static final Map<BlockPos, UUID> GLOW_ENTITIES = new HashMap<>();
    private static final Map<String, AreaData> AREAS = new LinkedHashMap<>();
    private static final Map<String, java.util.function.Consumer<ServerPlayer>> STAGE_DIALOGUE_TRIGGERS = Map.of(
        "a_new_beginning:stage_1", sp -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
            sp, new com.sushifishpirate.sushirpg.network.OpenAdamDialoguePayload()),
        "a_new_beginning:stage_3", sp -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
            sp, new com.sushifishpirate.sushirpg.network.OpenSebastianDialoguePayload()),
        "clearing_the_threat:stage_1", sp -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
            sp, new com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage1Payload())
    );
    private static final Map<String, java.util.function.Predicate<ServerPlayer>> STAGE_PREREQUISITES = Map.of(
        "a_new_beginning:stage_2", sp -> sp.entityTags().contains("ADAM_QUEST_1_COMPLETED"),
        "a_new_beginning:stage_3", sp -> sp.entityTags().contains("ADAM_QUEST_1_COMPLETED"),
        "a_new_beginning:stage_4", sp -> sp.entityTags().contains("SEBASTIAN_QUEST_1_COMPLETED"),
        "clearing_the_threat:stage_1", sp -> sp.entityTags().contains("QUEST_1_COMPLETED"),
        "clearing_the_threat:stage_2", sp -> sp.entityTags().contains("ADAM_QUEST_2_STAGE1_COMPLETED"),
        "clearing_the_threat:stage_3", sp -> sp.entityTags().contains("clearing_the_threat_stage_2")
    );
    private static int tickCounter = 0;

    private QuestStarterAreaManager() {}

    public static void register() {
        load();

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!player.getMainHandItem().is(SushirpgItems.NPC_WALKING_PATH_QUEST_STARTING_STICK)) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide() && world instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                List<BlockPos> list = PENDING_SELECTIONS.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>());
                BlockPos immutable = pos.immutable();
                if (!list.contains(immutable)) {
                    list.add(immutable);
                    spawnLimeGlow(sl, immutable);
                    sp.sendSystemMessage(Component.literal(
                        "§a[Quest Starter] §fAdded block #" + list.size() + " §7(" + immutable.getX() + ", " + immutable.getY() + ", " + immutable.getZ() + ")"
                    ));
                }
            }
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 5 != 0 || AREAS.isEmpty()) return;

            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                if (!(sp.level() instanceof ServerLevel sl)) continue;
                BlockPos feet = sp.blockPosition();
                BlockPos below = feet.below();

                for (AreaData data : AREAS.values()) {
                    String tag = "qsa_" + data.area.toLowerCase(Locale.ROOT);
                    if (sp.entityTags().contains(tag)) continue;

                    boolean stepped = false;
                    for (int[] b : data.blocks) {
                        if ((b[0] == feet.getX() && b[1] == feet.getY() && b[2] == feet.getZ())
                            || (b[0] == below.getX() && b[1] == below.getY() && b[2] == below.getZ())) {
                            stepped = true;
                            break;
                        }
                    }

                    if (stepped) {
                        String qLower = data.quest.toLowerCase(Locale.ROOT);
                        String sLower = data.stage.toLowerCase(Locale.ROOT).replaceAll("^(stage)(\\d+)$", "$1_$2");
                        String stageKey = qLower + ":" + sLower;

                        // Do not activate (or consume/unglow) if prerequisite quest/stage is not met
                        var prereq = STAGE_PREREQUISITES.get(stageKey);
                        if (prereq != null && !prereq.test(sp)) {
                            continue;
                        }

                        sp.addTag(tag);
                        // Unglow all blocks in this area
                        for (int[] b : data.blocks) {
                            removeGlow(sl, new BlockPos(b[0], b[1], b[2]));
                        }
                        // Start or continue the quest & stage (trigger dialogues first for any quest+stage that has one)
                        sp.addTag(qLower + "_" + sLower);
                        var dialogueTrigger = STAGE_DIALOGUE_TRIGGERS.get(stageKey);
                        if (dialogueTrigger != null) {
                            dialogueTrigger.accept(sp);
                        } else {
                            QuestManager.assignQuest(sp, data.quest);
                        }
                    }
                }
            }
        });
    }

    public static Set<String> getAreaNames() {
        return Collections.unmodifiableSet(AREAS.keySet());
    }

    public static int createArea(ServerPlayer player, String area, String quest, String stage) {
        List<BlockPos> selected = PENDING_SELECTIONS.remove(player.getUUID());
        if (selected == null || selected.isEmpty()) {
            player.sendSystemMessage(Component.literal("§c[Quest Starter] §fNo blocks selected! Left-click blocks with the stick first."));
            return 0;
        }
        AreaData data = new AreaData();
        data.area = area;
        data.quest = quest;
        data.stage = stage;
        for (BlockPos p : selected) {
            data.blocks.add(new int[]{p.getX(), p.getY(), p.getZ()});
        }
        AREAS.put(area.toLowerCase(Locale.ROOT), data);
        save();
        player.sendSystemMessage(Component.literal(
            "§a[Quest Starter] §fCreated area §e" + area + " §f(" + selected.size() + " blocks) for §b" + quest + " §7[" + stage + "]§f. Stick selection reset to 0."
        ));
        return 1;
    }

    private static void spawnLimeGlow(ServerLevel level, BlockPos pos) {
        if (GLOW_ENTITIES.containsKey(pos)) return;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(
            net.minecraft.resources.Identifier.withDefaultNamespace("block_display")
        );
        var entity = type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        if (entity instanceof net.minecraft.world.entity.Display.BlockDisplay display) {
            display.setPos(pos.getX(), pos.getY(), pos.getZ());
            display.setBlockState(level.getBlockState(pos));
            display.setGlowingTag(true);
            display.setGlowColorOverride(0x55FF55);
            level.addFreshEntity(display);
            GLOW_ENTITIES.put(pos, display.getUUID());
        }
    }

    private static void removeGlow(ServerLevel level, BlockPos pos) {
        UUID id = GLOW_ENTITIES.remove(pos);
        if (id != null) {
            var e = level.getEntity(id);
            if (e != null) e.discard();
        }
    }

    private static void save() {
        try {
            Files.createDirectories(SAVE_PATH.getParent());
            Files.writeString(SAVE_PATH, GSON.toJson(AREAS));
        } catch (IOException ignored) {}
    }

    private static void load() {
        AREAS.clear();
        try (var in = QuestStarterAreaManager.class.getResourceAsStream("/data/sushirpg/quest_starter_areas.json")) {
            if (in != null) {
                String json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                Type type = new TypeToken<LinkedHashMap<String, AreaData>>() {}.getType();
                Map<String, AreaData> bundled = GSON.fromJson(json, type);
                if (bundled != null) {
                    AREAS.putAll(bundled);
                }
            }
        } catch (IOException ignored) {}
        if (!Files.exists(SAVE_PATH)) return;
        try {
            String json = Files.readString(SAVE_PATH);
            Type type = new TypeToken<LinkedHashMap<String, AreaData>>() {}.getType();
            Map<String, AreaData> loaded = GSON.fromJson(json, type);
            if (loaded != null) {
                AREAS.putAll(loaded);
            }
        } catch (IOException ignored) {}
    }
}
