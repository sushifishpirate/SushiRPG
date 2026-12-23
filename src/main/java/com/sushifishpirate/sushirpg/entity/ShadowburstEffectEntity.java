package com.sushifishpirate.sushirpg.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 3D Visual Effect Entity for Assassin Ability 2: Shadowburst.
 * Anchors to the casting player's feet and plays the 10-second (200-tick) sequence:
 * casting (0-3s) -> shadow_rings (3-7s) -> detonation (7-8s) -> aftermath (8-10s).
 */
public class ShadowburstEffectEntity extends Entity {

    private static final EntityDataAccessor<Integer> DATA_OWNER_ID =
            SynchedEntityData.defineId(ShadowburstEffectEntity.class, EntityDataSerializers.INT);

    private static final int MAX_TICKS = 100; // 5.0 seconds (2x speed)
    private int restoreInvisDuration = 0;
    private int restoreInvisAmplifier = 0;

    public ShadowburstEffectEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static ShadowburstEffectEntity create(Level level, Entity owner, int restoreInvisDuration, int restoreInvisAmplifier) {
        ShadowburstEffectEntity fx = new ShadowburstEffectEntity(SushirpgEntities.SHADOWBURST_EFFECT, level);
        fx.entityData.set(DATA_OWNER_ID, owner.getId());
        fx.restoreInvisDuration = restoreInvisDuration;
        fx.restoreInvisAmplifier = restoreInvisAmplifier;
        fx.setPos(owner.getX(), owner.getY(), owner.getZ());
        return fx;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_OWNER_ID, -1);
    }

    @Override
    public void tick() {
        super.tick();
        int ownerId = this.entityData.get(DATA_OWNER_ID);
        if (ownerId != -1) {
            Entity owner = this.level().getEntity(ownerId);
            if (owner != null && owner.isAlive()) {
                this.setPos(owner.getX(), owner.getY(), owner.getZ());
            }
        }
        if (!this.level().isClientSide() && this.tickCount == 1 && this.level() instanceof ServerLevel sl) {
            Entity owner = ownerId != -1 ? sl.getEntity(ownerId) : null;
            var pullTargets = sl.getEntitiesOfClass(
                    net.minecraft.world.entity.LivingEntity.class,
                    this.getBoundingBox().inflate(10.0),
                    e -> e != owner && e.isAlive()
            );
            for (var target : pullTargets) {
                net.minecraft.world.phys.Vec3 toCenter = this.position().subtract(target.position());
                double dist = toCenter.length();
                if (dist > 1.5) {
                    target.setDeltaMovement(toCenter.normalize().scale(Math.min(1.6, dist * 0.25)).add(0, 0.25, 0));
                }
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.SLOWNESS, 120, 10, false, false));
            }
        }
        if (!this.level().isClientSide() && this.tickCount == 70 && this.level() instanceof ServerLevel sl) {
            Entity owner = ownerId != -1 ? sl.getEntity(ownerId) : null;
            var targets = sl.getEntitiesOfClass(
                    net.minecraft.world.entity.LivingEntity.class,
                    this.getBoundingBox().inflate(5.0),
                    e -> e != owner && e.isAlive() && e.distanceToSqr(this) <= 25.0
            );
            for (var target : targets) {
                // Forcefully stop all mobs in 5-block radius
                target.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.SLOWNESS, 120, 10, false, false));
                // Deal 50 True Damage
                target.hurtServer(sl, sl.damageSources().fellOutOfWorld(), 50.0F);
            }
            // Explode blocks in a 5-block radius
            sl.explode(owner, this.getX(), this.getY() + 0.5, this.getZ(), 5.0F, Level.ExplosionInteraction.TNT);
        }
        if (!this.level().isClientSide() && this.tickCount >= MAX_TICKS) {
            if (ownerId != -1 && this.level().getEntity(ownerId) instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.sushifishpirate.sushirpg.ability.assassin.ShadowburstAbility.setInvulnerable(sp.getUUID(), false);
                if (this.restoreInvisDuration > 0) {
                    sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.INVISIBILITY,
                            this.restoreInvisDuration,
                            this.restoreInvisAmplifier,
                            false, false
                    ));
                }
            }
            this.discard();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
