package com.sushifishpirate.sushirpg.quest;

import com.sushifishpirate.sushirpg.entity.GoblinMobEntity;
import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import com.sushifishpirate.sushirpg.mob.MobPathManager;
import com.sushifishpirate.sushirpg.network.StartMonsterCampCutscenePayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.*;

/**
 * Manages the Quest 2 Monster Camp encounter:
 * - Spawns 5 goblins at exact coordinates (frozen during cutscene, 7-block aggro range)
 * - Spawns the static Goblin King at (278.5, 100, 66.5)
 * - Triggers the client camera pan cutscene
 * - Unlocks the Goblin King to fight once all 5 goblins die
 */
public final class MonsterCampCutsceneManager {

    private static final int CUTSCENE_TICKS = 180;

    private static final class CampInstance {
        final UUID playerId;
        final Set<UUID> goblinIds = new HashSet<>();
        UUID kingId;
        boolean kingReleased = false;
        boolean kingWalking = false;
        List<MobPathManager.PathPoint> kingPath = Collections.emptyList();
        int pathIndex = 0;
        int tickCheck = 0;

        CampInstance(UUID playerId) {
            this.playerId = playerId;
        }
    }

    private static final class CutsceneAnchor {
        final double origX, origY, origZ;
        final float origYaw, origPitch;
        final boolean wasInvisible, wasNoGravity;
        int ticksRemaining = CUTSCENE_TICKS;
        int delayBeforeSend = 20; // Give client 1s to receive/mesh camp chunks before camera cuts
        boolean payloadSent = false;

        CutsceneAnchor(ServerPlayer player) {
            this.origX = player.getX();
            this.origY = player.getY();
            this.origZ = player.getZ();
            this.origYaw = player.getYRot();
            this.origPitch = player.getXRot();
            this.wasInvisible = player.isInvisible();
            this.wasNoGravity = player.isNoGravity();
        }
    }

    private static final Map<UUID, CampInstance> ACTIVE_CAMPS = new HashMap<>();
    private static final Map<UUID, CutsceneAnchor> ACTIVE_ANCHORS = new HashMap<>();

    private MonsterCampCutsceneManager() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // Tick cutscene player anchors and restore player when cutscene ends
            if (!ACTIVE_ANCHORS.isEmpty()) {
                var ait = ACTIVE_ANCHORS.entrySet().iterator();
                while (ait.hasNext()) {
                    var entry = ait.next();
                    CutsceneAnchor anchor = entry.getValue();
                    ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                    if (player == null) {
                        ait.remove();
                        continue;
                    }
                    if (!anchor.payloadSent) {
                        anchor.delayBeforeSend--;
                        if (anchor.delayBeforeSend <= 0) {
                            anchor.payloadSent = true;
                            ServerPlayNetworking.send(player, new StartMonsterCampCutscenePayload());
                        }
                        continue;
                    }
                    anchor.ticksRemaining--;
                    if (anchor.ticksRemaining <= 0) {
                        player.setInvisible(anchor.wasInvisible);
                        player.setNoGravity(anchor.wasNoGravity);
                        player.resetFallDistance();
                        player.setDeltaMovement(0.0, 0.0, 0.0);
                        player.teleportTo(anchor.origX, anchor.origY, anchor.origZ);
                        player.setYRot(anchor.origYaw);
                        player.setXRot(anchor.origPitch);
                        player.resetFallDistance();
                        ait.remove();
                    }
                }
            }

            if (ACTIVE_CAMPS.isEmpty()) return;
            var it = ACTIVE_CAMPS.entrySet().iterator();
            while (it.hasNext()) {
                CampInstance camp = it.next().getValue();
                ServerPlayer player = server.getPlayerList().getPlayer(camp.playerId);
                ServerLevel level = player != null ? player.level() : server.overworld();

                // Tick Goblin King walk-out path smoothly every tick
                if (camp.kingWalking) {
                    Entity kingEnt = camp.kingId != null ? level.getEntity(camp.kingId) : null;
                    if (!(kingEnt instanceof GoblinMobEntity king) || !king.isAlive()) {
                        if (player != null) {
                            player.addTag("GOBLIN_KING_DEFEATED");
                            var qData = player.getAttachedOrCreate(PlayerQuestData.TYPE);
                            var qp = qData.getProgress("clearing_the_threat");
                            if (qp != null) qp.setProgress("defeat_goblin_king", 1);
                            QuestManager.syncQuests(player, qData);
                            player.sendSystemMessage(Component.literal("§a[Quest] §fGoblin King defeated! Return to §eAdam§f."));
                        }
                        it.remove();
                        continue;
                    }
                    if (camp.pathIndex >= camp.kingPath.size()) {
                        camp.kingWalking = false;
                        king.setNoAi(false);
                        king.playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.75F);
                        if (player != null) {
                            king.setTarget(player);
                            player.sendSystemMessage(Component.literal(
                                "§4§lGoblin King §7> §cYou dare slay my warriors?! Face me!"
                            ));
                        }
                        it.remove();
                        continue;
                    }
                    MobPathManager.PathPoint target = camp.kingPath.get(camp.pathIndex);
                    double dx = target.x() - king.getX();
                    double dy = target.y() - king.getY();
                    double dz = target.z() - king.getZ();
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double step = 0.14;
                    if (dist <= step) {
                        king.setPos(target.x(), target.y(), target.z());
                        camp.pathIndex++;
                    } else {
                        double nx = king.getX() + (dx / dist) * step;
                        double ny = king.getY() + (dy / dist) * step;
                        double nz = king.getZ() + (dz / dist) * step;
                        float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                        king.setPos(nx, ny, nz);
                        king.setYRot(yaw);
                        king.setYHeadRot(yaw);
                        king.yBodyRot = yaw;
                    }
                    continue;
                }

