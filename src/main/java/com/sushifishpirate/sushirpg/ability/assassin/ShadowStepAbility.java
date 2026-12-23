package com.sushifishpirate.sushirpg.ability.assassin;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.ability.Ability;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Assassin Class Ability: Shadow Step
 *
 * Cost: 25 Mana | Cooldown: 1200 ticks (60 seconds)
 *
 * Effect:
 * - Teleports behind the targeted hostile enemy up to 14 blocks away.
 * - If no direct target, flashes forward up to 10 blocks in look direction without clipping through blocks.
 * - Drops all mob aggro completely while in shadow.
 * - Spawns a shadowy portal burst at origin and destination.
 * - Grants Shadow Ambush (Speed II + Invisibility + Night Vision for 10 seconds, Strength II for 3 seconds).
 */
public class ShadowStepAbility implements Ability {

    public static final Identifier ID = Sushirpg.id("shadow_step");

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "Shadow Step";
    }

    @Override
    public String getDescription() {
        return "Phase through shadows behind an enemy, gaining lethal burst speed and attack power.";
    }

    @Override
    public int getManaCost() {
        return 25;
    }

    @Override
    public int getCooldownTicks() {
        return 1200; // 60 seconds
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.ASSASSIN;
    }

    @Override
    public boolean execute(ServerPlayer player) {
        ServerLevel level = player.level();
        Vec3 startEyePos = player.getEyePosition();
        Vec3 startFeetPos = player.position();
        Vec3 lookVec = player.getLookAngle();

        // 1. Check for targeted entity within 14 blocks in look cone
        AABB searchBox = player.getBoundingBox().inflate(14.0);
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != player && e.isAlive() && !e.isAlliedTo(player));

        LivingEntity targetEntity = null;
        double closestDist = Double.MAX_VALUE;

        for (LivingEntity entity : nearby) {
            Vec3 toEntity = entity.getEyePosition().subtract(startEyePos);
            double dot = lookVec.dot(toEntity.normalize());
            if (dot > 0.82) { // within crosshair cone
                double dist = startEyePos.distanceTo(entity.position());
                if (dist < closestDist) {
                    closestDist = dist;
                    targetEntity = entity;
                }
            }
        }

        Vec3 destPos;
        float destYaw = player.getYRot();

        if (targetEntity != null) {
            // Position 1.5 blocks behind the target facing the same direction as the target
            Vec3 targetLook = targetEntity.getLookAngle().normalize();
            Vec3 behindPos = targetEntity.position().subtract(targetLook.scale(1.5));
            destPos = findSafePosition(level, player, behindPos);
            destYaw = targetEntity.getYRot();
        } else {
            // Raycast forward along player view to stop at solid terrain / walls / floors
            double blinkDistance = 10.0;
            Vec3 targetRayEnd = startEyePos.add(lookVec.scale(blinkDistance));

            BlockHitResult hit = level.clip(new ClipContext(
                    startEyePos,
                    targetRayEnd,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player
            ));

            Vec3 rawDest;
            if (hit.getType() != HitResult.Type.MISS) {
                // Stopped by block (wall, floor, ceiling): step back slightly from the hit surface
                Vec3 hitLocation = hit.getLocation();
                net.minecraft.core.Direction dir = hit.getDirection();
                Vec3 normal = new Vec3(dir.getStepX(), dir.getStepY(), dir.getStepZ());
                // Offset slightly outward from wall face
                rawDest = hitLocation.add(normal.scale(0.35));
            } else {
                rawDest = targetRayEnd;
            }

            // Adjust y to player's feet
            rawDest = new Vec3(rawDest.x, rawDest.y - (startEyePos.y - startFeetPos.y), rawDest.z);
            destPos = findSafePosition(level, player, rawDest);
        }

        // Origin Visual & Sound FX (Shadow Burst)
        spawnShadowParticles(level, startFeetPos);
        level.playSound(null, startFeetPos.x, startFeetPos.y, startFeetPos.z,
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.7f);

        // Teleport
        player.teleportTo(destPos.x, destPos.y, destPos.z);
        player.setYRot(destYaw);

        // Clear mob aggro from all nearby mobs (so mobs do NOT attack while invis/in shadow)
        // Clear both Goal AI targets and Brain AI memory targets
        AABB aggroClearBox = new AABB(
                destPos.x - 48, destPos.y - 16, destPos.z - 48,
                destPos.x + 48, destPos.y + 16, destPos.z + 48);
        List<Mob> nearbyMobs = level.getEntitiesOfClass(Mob.class, aggroClearBox);
        for (Mob mob : nearbyMobs) {
            // Clear goal-selector based target
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            // Force navigation stop so mob doesn't keep walking towards the player
            mob.getNavigation().stop();
            // Also clear the aggressive flag
            mob.setAggressive(false);
        }

        // Also clear from original position area mobs
        AABB originAggroBox = new AABB(
                startFeetPos.x - 48, startFeetPos.y - 16, startFeetPos.z - 48,
                startFeetPos.x + 48, startFeetPos.y + 16, startFeetPos.z + 48);
        List<Mob> originMobs = level.getEntitiesOfClass(Mob.class, originAggroBox);
        for (Mob mob : originMobs) {
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            mob.getNavigation().stop();
            mob.setAggressive(false);
        }

        // Destination Visual & Sound FX
        spawnShadowParticles(level, destPos);
        level.playSound(null, destPos.x, destPos.y, destPos.z,
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.45f, 1.8f);

        // Buffs: 10 seconds of Speed II, Invisibility & Night Vision (200 ticks), 3 seconds Strength II (60 ticks)
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 1, false, false, true));

        return true;
    }

    /**
     * Finds a valid, non-suffocating location at or slightly above candidate position.
     */
    private Vec3 findSafePosition(ServerLevel level, ServerPlayer player, Vec3 candidate) {
        AABB bb = player.getBoundingBox();
        double w = bb.getXsize();
        double h = bb.getYsize();

        // Check original position and positions adjusted upward
        for (double dy = 0.0; dy <= 2.5; dy += 0.5) {
            Vec3 testPos = new Vec3(candidate.x, candidate.y + dy, candidate.z);
            AABB testBox = new AABB(
                    testPos.x - w / 2.0, testPos.y, testPos.z - w / 2.0,
                    testPos.x + w / 2.0, testPos.y + h, testPos.z + w / 2.0
            );
            if (level.noCollision(player, testBox)) {
                return testPos;
            }
        }

        // Check if adjusting downward slightly finds ground
        for (double dy = -0.5; dy >= -1.5; dy -= 0.5) {
            Vec3 testPos = new Vec3(candidate.x, candidate.y + dy, candidate.z);
            AABB testBox = new AABB(
                    testPos.x - w / 2.0, testPos.y, testPos.z - w / 2.0,
                    testPos.x + w / 2.0, testPos.y + h, testPos.z + w / 2.0
            );
            if (level.noCollision(player, testBox)) {
                return testPos;
            }
        }

        // Fallback: safe spot
        return candidate;
    }

    private void spawnShadowParticles(ServerLevel level, Vec3 pos) {
        // Dark smoke burst & void portal particles
        level.sendParticles(ParticleTypes.SQUID_INK, pos.x, pos.y + 0.9, pos.z,
                30, 0.4, 0.6, 0.4, 0.05);
        level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 0.9, pos.z,
                40, 0.5, 0.7, 0.5, 0.15);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.5, pos.z,
                15, 0.3, 0.4, 0.3, 0.02);
    }
}
