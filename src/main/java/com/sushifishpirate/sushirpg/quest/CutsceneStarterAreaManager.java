package com.sushifishpirate.sushirpg.quest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sushifishpirate.sushirpg.item.SushirpgItems;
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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Manages Cutscene Starter Areas created with CUTSCENE_STARTER_STICK.
 * Left-click blocks to select them (lime-green glow), then run:
 *   /sushirpg cutscenearea create <area> <cutscene>
 */
public final class CutsceneStarterAreaManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path SAVE_PATH = FabricLoader.getInstance().getConfigDir().resolve("sushirpg_cutscene_areas.json");
    private static final String BUNDLED_PATH = "/data/sushirpg/cutscene_areas.json";

    public static final class AreaData {
        public String area;
        public String cutscene;
        public List<int[]> blocks = new ArrayList<>();
    }

    private static final Map<UUID, List<BlockPos>> PENDING_SELECTIONS = new HashMap<>();
    private static final Map<BlockPos, UUID> GLOW_ENTITIES = new HashMap<>();
    private static final Map<String, AreaData> AREAS = new LinkedHashMap<>();
    private static int tickCounter = 0;

    private CutsceneStarterAreaManager() {}

    public static void register() {
        load();

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!player.getMainHandItem().is(SushirpgItems.CUTSCENE_STARTER_STICK)) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide() && world instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                List<BlockPos> list = PENDING_SELECTIONS.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>());
                BlockPos immutable = pos.immutable();
                if (!list.contains(immutable)) {
                    list.add(immutable);
                    spawnLimeGlow(sl, immutable);
                    sp.sendSystemMessage(Component.literal(
                        "§a[Cutscene Starter] §fAdded block #" + list.size() + " §7(" + immutable.getX() + ", " + immutable.getY() + ", " + immutable.getZ() + ")"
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
                    String tag = "csa_" + data.area.toLowerCase(Locale.ROOT);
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
                        sp.addTag(tag);
                        for (int[] b : data.blocks) {
                            removeGlow(sl, new BlockPos(b[0], b[1], b[2]));
                        }
                        String cs = data.cutscene.toLowerCase(Locale.ROOT);
                        if ("camp1".equals(cs) || "monstercamp".equals(cs)) {
                            MonsterCampCutsceneManager.triggerCamp(sl, sp);
                        }
                    }
                }
            }
        });
    }

    public static Set<String> getAreaNames() {
        return Collections.unmodifiableSet(AREAS.keySet());
    }

    public static int createArea(ServerPlayer player, String area, String cutscene) {
        List<BlockPos> selected = PENDING_SELECTIONS.remove(player.getUUID());
        if (selected == null || selected.isEmpty()) {
            player.sendSystemMessage(Component.literal("§c[Cutscene Starter] §fNo blocks selected! Left-click blocks with the stick first."));
            return 0;
        }
        AreaData data = new AreaData();
        data.area = area;
        data.cutscene = cutscene;
        for (BlockPos p : selected) {
            data.blocks.add(new int[]{p.getX(), p.getY(), p.getZ()});
        }
        AREAS.put(area.toLowerCase(Locale.ROOT), data);
        save();
        player.sendSystemMessage(Component.literal(
            "§a[Cutscene Starter] §fCreated area §e" + area + " §f(" + selected.size() + " blocks) for cutscene §b" + cutscene + "§f. Stick selection reset to 0."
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
            Files.writeString(SAVE_PATH, GSON.toJson(AREAS), StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }

    private static void load() {
        AREAS.clear();
        try (var in = CutsceneStarterAreaManager.class.getResourceAsStream(BUNDLED_PATH)) {
            if (in != null) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                Type type = new TypeToken<LinkedHashMap<String, AreaData>>() {}.getType();
                Map<String, AreaData> bundled = GSON.fromJson(json, type);
                if (bundled != null) AREAS.putAll(bundled);
            }
        } catch (IOException ignored) {}
        if (!Files.exists(SAVE_PATH)) return;
        try {
            String json = Files.readString(SAVE_PATH, StandardCharsets.UTF_8);
            Type type = new TypeToken<LinkedHashMap<String, AreaData>>() {}.getType();
            Map<String, AreaData> loaded = GSON.fromJson(json, type);
            if (loaded != null) AREAS.putAll(loaded);
        } catch (IOException ignored) {}
    }
}