                camp.tickCheck++;
                if (camp.tickCheck % 10 != 0) continue;

                // Remove dead/missing goblins and update quest tracker
                int beforeCount = camp.goblinIds.size();
                camp.goblinIds.removeIf(id -> {
                    Entity e = level.getEntity(id);
                    return e == null || !e.isAlive();
                });
                if (camp.goblinIds.size() != beforeCount && player != null) {
                    int defeated = Math.max(0, 5 - camp.goblinIds.size());
                    var qData = player.getAttachedOrCreate(PlayerQuestData.TYPE);
                    var qp = qData.getProgress("clearing_the_threat");
                    if (qp != null) qp.setProgress("defeat_goblins", defeated);
                    QuestManager.syncQuests(player, qData);
                }

                // When all 5 goblins are dead, walk the Goblin King out along his saved path!
                if (!camp.kingReleased && camp.goblinIds.isEmpty()) {
                    camp.kingReleased = true;
                    Entity kingEnt = camp.kingId != null ? level.getEntity(camp.kingId) : null;
                    if (kingEnt instanceof GoblinMobEntity king && king.isAlive()) {
                        List<MobPathManager.PathPoint> path = MobPathManager.getSavedPath("goblin_king");
                        if (!path.isEmpty()) {
                            camp.kingPath = path;
                            camp.pathIndex = 0;
                            camp.kingWalking = true;
                            king.playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.75F);
                        } else {
                            king.setNoAi(false);
                            king.playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.75F);
                            if (player != null) {
                                king.setTarget(player);
                                player.sendSystemMessage(Component.literal(
                                    "§4§lGoblin King §7> §cYou dare slay my warriors?! Face me!"
                                ));
                            }
                            it.remove();
                        }
                    } else {
                        it.remove();
                    }
                }
            }
        });
    }

    public static void startCutsceneForPlayer(ServerPlayer player) {
        ServerLevel level = player.level();
        com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.hideWaypoint(level, "adam_waypoint_after_walking_up_to_monster_camp1");
        // Force-load 5x5 chunk area around the monster camp (260, 72) so chunks are always ready
        for (int cx = 14; cx <= 18; cx++) {
            for (int cz = 2; cz <= 6; cz++) {
                level.setChunkForced(cx, cz, true);
            }
        }
        if (!ACTIVE_ANCHORS.containsKey(player.getUUID())) {
            ACTIVE_ANCHORS.put(player.getUUID(), new CutsceneAnchor(player));
            player.setInvisible(true);
            player.setNoGravity(true);
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.teleportTo(260.0, 140.0, 72.0);
        } else {
            CutsceneAnchor anchor = ACTIVE_ANCHORS.get(player.getUUID());
            anchor.ticksRemaining = CUTSCENE_TICKS;
            anchor.delayBeforeSend = 20;
            anchor.payloadSent = false;
        }
    }

    public static void triggerCamp(ServerLevel level, ServerPlayer player) {
        if (player.entityTags().contains("monster_camp_triggered")) return;
        player.addTag("monster_camp_triggered");

        CampInstance camp = new CampInstance(player.getUUID());

        // 5 Goblins (exact coordinates)
        double[][] coords = {
            {260.5, 100.0, 76.5},
            {263.5, 100.0, 70.5},
            {261.5, 100.0, 64.5},
            {253.5, 100.0, 67.5},
            {252.5, 100.0, 75.5}
        };
        EntityType<GoblinMobEntity>[] types = new EntityType[]{
            SushirpgEntities.GOBLIN_CLUB,
            SushirpgEntities.GOBLIN_SWORD,
            SushirpgEntities.GOBLIN_ARCHER,
            SushirpgEntities.GOBLIN_SHAMAN,
            SushirpgEntities.GOBLIN_UNDEAD
        };

        for (int i = 0; i < coords.length; i++) {
            GoblinMobEntity g = types[i].create(level, EntitySpawnReason.EVENT);
            if (g != null) {
                g.setPos(coords[i][0], coords[i][1], coords[i][2]);
                g.setYRot(90.0f);
                g.setYHeadRot(90.0f);
                g.setCutsceneFreezeTicks(CUTSCENE_TICKS);
                var follow = g.getAttribute(Attributes.FOLLOW_RANGE);
                if (follow != null) {
                    follow.setBaseValue(7.0);
                }
                level.addFreshEntity(g);
                camp.goblinIds.add(g.getUUID());
            }
        }

        // Goblin King at (278.5, 100, 72.5) — static on the ground until all 5 goblins die
        GoblinMobEntity king = SushirpgEntities.GOBLIN_KING.create(level, EntitySpawnReason.EVENT);
        if (king != null) {
            king.setPos(278.5, 100.0, 72.5);
            king.setYRot(90.0f);
            king.setYHeadRot(90.0f);
            king.setNoAi(true);
            level.addFreshEntity(king);
            camp.kingId = king.getUUID();
        }

        ACTIVE_CAMPS.put(player.getUUID(), camp);
        startCutsceneForPlayer(player);
    }
}
