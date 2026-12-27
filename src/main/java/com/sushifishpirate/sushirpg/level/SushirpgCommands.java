package com.sushifishpirate.sushirpg.level;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sushifishpirate.sushirpg.quest.Quest;
import com.sushifishpirate.sushirpg.quest.QuestManager;
import com.sushifishpirate.sushirpg.quest.QuestRegistry;
import com.sushifishpirate.sushirpg.quest.UiLayoutConfig;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Collections;

/**
 * Commands for Sushi RPG:
 * <ul>
 *   <li>{@code /sushirpg givequest <targets> <questId>}</li>
 *   <li>{@code /sushirpg givequest <questId>} (for self)</li>
 *   <li>{@code /sushirpg clearquest [targets]}</li>
 *   <li>{@code /sushirpg xp add <amount> [targets]}</li>
 *   <li>{@code /sushirpg xp set <amount> [targets]}</li>
 *   <li>{@code /sushirpg level set <level> [targets]}</li>
 *   <li>{@code /sushirpg reload}</li>
 * </ul>
 */
public final class SushirpgCommands {

    private SushirpgCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register(SushirpgCommands::registerCommands);
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher,
                                         CommandBuildContext buildContext,
                                         Commands.CommandSelection environment) {
        dispatcher.register(
            Commands.literal("quest")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("reset")
                    .then(Commands.argument("target", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(java.util.List.of("chapter-1", "quest-1"), builder))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String target = StringArgumentType.getString(ctx, "target").toLowerCase();
                            if ("chapter-1".equals(target) || "quest-1".equals(target)) {
                                player.removeTag("ADAM_QUEST_1_COMPLETED");
                                player.removeTag("SEBASTIAN_QUEST_1_COMPLETED");
                                player.removeTag("A_NEW_BEGINNING_COMPLETED");
                                QuestManager.clearQuests(player);
                                for (var adam : ctx.getSource().getLevel().getEntitiesOfClass(
                                        com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class,
                                        player.getBoundingBox().inflate(64.0))) {
                                    adam.setQuestStarted(false);
                                }
                                ctx.getSource().sendSuccess(() -> Component.literal("§aReset " + target + " for " + player.getName().getString()), true);
                                return 1;
                            }
                            ctx.getSource().sendFailure(Component.literal("Unknown reset target: " + target));
                            return 0;
                        })
                    )
                )
        );

        dispatcher.register(
            Commands.literal("npc")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("queststarterarea")
                    .then(Commands.literal("create")
                        .then(Commands.argument("area", StringArgumentType.word())
                            .suggests((ctx, builder) -> {
                                var names = com.sushifishpirate.sushirpg.npc.QuestStarterAreaManager.getAreaNames();
                                return SharedSuggestionProvider.suggest(names.isEmpty() ? java.util.List.of("camp_1") : names, builder);
                            })
                            .then(Commands.argument("quest", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.quest.QuestRegistry.getAllIds(), builder
                                ))
                                .then(Commands.argument("stage", StringArgumentType.word())
                                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        java.util.List.of("Stage_1", "Stage_2", "Stage_3", "Stage_4"), builder
                                    ))
                                    .executes(ctx -> {
                                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                                        String area = StringArgumentType.getString(ctx, "area");
                                        String quest = StringArgumentType.getString(ctx, "quest");
                                        String stage = StringArgumentType.getString(ctx, "stage");
                                        return com.sushifishpirate.sushirpg.npc.QuestStarterAreaManager.createArea(player, area, quest, stage);
                                    })
                                )
                            )
                        )
                    )
                )
                .then(Commands.literal("dialouge")
                    .then(Commands.literal("reset")
                        .then(Commands.argument("npc", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(java.util.List.of("adam", "sebastian"), builder))
                            .then(Commands.argument("dialougeNumber", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(java.util.List.of("dialouge-1"), builder))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String npc = StringArgumentType.getString(ctx, "npc").toLowerCase();
                                    String num = StringArgumentType.getString(ctx, "dialougeNumber").toLowerCase();
                                    if ("adam".equals(npc) && ("dialouge-1".equals(num) || "dialogue-1".equals(num) || "1".equals(num))) {
                                        player.removeTag("ADAM_QUEST_1_COMPLETED");
                                        for (var adam : ctx.getSource().getLevel().getEntitiesOfClass(
                                                com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class,
                                                player.getBoundingBox().inflate(64.0))) {
                                            adam.setQuestStarted(false);
                                        }
                                        ctx.getSource().sendSuccess(() -> Component.literal("§aReset Adam " + num), true);
                                        return 1;
                                    } else if ("sebastian".equals(npc) && ("dialouge-1".equals(num) || "dialogue-1".equals(num) || "1".equals(num))) {
                                        player.removeTag("SEBASTIAN_QUEST_1_COMPLETED");
                                        ctx.getSource().sendSuccess(() -> Component.literal("§aReset Sebastian " + num), true);
                                        return 1;
                                    }
                                    ctx.getSource().sendFailure(Component.literal("Unknown NPC or dialogue: " + npc + " " + num));
                                    return 0;
                                })
                            )
                        )
                    )
                )
                .then(Commands.literal("create")
                    .then(Commands.argument("path_name", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String pathName = StringArgumentType.getString(ctx, "path_name");
                            var recorded = com.sushifishpirate.sushirpg.npc.NpcPathManager.getRecordedPath(player.getUUID());
                            if (recorded.isEmpty()) {
                                ctx.getSource().sendFailure(Component.literal("No blocks recorded! Left-click blocks with the NPC WALKING PATH MAKER STICK first."));
                                return 0;
                            }
                            com.sushifishpirate.sushirpg.npc.NpcPathManager.savePath(pathName, recorded);
                            com.sushifishpirate.sushirpg.npc.NpcPathManager.clearRecordedPath(player.getUUID());
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                "Saved NPC path '" + pathName.toLowerCase() + "' (" + recorded.size() + " blocks). Stick reset to 0 blocks."
                            ), true);
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("testwalk")
                    .then(Commands.argument("npc", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(java.util.List.of("adam"), builder))
                        .then(Commands.argument("walking_path", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPathNames(), builder))
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String npcName = StringArgumentType.getString(ctx, "npc");
                                String pathName = StringArgumentType.getString(ctx, "walking_path");
                                if (!"adam".equalsIgnoreCase(npcName)) {
                                    ctx.getSource().sendFailure(Component.literal("Unknown NPC: " + npcName));
                                    return 0;
                                }
                                var path = com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPath(pathName);
                                if (path.isEmpty()) {
                                    ctx.getSource().sendFailure(Component.literal("Unknown walking path: " + pathName));
                                    return 0;
                                }
                                var npcs = ctx.getSource().getLevel().getEntitiesOfClass(
                                        com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class,
                                        player.getBoundingBox().inflate(64.0));
                                if (npcs.isEmpty()) {
                                    ctx.getSource().sendFailure(Component.literal("No Adam NPC found within 64 blocks."));
                                    return 0;
                                }
                                var nearest = npcs.stream().min(java.util.Comparator.comparingDouble(n -> n.distanceToSqr(player))).get();
                                nearest.startTestWalk(path);
                                ctx.getSource().sendSuccess(() -> Component.literal("Adam is test-walking path '" + pathName + "' (" + path.size() + " blocks)."), true);
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("walk")
                    .then(Commands.argument("path_name", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPathNames(), builder))
                        .then(Commands.argument("npc_name", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(java.util.List.of("adam"), builder))
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String pathName = StringArgumentType.getString(ctx, "path_name");
                                String npcName = StringArgumentType.getString(ctx, "npc_name");
                                if (!"adam".equalsIgnoreCase(npcName)) {
                                    ctx.getSource().sendFailure(Component.literal("Unknown NPC: " + npcName));
                                    return 0;
                                }
                                var path = com.sushifishpirate.sushirpg.npc.NpcPathManager.getSavedPath(pathName);
                                if (path.isEmpty()) {
                                    ctx.getSource().sendFailure(Component.literal("Unknown walking path: " + pathName));
                                    return 0;
                                }
                                var npcs = ctx.getSource().getLevel().getEntitiesOfClass(
                                        com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class,
                                        player.getBoundingBox().inflate(64.0));
                                if (npcs.isEmpty()) {
                                    ctx.getSource().sendFailure(Component.literal("No Adam NPC found within 64 blocks."));
                                    return 0;
                                }
                                var nearest = npcs.stream().min(java.util.Comparator.comparingDouble(n -> n.distanceToSqr(player))).get();
                                nearest.teleportAndWalk(path);
                                ctx.getSource().sendSuccess(() -> Component.literal("Teleported Adam to block #1 and started walking '" + pathName + "'."), true);
                                return 1;
                            })
                        )
                    )
                )
        );

        dispatcher.register(
            Commands.literal("flyspeed")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("normal")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        player.getAbilities().setFlyingSpeed(0.05f);
                        player.onUpdateAbilities();
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[FlySpeed] §fReset to normal (§e0.05§f)."), false);
                        return 1;
                    })
                )
                .then(Commands.argument("speed", FloatArgumentType.floatArg(0.1f, 100.0f))
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        float speed = FloatArgumentType.getFloat(ctx, "speed");
                        float actual = Math.max(0.005f, Math.min(1.0f, speed * 0.01f));
                        player.getAbilities().setFlyingSpeed(actual);
                        player.onUpdateAbilities();
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[FlySpeed] §fSet to §e" + speed + " §7(internal: " + String.format("%.3f", actual) + ")"), false);
                        return 1;
                    })
                )
        );

        dispatcher.register(
            Commands.literal("sushirpg")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))

                // ── /sushirpg mobpath <stick|save|list|remove> ──
                .then(Commands.literal("mobpath")
                    .then(Commands.literal("stick")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            com.sushifishpirate.sushirpg.mob.MobPathManager.giveStick(player);
                            return 1;
                        })
                    )
                    .then(Commands.literal("save")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String name = StringArgumentType.getString(ctx, "name");
                                return com.sushifishpirate.sushirpg.mob.MobPathManager.savePath(player, name);
                            })
                        )
                    )
                    .then(Commands.literal("list")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return com.sushifishpirate.sushirpg.mob.MobPathManager.listPaths(player);
                        })
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.mob.MobPathManager.getPathNames(), builder
                            ))
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String name = StringArgumentType.getString(ctx, "name");
                                return com.sushifishpirate.sushirpg.mob.MobPathManager.removePath(player, name);
                            })
                        )
                    )
                )

                // ── /sushirpg biome <wand|set|list|remove> ──
                .then(Commands.literal("biome")
                    .then(Commands.literal("wand")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            com.sushifishpirate.sushirpg.world.BiomeSetterManager.giveWand(player);
                            return 1;
                        })
                    )
                    .then(Commands.literal("set")
                        .then(Commands.argument("area_name", StringArgumentType.word())
                            .then(Commands.argument("biome_name", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    var biomes = ctx.getSource().getServer().registryAccess()
                                            .lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                                            .listElementIds()
                                            .map(k -> k.identifier().getPath());
                                    return SharedSuggestionProvider.suggest(biomes, builder);
                                })
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String area = StringArgumentType.getString(ctx, "area_name");
                                    String biome = StringArgumentType.getString(ctx, "biome_name");
                                    return com.sushifishpirate.sushirpg.world.BiomeSetterManager.setBiome(player, area, biome);
                                })
                            )
                        )
                    )
                    .then(Commands.literal("list")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            return com.sushifishpirate.sushirpg.world.BiomeSetterManager.listAreas(player);
                        })
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("area_name", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.world.BiomeSetterManager.getAreaNames(), builder
                            ))
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String area = StringArgumentType.getString(ctx, "area_name");
                                return com.sushifishpirate.sushirpg.world.BiomeSetterManager.removeArea(player, area);
                            })
                        )
                    )
                )

                // ── /sushirpg waypoint <create|remove|list> ──
                .then(Commands.literal("waypoint")
                    .then(Commands.literal("create")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .then(Commands.argument("color", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.getColorNames(), builder
                                ))
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    return com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.createWaypoint(
                                            p,
                                            StringArgumentType.getString(ctx, "name"),
                                            p.getX(), p.getY(), p.getZ(),
                                            StringArgumentType.getString(ctx, "color")
                                    );
                                })
                            )
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.getWaypointNames(), builder
                            ))
                            .executes(ctx -> com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.removeWaypoint(
                                    ctx.getSource().getPlayerOrException(),
                                    StringArgumentType.getString(ctx, "name")
                            ))
                        )
                    )
                    .then(Commands.literal("list")
                        .executes(ctx -> com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.listWaypoints(
                                ctx.getSource().getPlayerOrException()
                        ))
                    )
                )

                // ── /sushirpg cutscenearea create <area> <cutscene> ──
                .then(Commands.literal("cutscenearea")
                    .then(Commands.literal("create")
                        .then(Commands.argument("area", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.quest.CutsceneStarterAreaManager.getAreaNames().isEmpty()
                                            ? java.util.List.of("camp1")
                                            : com.sushifishpirate.sushirpg.quest.CutsceneStarterAreaManager.getAreaNames(),
                                    builder
                            ))
                            .then(Commands.argument("cutscene", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        java.util.List.of("camp1", "monstercamp"), builder
                                ))
                                .executes(ctx -> com.sushifishpirate.sushirpg.quest.CutsceneStarterAreaManager.createArea(
                                        ctx.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(ctx, "area"),
                                        StringArgumentType.getString(ctx, "cutscene")
                                ))
                            )
                        )
                    )
                )

                // ── /sushirpg cutscene monstercamp ──
                .then(Commands.literal("cutscene")
                    .then(Commands.literal("monstercamp")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            com.sushifishpirate.sushirpg.quest.MonsterCampCutsceneManager.startCutsceneForPlayer(player);
                            ctx.getSource().sendSuccess(() -> Component.literal("§a[SushiRPG] Playing Monster Camp cutscene."), false);
                            return 1;
                        })
                    )
                )

                // ── /sushirpg region <wand|create|list|remove|message|bypass> ──
                .then(Commands.literal("region")
                    .then(Commands.literal("wand")
                        .executes(ctx -> com.sushifishpirate.sushirpg.region.RegionBarrierManager.giveWand(
                                ctx.getSource().getPlayerOrException()
                        ))
                    )
                    .then(Commands.literal("bypass")
                        .executes(ctx -> com.sushifishpirate.sushirpg.region.RegionBarrierManager.toggleBypass(
                                ctx.getSource().getPlayerOrException()
                        ))
                    )
                    .then(Commands.literal("create")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(ctx -> com.sushifishpirate.sushirpg.region.RegionBarrierManager.createRegion(
                                    ctx.getSource().getPlayerOrException(),
                                    StringArgumentType.getString(ctx, "name")
                            ))
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.region.RegionBarrierManager.getRegionNames(), builder
                            ))
                            .executes(ctx -> com.sushifishpirate.sushirpg.region.RegionBarrierManager.removeRegion(
                                    ctx.getSource().getPlayerOrException(),
                                    StringArgumentType.getString(ctx, "name")
                            ))
                        )
                    )
                    .then(Commands.literal("message")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                    com.sushifishpirate.sushirpg.region.RegionBarrierManager.getRegionNames(), builder
                            ))
                            .then(Commands.argument("text", StringArgumentType.greedyString())
                                .executes(ctx -> com.sushifishpirate.sushirpg.region.RegionBarrierManager.setMessage(
                                        ctx.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(ctx, "name"),
                                        StringArgumentType.getString(ctx, "text")
                                ))
                            )
                        )
                    )
                    .then(Commands.literal("list")
                        .executes(ctx -> com.sushifishpirate.sushirpg.region.RegionBarrierManager.listRegions(
                                ctx.getSource().getPlayerOrException()
                        ))
                    )
                )

                // ── /sushirpg npcspawn <name> ──
                .then(Commands.literal("npcspawn")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            var names = new java.util.ArrayList<String>();
                            names.add("adam");
                            names.add("sebastian");
                            names.addAll(com.sushifishpirate.sushirpg.entity.CustomNpcEntity.ALL_NPC_NAMES);
                            return SharedSuggestionProvider.suggest(names, builder);
                        })
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String name = StringArgumentType.getString(ctx, "name").toLowerCase(java.util.Locale.ROOT);
                            var level = ctx.getSource().getLevel();
                            var worldBox = new net.minecraft.world.phys.AABB(-3000, -64, -3000, 3000, 320, 3000);
                            net.minecraft.world.entity.Mob existing = null;
                            net.minecraft.world.entity.Mob npc = null;
                            String display = name;
                            if ("adam".equals(name)) {
                                var list = level.getEntitiesOfClass(com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class, worldBox);
                                if (!list.isEmpty()) existing = list.getFirst();
                                display = "Adam";
                            } else if ("sebastian".equals(name)) {
                                var list = level.getEntitiesOfClass(com.sushifishpirate.sushirpg.entity.SebastianNpcEntity.class, worldBox);
                                if (!list.isEmpty()) existing = list.getFirst();
                                display = "Sebastian";
                            } else if (com.sushifishpirate.sushirpg.entity.CustomNpcEntity.ALL_NPC_NAMES.contains(name)) {
                                for (var e : level.getEntitiesOfClass(com.sushifishpirate.sushirpg.entity.CustomNpcEntity.class, worldBox)) {
                                    if (name.equalsIgnoreCase(e.getNpcType())) {
                                        existing = e;
                                        break;
                                    }
                                }
                                display = name;
                            } else {
                                ctx.getSource().sendFailure(Component.literal("Unknown NPC: " + name));
                                return 0;
                            }
                            if (existing != null) {
                                int ex = (int) Math.floor(existing.getX());
                                int ey = (int) Math.floor(existing.getY());
                                int ez = (int) Math.floor(existing.getZ());
                                String tpCmd = String.format("/tp @s %.2f %.2f %.2f", existing.getX(), existing.getY(), existing.getZ());
                                Component msg = Component.literal("§cThis NPC already has a place in the world §e(" + ex + ", " + ey + ", " + ez + ") ")
                                        .append(Component.literal("§a§l[Click to teleport]")
                                                .withStyle(style -> style
                                                        .withClickEvent(new net.minecraft.network.chat.ClickEvent.RunCommand(tpCmd))
                                                        .withUnderlined(true)));
                                player.sendSystemMessage(msg);
                                return 0;
                            }
                            if ("adam".equals(name)) {
                                npc = com.sushifishpirate.sushirpg.entity.SushirpgEntities.ADAM_NPC.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                            } else if ("sebastian".equals(name)) {
                                npc = com.sushifishpirate.sushirpg.entity.SushirpgEntities.SEBASTIAN_NPC.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                            } else {
                                var cn = com.sushifishpirate.sushirpg.entity.SushirpgEntities.CUSTOM_NPC.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                                if (cn != null) {
                                    cn.setNpcType(name);
                                }
                                npc = cn;
                            }
                            if (npc == null) {
                                ctx.getSource().sendFailure(Component.literal("Failed to spawn " + display + "."));
                                return 0;
                            }
                            npc.setPos(player.getX(), player.getY(), player.getZ());
                            npc.setYRot(player.getYRot());
                            npc.setYBodyRot(player.getYRot());
                            npc.setYHeadRot(player.getYRot());
                            level.addFreshEntity(npc);
                            String finalDisplay = display;
                            ctx.getSource().sendSuccess(() -> Component.literal("§aSpawned NPC: §e" + finalDisplay), true);
                            return 1;
                        })
                    )
                )

                // ── /sushirpg npcremove <name> ──
                .then(Commands.literal("npcremove")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            var names = new java.util.ArrayList<String>();
                            names.add("adam");
                            names.add("sebastian");
                            names.addAll(com.sushifishpirate.sushirpg.entity.CustomNpcEntity.ALL_NPC_NAMES);
                            return SharedSuggestionProvider.suggest(names, builder);
                        })
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "name").toLowerCase(java.util.Locale.ROOT);
                            var level = ctx.getSource().getLevel();
                            var worldBox = new net.minecraft.world.phys.AABB(-3000, -64, -3000, 3000, 320, 3000);
                            int removed = 0;
                            String display = name;
                            if ("adam".equals(name)) {
                                display = "Adam";
                                for (var e : level.getEntitiesOfClass(com.sushifishpirate.sushirpg.entity.AdamNpcEntity.class, worldBox)) {
                                    e.discard();
                                    removed++;
                                }
                            } else if ("sebastian".equals(name)) {
                                display = "Sebastian";
                                for (var e : level.getEntitiesOfClass(com.sushifishpirate.sushirpg.entity.SebastianNpcEntity.class, worldBox)) {
                                    e.discard();
                                    removed++;
                                }
                            } else if (com.sushifishpirate.sushirpg.entity.CustomNpcEntity.ALL_NPC_NAMES.contains(name)) {
                                for (var e : level.getEntitiesOfClass(com.sushifishpirate.sushirpg.entity.CustomNpcEntity.class, worldBox)) {
                                    if (name.equalsIgnoreCase(e.getNpcType())) {
                                        e.discard();
                                        removed++;
                                    }
                                }
                            } else {
                                ctx.getSource().sendFailure(Component.literal("Unknown NPC: " + name));
                                return 0;
                            }
                            if (removed == 0) {
                                ctx.getSource().sendFailure(Component.literal("§cNo NPC found in the world: §e" + display));
                                return 0;
                            }
                            String finalDisplay = display;
                            int finalRemoved = removed;
                            ctx.getSource().sendSuccess(() -> Component.literal("§aRemoved NPC: §e" + finalDisplay + " §7(" + finalRemoved + ")"), true);
                            return 1;
                        })
                    )
                )

                // ── /sushirpg givequest <targets> <questId> ──
                .then(Commands.literal("givequest")
                    .then(Commands.argument("targets", EntityArgument.players())
                        .then(Commands.argument("quest", StringArgumentType.word())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(QuestRegistry.getAllIds(), builder))
                            .executes(ctx -> {
                                Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                                String questId = StringArgumentType.getString(ctx, "quest");
                                return giveQuest(ctx.getSource(), targets, questId);
                            })
                        )
                    )
                    .then(Commands.argument("quest", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(QuestRegistry.getAllIds(), builder))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String questId = StringArgumentType.getString(ctx, "quest");
                            return giveQuest(ctx.getSource(), Collections.singleton(player), questId);
                        })
                    )
                )

                // ── /sushirpg clearquest [targets] ──
                .then(Commands.literal("clearquest")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        QuestManager.clearQuests(player);
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "§aCleared active quest for " + player.getName().getString()), true);
                        return 1;
                    })
                    .then(Commands.argument("targets", EntityArgument.players())
                        .executes(ctx -> {
                            Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                            for (ServerPlayer player : targets) {
                                QuestManager.clearQuests(player);
                            }
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "§aCleared active quest for " + targets.size() + " player(s)."), true);
                            return targets.size();
                        })
                    )
                )

                // ── /sushirpg xp add / set ──
                .then(Commands.literal("xp")
                    .then(Commands.literal("add")
                        .then(Commands.argument("amount", LongArgumentType.longArg(1))
                            .executes(ctx -> addXp(ctx.getSource(), Collections.singleton(ctx.getSource().getPlayerOrException()), LongArgumentType.getLong(ctx, "amount")))
                            .then(Commands.argument("targets", EntityArgument.players())
                                 .executes(ctx -> addXp(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"), LongArgumentType.getLong(ctx, "amount"))))))
                    .then(Commands.literal("set")
                        .then(Commands.argument("amount", LongArgumentType.longArg(0))
                            .executes(ctx -> setXp(ctx.getSource(), Collections.singleton(ctx.getSource().getPlayerOrException()), LongArgumentType.getLong(ctx, "amount")))
                            .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> setXp(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"), LongArgumentType.getLong(ctx, "amount")))))))

                // ── /sushirpg level set ──
                .then(Commands.literal("level")
                    .then(Commands.literal("set")
                        .then(Commands.argument("level", IntegerArgumentType.integer(0, 1000))
                            .executes(ctx -> setLevel(ctx.getSource(), Collections.singleton(ctx.getSource().getPlayerOrException()), IntegerArgumentType.getInteger(ctx, "level")))
                            .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> setLevel(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets"), IntegerArgumentType.getInteger(ctx, "level")))))))

                // ── /sushirpg summonportal <tier> ──
                .then(Commands.literal("summonportal")
                    .then(Commands.argument("tier", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                com.sushifishpirate.sushirpg.dungeon.DungeonTier.getAllNames(), builder))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String tierStr = StringArgumentType.getString(ctx, "tier");
                            com.sushifishpirate.sushirpg.dungeon.DungeonTier tier =
                                    com.sushifishpirate.sushirpg.dungeon.DungeonTier.fromString(tierStr);
                            if (tier == null) {
                                ctx.getSource().sendFailure(Component.literal("§cInvalid tier! Use Tier-E, Tier-D, Tier-C, Tier-B, Tier-A, or Tier-S."));
                                return 0;
                            }
                            com.sushifishpirate.sushirpg.dungeon.DungeonPortalEntity portal =
                                    com.sushifishpirate.sushirpg.dungeon.DungeonPortalEntity.create(player.level(), tier, false);
                            var look = player.getLookAngle();
                            portal.setPos(player.getX() + look.x * 3.0, player.getY(), player.getZ() + look.z * 3.0);
                            player.level().addFreshEntity(portal);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    tier.colorCode + "Summoned " + tier.displayName + " Dungeon Portal!"), true);
                            return 1;
                        })
                    )
                )

                // ── /sushirpg stats addpoints <amount> [targets] ──
                .then(Commands.literal("stats")
                    .then(Commands.literal("addpoints")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                com.sushifishpirate.sushirpg.stats.PlayerStatsData.StatsSnapshot s = com.sushifishpirate.sushirpg.stats.PlayerStatsData.get(player);
                                com.sushifishpirate.sushirpg.stats.PlayerStatsData.set(player, s.withAvailablePoints(s.availablePoints() + amount));
                                com.sushifishpirate.sushirpg.stats.PlayerStatsManager.syncToClient(player);
                                ctx.getSource().sendSuccess(() -> Component.literal("§aAdded §e" + amount + " §astat points to " + player.getScoreboardName()), true);
                                return amount;
                            })
                            .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> {
                                    Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    for (ServerPlayer player : targets) {
                                        com.sushifishpirate.sushirpg.stats.PlayerStatsData.StatsSnapshot s = com.sushifishpirate.sushirpg.stats.PlayerStatsData.get(player);
                                        com.sushifishpirate.sushirpg.stats.PlayerStatsData.set(player, s.withAvailablePoints(s.availablePoints() + amount));
                                        com.sushifishpirate.sushirpg.stats.PlayerStatsManager.syncToClient(player);
                                    }
                                    ctx.getSource().sendSuccess(() -> Component.literal("§aAdded §e" + amount + " §astat points to " + targets.size() + " player(s)."), true);
                                    return targets.size();
                                })
                            )
                        )
                    )
                )

                // ── /sushirpg intro [targets] ──
                .then(Commands.literal("intro")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        boolean started = com.sushifishpirate.sushirpg.intro.IntroServerManager.playIntro(player);
                        if (started) {
                            ctx.getSource().sendSuccess(() -> Component.literal("§aPlaying intro for " + player.getName().getString()), true);
                            return 1;
                        } else {
                            ctx.getSource().sendFailure(Component.literal("§cCannot play intro: player already in intro or client unavailable."));
                            return 0;
                        }
                    })
                    .then(Commands.argument("targets", EntityArgument.players())
                        .executes(ctx -> {
                            Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                            int count = 0;
                            for (ServerPlayer player : targets) {
                                if (com.sushifishpirate.sushirpg.intro.IntroServerManager.playIntro(player)) {
                                    count++;
                                }
                            }
                            final int c = count;
                            ctx.getSource().sendSuccess(() -> Component.literal("§aStarted intro for " + c + " player(s)."), true);
                            return count;
                        })
                    )
                )

                // ── /sushirpg class [select | get | reset | set] ──
                .then(Commands.literal("class")
                    .then(Commands.literal("select")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            com.sushifishpirate.sushirpg.rpgclass.PlayerClassData.clearPlayerClass(player);
                            com.sushifishpirate.sushirpg.network.ClassNetworking.syncClassToClient(player, "");
                            boolean ok = com.sushifishpirate.sushirpg.rpgclass.ClassManager.forceStartSelection(player);
                            if (ok) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§aOpened class selection for " + player.getName().getString()), true);
                                return 1;
                            } else {
                                ctx.getSource().sendFailure(Component.literal("§cCannot open class selection: already in selection."));
                                return 0;
                            }
                        })
                    )
                    .then(Commands.literal("get")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            com.sushifishpirate.sushirpg.rpgclass.RpgClass cls = com.sushifishpirate.sushirpg.rpgclass.PlayerClassData.getPlayerClass(player);
                            if (cls != null) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§aYour class: §e" + cls.name()), false);
                            } else {
                                ctx.getSource().sendSuccess(() -> Component.literal("§cYou have not chosen a class yet."), false);
                            }
                            return 1;
                        })
                    )
                    .then(Commands.literal("reset")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            com.sushifishpirate.sushirpg.rpgclass.PlayerClassData.clearPlayerClass(player);
                            com.sushifishpirate.sushirpg.network.ClassNetworking.syncClassToClient(player, "");
                            com.sushifishpirate.sushirpg.rpgclass.ClassManager.forceStartSelection(player);
                            ctx.getSource().sendSuccess(() -> Component.literal("§aReset class for " + player.getName().getString() + " and reopened selection."), true);
                            return 1;
                        })
                        .then(Commands.argument("targets", EntityArgument.players())
                            .executes(ctx -> {
                                Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                                for (ServerPlayer p : targets) {
                                    com.sushifishpirate.sushirpg.rpgclass.PlayerClassData.clearPlayerClass(p);
                                    com.sushifishpirate.sushirpg.network.ClassNetworking.syncClassToClient(p, "");
                                    com.sushifishpirate.sushirpg.rpgclass.ClassManager.forceStartSelection(p);
                                }
                                ctx.getSource().sendSuccess(() -> Component.literal("§aReset class and reopened selection for " + targets.size() + " player(s)."), true);
                                return targets.size();
                            })
                        )
                    )
                    .then(Commands.literal("set")
                        .then(Commands.argument("class", StringArgumentType.word())
                            .suggests((ctx, builder) -> {
                                for (com.sushifishpirate.sushirpg.rpgclass.RpgClass c : com.sushifishpirate.sushirpg.rpgclass.RpgClass.values()) {
                                    builder.suggest(c.name());
                                }
                                return builder.buildFuture();
                            })
                            .executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String name = StringArgumentType.getString(ctx, "class");
                                com.sushifishpirate.sushirpg.rpgclass.RpgClass cls = com.sushifishpirate.sushirpg.rpgclass.RpgClass.fromString(name);
                                if (cls == null) {
                                    ctx.getSource().sendFailure(Component.literal("§cUnknown class: " + name));
                                    return 0;
                                }
                                com.sushifishpirate.sushirpg.rpgclass.PlayerClassData.setPlayerClass(player, cls);
                                com.sushifishpirate.sushirpg.network.ClassNetworking.syncClassToClient(player, cls.name());
                                ctx.getSource().sendSuccess(() -> Component.literal("§aSet class to §e" + cls.name() + " §afor " + player.getName().getString()), true);
                                return 1;
                            })
                        )
                    )
                )

                // ── /sushirpg testchestanimation [riftwake] ──
                .then(Commands.literal("testchestanimation")
                    .then(Commands.argument("dropname", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                com.sushifishpirate.sushirpg.loot.BossLootManager.getAvailableDropKeys().isEmpty()
                                        ? java.util.List.of("riftwake")
                                        : com.sushifishpirate.sushirpg.loot.BossLootManager.getAvailableDropKeys(),
                                builder
                        ))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String dropName = StringArgumentType.getString(ctx, "dropname");
                            com.sushifishpirate.sushirpg.network.ChestAnimationNetworking.triggerForPlayer(player, dropName);
                            ctx.getSource().sendSuccess(() -> Component.literal("§a[SushiRPG] Triggered " + dropName + " Coffer Totem Pop Animation!"), true);
                            return 1;
                        })
                    )
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        com.sushifishpirate.sushirpg.network.ChestAnimationNetworking.triggerForPlayer(player, "riftwake");
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[SushiRPG] Triggered Riftwake Coffer Totem Pop Animation!"), true);
                        return 1;
                    })
                )

                // ── /sushirpg getbossdrop [chest/dropname] ──
                .then(Commands.literal("getbossdrop")
                    .then(Commands.argument("dropname", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                java.util.List.of("common_crate", "rare_crate", "epic_crate", "legendary_crate", "riftwake"),
                                builder
                        ))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String dropName = StringArgumentType.getString(ctx, "dropname");
                            com.sushifishpirate.sushirpg.loot.DroppedChestManager.triggerBossDrop(player, dropName);
                            ctx.getSource().sendSuccess(() -> Component.literal("§6[SushiRPG] Dropped Crate/Chest: §e" + dropName + "§6!"), true);
                            return 1;
                        })
                    )
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        com.sushifishpirate.sushirpg.loot.DroppedChestManager.triggerBossDrop(player, "common_crate");
                        ctx.getSource().sendSuccess(() -> Component.literal("§6[SushiRPG] Dropped Crate: §ecommon_crate§6!"), true);
                        return 1;
                    })
                )

                // ── /sushirpg spawntestmob <common|rare|epic|legendary> ──
                .then(Commands.literal("spawntestmob")
                    .then(Commands.argument("tier", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                java.util.List.of("common", "rare", "epic", "legendary"),
                                builder
                        ))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String tier = StringArgumentType.getString(ctx, "tier").toLowerCase(java.util.Locale.ROOT);
                            net.minecraft.world.entity.EntityType<com.sushifishpirate.sushirpg.entity.GoblinMobEntity> type;
                            switch (tier) {
                                case "rare" -> type = com.sushifishpirate.sushirpg.entity.SushirpgEntities.GOBLIN_SWORD;
                                case "epic" -> type = com.sushifishpirate.sushirpg.entity.SushirpgEntities.GOBLIN_SHAMAN;
                                case "legendary" -> type = com.sushifishpirate.sushirpg.entity.SushirpgEntities.GOBLIN_KING;
                                default -> type = com.sushifishpirate.sushirpg.entity.SushirpgEntities.GOBLIN_CLUB;
                            }
                            com.sushifishpirate.sushirpg.entity.GoblinMobEntity mob = type.create((net.minecraft.server.level.ServerLevel) player.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                            if (mob != null) {
                                mob.setPos(player.getX() + player.getLookAngle().x * 2.0, player.getY(), player.getZ() + player.getLookAngle().z * 2.0);
                                player.level().addFreshEntity(mob);
                                ctx.getSource().sendSuccess(() -> Component.literal("§a[SushiRPG] Spawned " + tier.toUpperCase() + " Goblin Mob!"), true);
                                return 1;
                            }
                            return 0;
                        })
                    )
                )

                // ── /sushirpg reload ──
                .then(Commands.literal("reload")
                    .executes(ctx -> {
                        MobXpConfig.load();
                        UiLayoutConfig.load();
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "§aReloaded " + MobXpConfig.getEntryCount()
                                + " mob XP entries + UI layout config."), true);
                        return 1;
                    }))
        );
    }

    private static int giveQuest(CommandSourceStack source, Collection<ServerPlayer> targets, String questId) {
        Quest quest = QuestRegistry.get(questId);
        if (quest == null) {
            source.sendFailure(Component.literal("§cUnknown quest: '" + questId + "'. Available: "
                    + String.join(", ", QuestRegistry.getAllIds())));
            return 0;
        }

        int successCount = 0;
        for (ServerPlayer player : targets) {
            int result = QuestManager.assignQuest(player, quest.id());
            if (result == 1) {
                successCount++;
            } else if (result == -2) {
                source.sendFailure(Component.literal("§c" + player.getName().getString()
                        + " already has an active quest! Use /sushirpg clearquest first."));
            }
        }

        if (successCount > 0) {
            final int count = successCount;
            source.sendSuccess(() -> Component.literal("§aAssigned quest '"
                    + quest.title() + "' to " + count + " player(s)."), true);
        }
        return successCount;
    }

    private static int addXp(CommandSourceStack source, Collection<ServerPlayer> targets, long amount) {
        for (ServerPlayer player : targets) {
            PlayerLevelManager.addXp(player, amount);
        }
        source.sendSuccess(() -> Component.literal("§aAdded " + amount + " XP to " + targets.size() + " player(s)."), true);
        return targets.size();
    }

    private static int setXp(CommandSourceStack source, Collection<ServerPlayer> targets, long amount) {
        for (ServerPlayer player : targets) {
            PlayerLevelManager.setXp(player, amount);
        }
        source.sendSuccess(() -> Component.literal("§aSet XP to " + amount + " for " + targets.size() + " player(s)."), true);
        return targets.size();
    }

    private static int setLevel(CommandSourceStack source, Collection<ServerPlayer> targets, int level) {
        for (ServerPlayer player : targets) {
            PlayerLevelManager.setLevel(player, level);
        }
        source.sendSuccess(() -> Component.literal("§aSet Level to " + level + " for " + targets.size() + " player(s)."), true);
        return targets.size();
    }
}
