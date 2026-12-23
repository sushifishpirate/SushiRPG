package com.sushifishpirate.sushirpg.entity.projectile;

import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Custom 3D Modeled Infernal Meteor / Flame Orb.
 * Flies with custom fiery trails and detonates upon impact.
 */
public class FlameOrbEntity extends Projectile {

    private int life = 0;
    private static final int MAX_LIFE = 110;
    private LivingEntity homingTarget;
    private double speed = 0.45;

    public FlameOrbEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public FlameOrbEntity(Level level, LivingEntity owner, Vec3 dir, double speed) {
        super(SushirpgEntities.FLAME_ORB, level);
        this.setOwner(owner);
        this.speed = speed;
        this.setPos(owner.getX(), owner.getY() + 2.0, owner.getZ());
        this.setDeltaMovement(dir.normalize().scale(speed));
    }

    public void setHomingTarget(LivingEntity target) {
        this.homingTarget = target;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitResult.getType() != HitResult.Type.MISS) {
            this.onHit(hitResult);
        }

        Vec3 mov = this.getDeltaMovement();
        if (!this.level().isClientSide() && this.homingTarget != null && this.homingTarget.isAlive() && this.life < 35) {
            Vec3 toTarget = this.homingTarget.position().add(0, 1.0, 0).subtract(this.position()).normalize();
            Vec3 steered = mov.normalize().lerp(toTarget, 0.045).normalize().scale(this.speed);
            this.setDeltaMovement(steered);
            mov = steered;
        }
        this.setPos(this.getX() + mov.x, this.getY() + mov.y, this.getZ() + mov.z);

        if (this.level().isClientSide()) {
            // Fiery orbiting particle helix
            double time = this.tickCount * 0.4;
            double radius = 0.4;
            double px = Math.cos(time) * radius;
            double pz = Math.sin(time) * radius;
            this.level().addParticle(ParticleTypes.FLAME, this.getX() + px, this.getY(), this.getZ() + pz, 0, 0, 0);
            this.level().addParticle(ParticleTypes.SMOKE, this.getX() - px, this.getY(), this.getZ() - pz, 0, 0, 0);
        }

        life++;
        if (life >= MAX_LIFE && !this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide() && result.getEntity() instanceof LivingEntity target) {
            if (this.getOwner() == target) return;

            DamageSource ds = this.level().damageSources().mobAttack(this.getOwner() instanceof LivingEntity l ? l : null);
            target.hurt(ds, 8.0F);
            target.igniteForSeconds(4.0F);
            explode();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            explode();
        }
    }

    private void explode() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
            sl.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2F, 1.4F);
        }
        this.discard();
    }
}
