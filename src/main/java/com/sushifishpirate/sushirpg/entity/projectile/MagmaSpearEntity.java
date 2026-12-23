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
 * Custom 3D Modeled Infernal Magma Spear.
 * High-velocity piercing javelin attack.
 */
public class MagmaSpearEntity extends Projectile {

    private int life = 0;
    private static final int MAX_LIFE = 80;

    public MagmaSpearEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public MagmaSpearEntity(Level level, LivingEntity owner, Vec3 dir) {
        super(SushirpgEntities.MAGMA_SPEAR, level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getY() + 2.0, owner.getZ());
        this.setDeltaMovement(dir.normalize().scale(0.62));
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
        this.setPos(this.getX() + mov.x, this.getY() + mov.y, this.getZ() + mov.z);

        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), -mov.x * 0.2, -mov.y * 0.2, -mov.z * 0.2);
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0, 0.02, 0);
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
            target.hurt(ds, 11.2F);
            target.igniteForSeconds(6.0F);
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
            sl.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 15, 0.4, 0.4, 0.4, 0.1);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_HURT, SoundSource.HOSTILE, 1.2F, 0.6F);
        }
        this.discard();
    }
}
