package com.sushifishpirate.sushirpg.entity;

import com.sushifishpirate.sushirpg.entity.projectile.BlazingDiscEntity;
import com.sushifishpirate.sushirpg.entity.projectile.FlameOrbEntity;
import com.sushifishpirate.sushirpg.entity.projectile.MagmaSpearEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * Wildfire Boss Entity - The Infernal Sovereign.
 * Scaled 1.4x (40% bigger).
 *
 * Attacks:
 * 1. Triple Flame Orb Volley (Custom 3D Modeled homing fire orbs)
 * 2. Magma Spear Thrust (Custom 3D Modeled piercing drill javelin)
 * 3. Blazing Disc Boomerang Barrage (Custom 3D Modeled spinning shield blades)
 * 4. Infernal Meteor Rain (Descending bombardment around target)
 * 5. Shield Shockwave Burst (360-degree radial blast with knockback)
 *
 * Full 50-tick authentic death animation sequence with disintegrating particles.
 */
public class WildfireBossEntity extends Monster {

    private static final EntityDataAccessor<Byte> ATTACK_STATE =
            SynchedEntityData.defineId(WildfireBossEntity.class, EntityDataSerializers.BYTE);

    public static final byte STATE_IDLE = 0;
    public static final byte STATE_FLAME_ORB = 1;
    public static final byte STATE_MAGMA_SPEAR = 2;
    public static final byte STATE_BLAZING_DISC = 3;
    public static final byte STATE_METEOR_RAIN = 4;
    public static final byte STATE_SHOCKWAVE = 5;

    private final ServerBossEvent bossEvent;

