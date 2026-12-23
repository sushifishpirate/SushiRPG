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
 * Custom 3D Modeled Blazing Shield Blade Projectile.
 * Boss launches spinning flaming shield discs as boomerangs.
 */
public class BlazingDiscEntity extends Projectile {

    private int life = 0;
    private static final int MAX_LIFE = 85;
    private double curveAngle = 0.0;

    public BlazingDiscEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public BlazingDiscEntity(Level level, LivingEntity owner, Vec3 dir) {
        this(level, owner, dir, 0.0);
    }

    public BlazingDiscEntity(Level level, LivingEntity owner, Vec3 dir, double curveAngle) {
        super(SushirpgEntities.BLAZING_DISC, level);
        this.setOwner(owner);
        this.curveAngle = curveAngle;
        this.setPos(owner.getX(), owner.getY() + 1.5, owner.getZ());
        this.setDeltaMovement(dir.normalize().scale(0.52));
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
        if (!this.level().isClientSide()) {
            if (this.life < 26 && this.curveAngle != 0.0) {
                double cos = Math.cos(this.curveAngle);
                double sin = Math.sin(this.curveAngle);
                mov = new Vec3(mov.x * cos - mov.z * sin, mov.y, mov.x * sin + mov.z * cos);
                this.setDeltaMovement(mov);
            } else if (this.life >= 26 && this.getOwner() instanceof LivingEntity owner && owner.isAlive()) {
                Vec3 toOwner = owner.position().add(0, 1.5, 0).subtract(this.position()).normalize().scale(0.56);
                mov = mov.lerp(toOwner, 0.14);
                this.setDeltaMovement(mov);
            }
        }
        this.setPos(this.getX() + mov.x, this.getY() + mov.y, this.getZ() + mov.z);

        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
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
            target.hurt(ds, 8.8F);
            target.igniteForSeconds(3.0F);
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
            sl.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 10, 0.3, 0.3, 0.3, 0.1);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1.3F, 1.2F);
        }
        this.discard();
    }
}
