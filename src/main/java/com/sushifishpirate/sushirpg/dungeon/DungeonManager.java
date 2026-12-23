package com.sushifishpirate.sushirpg.dungeon;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import com.sushifishpirate.sushirpg.entity.WildfireBossEntity;
import com.sushifishpirate.sushirpg.network.StartDungeonCutscenePayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * Manages tiered Dungeon instances, procedural room/corridor generation,
 * mob-clearing gate locks, and boss-room cutscene triggers.
 */
public final class DungeonManager {

    private static final Map<UUID, DungeonInstance> ACTIVE_DUNGEONS = new HashMap<>();
    private static int nextSlot = 0;

    private DungeonManager() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity.level() instanceof ServerLevel level)) return;
            UUID deadId = entity.getUUID();

            for (DungeonInstance inst : ACTIVE_DUNGEONS.values()) {
                if (inst.level != level) continue;

                // Check if it was a dungeon mob
                if (inst.remainingMobs.remove(deadId)) {
                    ServerPlayer player = level.getServer().getPlayerList().getPlayer(inst.playerId);
                    int rem = inst.remainingMobs.size();
                    if (player != null) {
                        if (rem > 0) {
                            player.sendSystemMessage(Component.literal("§e[Dungeon] Mobs Remaining: §f" + rem + " / " + inst.totalMobs));
                        } else if (!inst.gateUnlocked) {
                            inst.gateUnlocked = true;
                            unlockBossGate(inst);
                            player.sendSystemMessage(Component.literal("§6§l[Dungeon] All mobs cleared! The Boss Room is now UNLOCKED!"));
                            level.playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.AMBIENT, 1.2F, 1.0F);
                        }
                    }
                    break;
                }

                // Check if it was the dungeon boss
                if (inst.bossId != null && inst.bossId.equals(deadId)) {
                    ServerPlayer player = level.getServer().getPlayerList().getPlayer(inst.playerId);
                    if (player != null) {
                        player.sendSystemMessage(Component.literal("§6§l[Dungeon] " + inst.tier.displayName + " Boss Defeated! A Return Portal has opened."));
                    }
                    // Spawn Return Portal in the Boss Room
                    DungeonPortalEntity returnPortal = DungeonPortalEntity.create(level, inst.tier, true);
                    returnPortal.setPos(inst.originX + 0.5, inst.originY + 1.0, inst.bossCenterZ - 4.0);
                    level.addFreshEntity(returnPortal);
                    break;
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(DungeonManager::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        if (ACTIVE_DUNGEONS.isEmpty()) return;

        for (DungeonInstance inst : ACTIVE_DUNGEONS.values()) {
            if (inst.bossSpawned || !inst.gateUnlocked) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(inst.playerId);
            if (player == null || player.level() != inst.level) continue;

            // Trigger boss spawn + cutscene when player enters the Boss Room
            if (player.getZ() >= inst.bossRoomStartZ + 1.5) {
                inst.bossSpawned = true;
                spawnDungeonBoss(inst, player);
            }
        }
    }

    public static void enterDungeon(ServerPlayer player, DungeonTier tier) {
        if (!(player.level() instanceof ServerLevel level)) return;

        int slot = nextSlot++;
        int ox = 12000 + slot * 256;
        int oy = 150;
        int oz = 12000;

        DungeonInstance inst = new DungeonInstance(
                player.getUUID(),
                level,
                tier,
                ox, oy, oz,
                player.getX(), player.getY(), player.getZ(),
                player.getYRot(), player.getXRot()
        );

        buildDungeonStructure(inst);
        spawnDungeonMobs(inst);

        ACTIVE_DUNGEONS.put(player.getUUID(), inst);

        // Teleport player to Entrance Room
        player.teleportTo(level, ox + 0.5, oy + 1.0, oz + 2.5, Set.of(), 0.0F, 0.0F, false);
        player.sendSystemMessage(Component.literal(
                tier.colorCode + "§l[Dungeon] Entered " + tier.displayName + " Dungeon! §eClear all " + inst.totalMobs + " mobs to unlock the Boss Room."
        ));
        level.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    public static void exitDungeon(ServerPlayer player) {
        DungeonInstance inst = ACTIVE_DUNGEONS.remove(player.getUUID());
        if (inst == null) {
            player.sendSystemMessage(Component.literal("§cYou are not in an active dungeon."));
            return;
        }
        player.teleportTo(inst.level, inst.returnX, inst.returnY, inst.returnZ, Set.of(), inst.returnYaw, inst.returnPitch, false);
        player.sendSystemMessage(Component.literal("§aReturned from the Dungeon!"));
    }

    private static void buildDungeonStructure(DungeonInstance inst) {
        ServerLevel level = inst.level;
        int ox = inst.originX;
        int oy = inst.originY;
        int oz = inst.originZ;

        // 1. Entrance Room: x[-4..4], y[0..5], z[0..8]
        carveRoom(level, ox - 4, oy, oz, ox + 4, oy + 5, oz + 8, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        placeLantern(level, ox - 3, oy + 4, oz + 2);
        placeLantern(level, ox + 3, oy + 4, oz + 2);

        // 2. Corridor 1: x[-2..2], y[0..4], z[9..18]
        carveRoom(level, ox - 2, oy, oz + 9, ox + 2, oy + 4, oz + 18, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState());

        // 3. Mob Chamber 1: x[-6..6], y[0..5], z[19..31]
        carveRoom(level, ox - 6, oy, oz + 19, ox + 6, oy + 5, oz + 31, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        placeLantern(level, ox - 5, oy + 4, oz + 25);
        placeLantern(level, ox + 5, oy + 4, oz + 25);

        // 4. Corridor 2: x[-2..2], y[0..4], z[32..41]
        carveRoom(level, ox - 2, oy, oz + 32, ox + 2, oy + 4, oz + 41, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState());

        // 5. Mob Chamber 2: x[-6..6], y[0..5], z[42..54]
        carveRoom(level, ox - 6, oy, oz + 42, ox + 6, oy + 5, oz + 54, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        placeLantern(level, ox - 5, oy + 4, oz + 48);
        placeLantern(level, ox + 5, oy + 4, oz + 48);

        // 6. Boss Corridor: x[-2..2], y[0..4], z[55..62]
        carveRoom(level, ox - 2, oy, oz + 55, ox + 2, oy + 4, oz + 62, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState());

        // Locked Boss Gate at z = oz + 62
        inst.gateZ = oz + 62;
        for (int x = ox - 1; x <= ox + 1; x++) {
            for (int y = oy + 1; y <= oy + 3; y++) {
                level.setBlockAndUpdate(new BlockPos(x, y, inst.gateZ), Blocks.IRON_BARS.defaultBlockState());
            }
        }

        // 7. Boss Room: x[-10..10], y[0..8], z[63..83]
        inst.bossRoomStartZ = oz + 63;
        inst.bossCenterZ = oz + 73;
        carveRoom(level, ox - 10, oy, oz + 63, ox + 10, oy + 8, oz + 83, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.OBSIDIAN.defaultBlockState());

        // Boss Pedestal at center
        for (int x = ox - 2; x <= ox + 2; x++) {
            for (int z = inst.bossCenterZ - 2; z <= inst.bossCenterZ + 2; z++) {
                level.setBlockAndUpdate(new BlockPos(x, oy, z), Blocks.GILDED_BLACKSTONE.defaultBlockState());
            }
        }
        placeLantern(level, ox - 8, oy + 6, oz + 67);
        placeLantern(level, ox + 8, oy + 6, oz + 67);
        placeLantern(level, ox - 8, oy + 6, oz + 79);
        placeLantern(level, ox + 8, oy + 6, oz + 79);
    }

    private static void carveRoom(ServerLevel level, int x0, int y0, int z0, int x1, int y1, int z1, BlockState wall, BlockState floor) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (y == y0) {
                        level.setBlockAndUpdate(pos, floor);
                    } else if (x == x0 || x == x1 || z == z0 || z == z1 || y == y1) {
                        level.setBlockAndUpdate(pos, wall);
                    } else {
                        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    private static void placeLantern(ServerLevel level, int x, int y, int z) {
        level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.SOUL_LANTERN.defaultBlockState());
    }

    private static void unlockBossGate(DungeonInstance inst) {
        for (int x = inst.originX - 1; x <= inst.originX + 1; x++) {
            for (int y = inst.originY + 1; y <= inst.originY + 3; y++) {
                inst.level.setBlockAndUpdate(new BlockPos(x, y, inst.gateZ), Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void spawnDungeonMobs(DungeonInstance inst) {
        int count = inst.tier.mobCount;
        inst.totalMobs = count;
        Random rnd = new Random();

        for (int i = 0; i < count; i++) {
            boolean inChamber2 = (i >= count / 2);
            int cz = inst.originZ + (inChamber2 ? 48 : 25);
            double mx = inst.originX + (rnd.nextDouble() - 0.5) * 8.0;
            double mz = cz + (rnd.nextDouble() - 0.5) * 8.0;

            EntityType<? extends Monster> type = switch (rnd.nextInt(4)) {
                case 0 -> SushirpgEntities.GOBLIN_CLUB;
                case 1 -> SushirpgEntities.GOBLIN_SWORD;
                case 2 -> SushirpgEntities.GOBLIN_ARCHER;
                default -> SushirpgEntities.GOBLIN_UNDEAD;
            };

            Monster mob = type.create(inst.level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
            if (mob != null) {
                mob.setPos(mx, inst.originY + 1.0, mz);
                scaleMobAttributes(mob, inst.tier);
                inst.level.addFreshEntity(mob);
                inst.remainingMobs.add(mob.getUUID());
            }
        }
    }

    private static void scaleMobAttributes(Monster mob, DungeonTier tier) {
        var hpAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(hpAttr.getBaseValue() * tier.hpMultiplier);
            mob.setHealth(mob.getMaxHealth());
        }
        var dmgAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.setBaseValue(dmgAttr.getBaseValue() * tier.dmgMultiplier);
        }
    }

    private static void spawnDungeonBoss(DungeonInstance inst, ServerPlayer player) {
        WildfireBossEntity boss = SushirpgEntities.WILDFIRE_BOSS.create(inst.level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
        if (boss != null) {
            double bx = inst.originX + 0.5;
            double by = inst.originY + 1.0;
            double bz = inst.bossCenterZ + 0.5;
            boss.setPos(bx, by, bz);
            scaleMobAttributes(boss, inst.tier);
            inst.level.addFreshEntity(boss);
            inst.bossId = boss.getUUID();

            // Freeze player briefly during the 3.5s cutscene
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 10, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 70, 4, false, false));

            inst.level.playSound(null, boss.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.8F);

            ServerPlayNetworking.send(player, new StartDungeonCutscenePayload(
                    bx, by + 2.0, bz,
                    "WILDFIRE, THE INFERNAL SOVEREIGN",
                    inst.tier.displayName
            ));
        }
    }

    private static class DungeonInstance {
        final UUID playerId;
        final ServerLevel level;
        final DungeonTier tier;
        final int originX, originY, originZ;
        final double returnX, returnY, returnZ;
        final float returnYaw, returnPitch;

        int gateZ;
        int bossRoomStartZ;
        int bossCenterZ;
        int totalMobs;
        final Set<UUID> remainingMobs = new HashSet<>();
        boolean gateUnlocked = false;
        boolean bossSpawned = false;
        UUID bossId;

        DungeonInstance(UUID playerId, ServerLevel level, DungeonTier tier,
                        int originX, int originY, int originZ,
                        double returnX, double returnY, double returnZ,
                        float returnYaw, float returnPitch) {
            this.playerId = playerId;
            this.level = level;
            this.tier = tier;
            this.originX = originX;
            this.originY = originY;
            this.originZ = originZ;
            this.returnX = returnX;
            this.returnY = returnY;
            this.returnZ = returnZ;
            this.returnYaw = returnYaw;
            this.returnPitch = returnPitch;
        }
    }
}