    public WildfireBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 300;
        this.bossEvent = (ServerBossEvent) new ServerBossEvent(
                UUID.randomUUID(),
                Component.literal("§6§lWildfire, The Infernal Sovereign"),
                BossEvent.BossBarColor.RED,
                BossEvent.BossBarOverlay.NOTCHED_10
        ).setDarkenScreen(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_STATE, STATE_IDLE);
    }

    public byte getAttackState() {
        return this.entityData.get(ATTACK_STATE);
    }

    public void setAttackState(byte state) {
        this.entityData.set(ATTACK_STATE, state);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 450.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22) // 30% slower walking speed (was 0.32)
                .add(Attributes.ATTACK_DAMAGE, 12.8) // 20% lower melee damage (was 16.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WildfireAttackGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        // Hover dynamics & ambient fire particles
        if (this.level().isClientSide()) {
            if (this.isAlive() && this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.FLAME,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.2,
                        this.getY() + 0.8 + this.random.nextDouble() * 1.6,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.2,
                        0.0, 0.05, 0.0);
                this.level().addParticle(ParticleTypes.SMOKE,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.2,
                        this.getY() + 1.8 + this.random.nextDouble() * 0.8,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.2,
                        0.0, 0.06, 0.0);
            }
        }

        // Floating hover upward drift
        if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
        }

        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(0, -0.02, 0); // Gentle collapse downwards

        if (this.level().isClientSide()) {
            // Spectacular death shudder & fiery disintegration
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.LAVA,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.5,
                        this.getY() + this.random.nextDouble() * 2.2,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.5,
                        (this.random.nextDouble() - 0.5) * 0.3, 0.1, (this.random.nextDouble() - 0.5) * 0.3);
                this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.5,
                        this.getY() + this.random.nextDouble() * 2.2,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.5,
                        0, 0.08, 0);
            }
        }

        if (this.deathTime == 1) {
            this.playSound(SoundEvents.WITHER_DEATH, 1.8F, 0.8F);
        }

        if (this.deathTime >= 50 && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    /**
     * AI Attack Goal with aggressive positioning and randomized, spammy attack patterns.
     */
    static class WildfireAttackGoal extends Goal {
        private final WildfireBossEntity boss;
        private int attackCooldown = 15;
        private final List<Integer> attackBag = new ArrayList<>();

        public WildfireAttackGoal(WildfireBossEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.boss.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void stop() {
            this.boss.setAttackState(STATE_IDLE);
        }

        @Override
        public void tick() {
            LivingEntity target = this.boss.getTarget();
            if (target == null) return;

            this.boss.getLookControl().setLookAt(target, 45.0F, 45.0F);
            double distSq = this.boss.distanceToSqr(target);

            // 30% slower navigation movement speed multipliers:
            if (distSq > 10.0 * 10.0) {
                this.boss.getNavigation().moveTo(target, 1.0);
            } else if (distSq < 3.0 * 3.0) {
                this.boss.getNavigation().moveTo(target, 0.85);
            } else {
                // Strafe around player
                Vec3 look = target.position().subtract(this.boss.position()).normalize();
                Vec3 strafe = new Vec3(-look.z, 0, look.x).scale(3.0);
                this.boss.getNavigation().moveTo(target.getX() + strafe.x, target.getY() + 1.0, target.getZ() + strafe.z, 0.9);
            }

            this.attackCooldown--;
            if (this.attackCooldown <= 0) {
                executeNextAttack(target, distSq);
                // Spammy cadence: attacks trigger every 14-24 ticks (~0.7 to 1.2 seconds)
                this.attackCooldown = 14 + this.boss.getRandom().nextInt(11);
            }
        }

        private void executeNextAttack(LivingEntity target, double distSq) {
            // Cycles through all attacks without repeating predictable sequence (Fisher-Yates shuffled deck / bag)
            if (attackBag.isEmpty()) {
                for (int i = 0; i < 5; i++) {
                    attackBag.add(i);
                }
                Collections.shuffle(attackBag);
            }

            int pattern = attackBag.remove(attackBag.size() - 1);

            switch (pattern) {
                case 0 -> attackFlameOrbs(target);
                case 1 -> attackMagmaSpear(target);
                case 2 -> attackBlazingDiscs(target);
                case 3 -> attackMeteorRain(target);
                case 4 -> attackShockwave(target);
            }
        }

        /** Attack 1: 5-Orb Homing Solar Fan */
        private void attackFlameOrbs(LivingEntity target) {
            this.boss.setAttackState(STATE_FLAME_ORB);
            this.boss.playSound(SoundEvents.BLAZE_SHOOT, 1.8F, 0.65F);

            Vec3 look = target.position().add(0, 1.0, 0).subtract(this.boss.position().add(0, 2.0, 0)).normalize();
            Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
            for (int i = -2; i <= 2; i++) {
                double angle = i * 0.35;
                double dx = look.x * Math.cos(angle) - look.z * Math.sin(angle);
                double dz = look.x * Math.sin(angle) + look.z * Math.cos(angle);
                Vec3 dir = new Vec3(dx, look.y + 0.05, dz);
                FlameOrbEntity orb = new FlameOrbEntity(this.boss.level(), this.boss, dir, 0.44);
                // Offset spawn position laterally so orbs never stack on top of each other
                orb.setPos(
                        this.boss.getX() + right.x * (i * 1.6),
                        this.boss.getY() + 2.2 + Math.abs(i) * 0.35,
                        this.boss.getZ() + right.z * (i * 1.6)
                );
                orb.setHomingTarget(target);
                this.boss.level().addFreshEntity(orb);
            }
        }

        /** Attack 2: Triple Lead-Targeted Judgment Magma Spears */
        private void attackMagmaSpear(LivingEntity target) {
            this.boss.setAttackState(STATE_MAGMA_SPEAR);
            this.boss.playSound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.55F);
            this.boss.playSound(SoundEvents.LAVA_EXTINGUISH, 1.5F, 1.2F);

            Vec3 predictedPos = target.position().add(0, 1.0, 0).add(target.getDeltaMovement().scale(8.0));
            Vec3 look = predictedPos.subtract(this.boss.position().add(0, 2.0, 0)).normalize();
            for (int i = -1; i <= 1; i++) {
                double angle = i * 0.18;
                double dx = look.x * Math.cos(angle) - look.z * Math.sin(angle);
                double dz = look.x * Math.sin(angle) + look.z * Math.cos(angle);
                MagmaSpearEntity spear = new MagmaSpearEntity(this.boss.level(), this.boss, new Vec3(dx, look.y, dz));
                this.boss.level().addFreshEntity(spear);
            }
        }

        /** Attack 3: Triple Pincer-Arc Boomerang Chakram Discs */
        private void attackBlazingDiscs(LivingEntity target) {
            this.boss.setAttackState(STATE_BLAZING_DISC);
            this.boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.45F);

            Vec3 look = target.position().add(0, 1.0, 0).subtract(this.boss.position().add(0, 1.5, 0)).normalize();
            double[] angles = {-0.45, 0.0, 0.45};
            double[] curves = {0.035, 0.0, -0.035};
            for (int i = 0; i < 3; i++) {
                double angle = angles[i];
                double dx = look.x * Math.cos(angle) - look.z * Math.sin(angle);
                double dz = look.x * Math.sin(angle) + look.z * Math.cos(angle);
                BlazingDiscEntity disc = new BlazingDiscEntity(this.boss.level(), this.boss, new Vec3(dx, look.y, dz), curves[i]);
                this.boss.level().addFreshEntity(disc);
            }
        }

        /** Attack 4: Cataclysmic 8-Meteor Spiral Barrage */
        private void attackMeteorRain(LivingEntity target) {
            this.boss.setAttackState(STATE_METEOR_RAIN);
            this.boss.playSound(SoundEvents.GHAST_SHOOT, 1.8F, 0.6F);

            Vec3 targetPos = target.position().add(target.getDeltaMovement().scale(6.0));
            for (int i = 0; i < 8; i++) {
                double rad = (Math.PI * 2.0 / 8.0) * i;
                double radius = 1.5 + (i % 2) * 2.5;
                double ox = Math.cos(rad) * radius;
                double oz = Math.sin(rad) * radius;
                Vec3 spawn = new Vec3(targetPos.x + ox, targetPos.y + 10.0 + i * 0.8, targetPos.z + oz);
                Vec3 downward = new Vec3(-ox * 0.04, -1.0, -oz * 0.04);
                FlameOrbEntity meteor = new FlameOrbEntity(this.boss.level(), this.boss, downward, 0.34);
                meteor.setPos(spawn.x, spawn.y, spawn.z);
                this.boss.level().addFreshEntity(meteor);
            }
        }

        /** Attack 5: Sovereign's Dual-Ring Shockwave (12 Orbs + 6 Discs) */
        private void attackShockwave(LivingEntity target) {
            this.boss.setAttackState(STATE_SHOCKWAVE);
            this.boss.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.8F);
            this.boss.playSound(SoundEvents.SHIELD_BLOCK.value(), 1.8F, 0.6F);

            for (int i = 0; i < 12; i++) {
                double rad = (Math.PI * 2.0 / 12.0) * i;
                Vec3 dir = new Vec3(Math.cos(rad), 0.03, Math.sin(rad));
                FlameOrbEntity wave = new FlameOrbEntity(this.boss.level(), this.boss, dir, 0.38);
                this.boss.level().addFreshEntity(wave);
            }
            for (int i = 0; i < 6; i++) {
                double rad = (Math.PI * 2.0 / 6.0) * i + 0.26;
                Vec3 dir = new Vec3(Math.cos(rad), 0.0, Math.sin(rad));
                BlazingDiscEntity disc = new BlazingDiscEntity(this.boss.level(), this.boss, dir, 0.02);
                this.boss.level().addFreshEntity(disc);
            }

            // Knockback target if nearby
            if (this.boss.distanceToSqr(target) < 8.0 * 8.0) {
                DamageSource ds = this.boss.damageSources().mobAttack(this.boss);
                target.hurt(ds, 12.8F);
                Vec3 push = target.position().subtract(this.boss.position()).normalize().scale(1.8);
                target.knockback(2.0, -push.x, -push.z, ds, 12.8F);
            }
        }
    }
}
