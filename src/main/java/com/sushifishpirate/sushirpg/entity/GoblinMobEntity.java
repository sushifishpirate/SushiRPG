package com.sushifishpirate.sushirpg.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Base entity for all custom 3D .bbmodel Goblin Pack mobs.
 * Supports distinct behaviors: MELEE, ARCHER (ranged bow), SHAMAN (magic cast + ally heal),
 * KING (melee + AoE slam attack2), and TREASURE (passive panic loot goblin).
 */
public class GoblinMobEntity extends Monster implements RangedAttackMob {

    public enum Behavior {
        MELEE, ARCHER, SHAMAN, KING, TREASURE
    }

    private static final EntityDataAccessor<String> DATA_ACTION_ANIM =
            SynchedEntityData.defineId(GoblinMobEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_ACTION_TICKS =
            SynchedEntityData.defineId(GoblinMobEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACTION_DURATION =
            SynchedEntityData.defineId(GoblinMobEntity.class, EntityDataSerializers.INT);

    private final String attackAnim;
    private final Behavior behavior;
    private int specialCooldown = 80;
    private int pendingSpellTicks = 0;
    private int pendingSlamTicks = 0;
    private int cutsceneFreezeTicks = 0;

    public void setCutsceneFreezeTicks(int ticks) {
        this.cutsceneFreezeTicks = ticks;
    }

    public GoblinMobEntity(EntityType<? extends Monster> type, Level level, String attackAnim, boolean passiveLoot) {
        this(type, level, attackAnim, passiveLoot ? Behavior.TREASURE : Behavior.MELEE);
    }

    public GoblinMobEntity(EntityType<? extends Monster> type, Level level, String attackAnim, Behavior behavior) {
        super(type, level);
        this.attackAnim = attackAnim;
        this.behavior = behavior;
        this.xpReward = behavior == Behavior.KING ? 100 : (behavior == Behavior.TREASURE ? 25 : 8);
        this.setPersistenceRequired();
        registerBehaviorGoals();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION_ANIM, "");
        builder.define(DATA_ACTION_TICKS, 0);
        builder.define(DATA_ACTION_DURATION, 1);
    }

    @Override
    protected void registerGoals() {
        // Behavior-specific goals are registered in registerBehaviorGoals() after constructor sets this.behavior.
    }

    private void registerBehaviorGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        switch (this.behavior) {
            case TREASURE -> this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));
            case ARCHER -> this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.05D, 34, 15.0F));
            case SHAMAN -> this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0D, 65, 14.0F));
            case MELEE, KING -> this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
        }
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        if (this.behavior != Behavior.TREASURE) {
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    public static AttributeSupplier.Builder createStats(double maxHealth, double attackDamage, double speed, double followRange) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, followRange);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        if (!(this.level() instanceof ServerLevel sl)) return;

        if (this.behavior == Behavior.ARCHER) {
            triggerAction("shoot", 30);
            Arrow arrow = new Arrow(sl, this, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
            double dx = target.getX() - this.getX();
            double dy = target.getY(0.55) - arrow.getY();
            double dz = target.getZ() - this.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            arrow.setBaseDamage((3.5 + velocity * 1.5) * 0.75);
            arrow.shoot(dx, dy + dist * 0.2, dz, 1.6F, 5.0F);
            this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
            sl.addFreshEntity(arrow);
        } else if (this.behavior == Behavior.SHAMAN) {
            // Start cast animation and trigger magic bolt/heal halfway through
            triggerAction("cast", 52);
            this.pendingSpellTicks = 18;
            this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.0F, 1.15F);
            sl.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.5, this.getZ(), 14, 0.4, 0.5, 0.4, 0.04);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.behavior == Behavior.ARCHER) {
            return false;
        }
        if (this.behavior == Behavior.KING && this.specialCooldown <= 0) {
            this.specialCooldown = 140;
            triggerAction("attack2", 50);
            this.pendingSlamTicks = 16;
            this.playSound(SoundEvents.RAVAGER_ROAR, 0.9F, 0.7F);
            return true;
        }
        if (!this.attackAnim.isEmpty()) {
            triggerAction(this.attackAnim, this.behavior == Behavior.KING ? 36 : 22);
        }
        return super.doHurtTarget(level, target);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hit = super.hurtServer(level, source, amount);
        if (hit && this.isAlive() && this.entityData.get(DATA_ACTION_TICKS) <= 0) {
            triggerAction("hurt", 10);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel sl)) return;

        if (this.specialCooldown > 0) this.specialCooldown--;
        if (this.cutsceneFreezeTicks > 0) {
            this.cutsceneFreezeTicks--;
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.setTarget(null);
            return;
        }
        // Stay in place until a player is within 8 blocks
        if (this.behavior != Behavior.TREASURE && this.behavior != Behavior.KING) {
            Player nearest = sl.getNearestPlayer(this, 8.0);
            if (nearest == null && this.getTarget() == null) {
                this.getNavigation().stop();
                this.setDeltaMovement(Vec3.ZERO);
                return;
            }
        }

        int left = this.entityData.get(DATA_ACTION_TICKS);
        if (left > 0) {
            left--;
            this.entityData.set(DATA_ACTION_TICKS, left);
            if (left == 0) {
                this.entityData.set(DATA_ACTION_ANIM, "");
            }
        }

        // Shaman pending cast spell (magic bolt + ally heal aura)
        if (this.pendingSpellTicks > 0) {
            this.pendingSpellTicks--;
            sl.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.6, this.getZ(), 2, 0.25, 0.25, 0.25, 0.02);
            if (this.pendingSpellTicks == 0) {
                castShamanSpell(sl);
            }
        }

        // King pending AoE slam (attack2)
        if (this.pendingSlamTicks > 0) {
            this.pendingSlamTicks--;
            if (this.pendingSlamTicks == 0) {
                performKingSlam(sl);
            }
        }
    }

    private void castShamanSpell(ServerLevel sl) {
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            // Visual magic beam from shaman to target
            Vec3 from = this.getEyePosition();
            Vec3 to = target.getEyePosition();
            int steps = 16;
            for (int i = 1; i <= steps; i++) {
                double f = i / (double) steps;
                sl.sendParticles(
                        ParticleTypes.WITCH,
                        from.x + (to.x - from.x) * f,
                        from.y + (to.y - from.y) * f,
                        from.z + (to.z - from.z) * f,
                        1, 0.05, 0.05, 0.05, 0.0
                );
            }
            sl.sendParticles(ParticleTypes.WITCH, to.x, to.y, to.z, 18, 0.4, 0.4, 0.4, 0.08);
            target.hurtServer(sl, this.damageSources().magic(), 3.75F);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            this.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.1F);
        }

        // Heal nearby allied goblins
        AABB healBox = this.getBoundingBox().inflate(8.0);
        List<GoblinMobEntity> allies = sl.getEntitiesOfClass(GoblinMobEntity.class, healBox, g -> g.isAlive() && g.getHealth() < g.getMaxHealth());
        for (GoblinMobEntity ally : allies) {
            ally.heal(6.0F);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, ally.getX(), ally.getY() + 1.2, ally.getZ(), 8, 0.35, 0.4, 0.35, 0.02);
        }
    }

    private void performKingSlam(ServerLevel sl) {
        sl.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.4, this.getZ(), 3, 1.2, 0.2, 1.2, 0.0);
        sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 24, 1.8, 0.2, 1.8, 0.12);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 0.85F);

        AABB slamBox = this.getBoundingBox().inflate(4.5, 2.0, 4.5);
        for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, slamBox, e -> e instanceof Player && e.isAlive())) {
            hit.hurtServer(sl, this.damageSources().mobAttack(this), 5.145F);
            double dx = hit.getX() - this.getX();
            double dz = hit.getZ() - this.getZ();
            double len = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
            hit.push((dx / len) * 1.1, 0.45, (dz / len) * 1.1);
        }
    }

    public void triggerAction(String anim, int durationTicks) {
        this.entityData.set(DATA_ACTION_ANIM, anim);
        this.entityData.set(DATA_ACTION_DURATION, Math.max(1, durationTicks));
        this.entityData.set(DATA_ACTION_TICKS, durationTicks);
    }

    public String getActionAnim() {
        return this.entityData.get(DATA_ACTION_ANIM);
    }

    public int getActionTicks() {
        return this.entityData.get(DATA_ACTION_TICKS);
    }

    public int getActionDuration() {
        return this.entityData.get(DATA_ACTION_DURATION);
    }

    public Behavior getBehavior() {
        return this.behavior;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        // 50% (1/2) chance for normal goblins to drop a Minor Health Potion
        if (this.behavior != Behavior.KING && this.random.nextBoolean()) {
            this.spawnAtLocation(level, new ItemStack(com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_MINOR));
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }
}
