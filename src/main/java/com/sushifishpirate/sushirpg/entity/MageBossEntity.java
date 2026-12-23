package com.sushifishpirate.sushirpg.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Awakened Mage Boss (from samus2002 RPG Class Boss Mage).
 * 400 HP, 2 phases (>60% HP and <60% HP), custom .bbmodel animations, and elemental skills.
 */
public class MageBossEntity extends Monster {

    private static final EntityDataAccessor<String> DATA_ANIM =
            SynchedEntityData.defineId(MageBossEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_ANIM_TICK =
            SynchedEntityData.defineId(MageBossEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getUUID(),
            Component.literal("§4§lMage"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_12
    );

    private boolean awake = false;
    private int skillCooldown = 40;
    private int animLockTicks = 0;

    public MageBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setCustomName(Component.literal("§fMage"));
        this.setCustomNameVisible(true);
        this.setPersistenceRequired();
        this.xpReward = 250;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANIM, "idle_prebattle");
        builder.define(DATA_ANIM_TICK, 0);
    }

    public String getCurrentAnim() {
        return this.entityData.get(DATA_ANIM);
    }

    public int getAnimStartTick() {
        return this.entityData.get(DATA_ANIM_TICK);
    }

    private void playAnim(String anim, int lockTicks) {
        if (!anim.equals(getCurrentAnim()) || lockTicks > 0) {
            this.entityData.set(DATA_ANIM, anim);
            this.entityData.set(DATA_ANIM_TICK, this.tickCount);
            this.animLockTicks = lockTicks;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 25.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        LivingEntity target = this.getTarget();
        if (!awake) {
            if (target != null && this.distanceToSqr(target) < 256.0) {
                awake = true;
                playAnim("start_combat", 30);
            } else {
                playAnim("idle_prebattle", 0);
            }
            return;
        }

        if (animLockTicks > 0) {
            animLockTicks--;
            return;
        }

        if (target == null || !target.isAlive()) {
            playAnim("idle", 0);
            return;
        }

        if (skillCooldown > 0) {
            skillCooldown--;
            double speedSq = this.getDeltaMovement().horizontalDistanceSqr();
            playAnim(speedSq > 0.002 ? "walk" : "idle", 0);
            return;
        }

        // Phase 1 (>60% HP) vs Phase 2 (<60% HP) skills
        boolean phase2 = this.getHealth() < this.getMaxHealth() * 0.6F;
        int roll = this.random.nextInt(phase2 ? 4 : 3);
        if (roll == 0) {
            castBlazingBarrage(target);
        } else if (roll == 1) {
            castCryoPrison(target);
        } else if (roll == 2) {
            castTeleportStrike(target);
        } else {
            castMeteorOfDoom(target);
        }
        skillCooldown = phase2 ? 50 : 75;
    }

    private void castBlazingBarrage(LivingEntity target) {
        playAnim("blazing_barrage1", 28);
        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.9F);
            Vec3 dir = target.getEyePosition().subtract(this.getEyePosition()).normalize();
            for (int i = -1; i <= 1; i++) {
                Vec3 spread = dir.add(i * 0.12, 0.02, -i * 0.12);
                SmallFireball fb = new SmallFireball(sl, this, spread);
                fb.setPos(this.getX(), this.getEyeY(), this.getZ());
                sl.addFreshEntity(fb);
            }
        }
    }

    private void castCryoPrison(LivingEntity target) {
        playAnim("cryo_prison", 30);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 1.0, target.getZ(), 40, 1.2, 1.0, 1.2, 0.05);
            sl.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2F, 1.2F);
            target.hurtServer(sl, this.damageSources().mobAttack(this), 6.0F);
            target.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void castTeleportStrike(LivingEntity target) {
        playAnim("teleport_strike", 25);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.0, this.getZ(), 25, 0.5, 0.8, 0.5, 0.1);
            Vec3 behind = target.position().subtract(target.getLookAngle().scale(2.0));
            this.teleportTo(behind.x, target.getY(), behind.z);
            sl.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.4F, 1.0F);
            target.hurtServer(sl, this.damageSources().mobAttack(this), 8.0F);
        }
    }

    private void castMeteorOfDoom(LivingEntity target) {
        playAnim("meteor_of_doom", 38);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + 0.5, target.getZ(), 60, 2.0, 0.6, 2.0, 0.08);
            sl.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.5F, 0.8F);
            target.hurtServer(sl, this.damageSources().mobAttack(this), 12.0F);
        }
    }
}
