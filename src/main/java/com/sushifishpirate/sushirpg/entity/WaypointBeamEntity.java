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
 * Lightweight entity that renders a full vertical translucent beacon-style Waypoint Beam.
 * No gravity, no collision, invulnerable, and visible from far away.
 */
public class WaypointBeamEntity extends Entity {

    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(WaypointBeamEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_NAME =
            SynchedEntityData.defineId(WaypointBeamEntity.class, EntityDataSerializers.STRING);

    public WaypointBeamEntity(EntityType<? extends WaypointBeamEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_COLOR, 0x55FF55);
        builder.define(DATA_NAME, "");
    }

    public int getBeamColor() {
        return this.entityData.get(DATA_COLOR);
    }

    public void setBeamColor(int rgb) {
        this.entityData.set(DATA_COLOR, rgb & 0xFFFFFF);
    }

    public String getWaypointName() {
        return this.entityData.get(DATA_NAME);
    }

    public void setWaypointName(String name) {
        this.entityData.set(DATA_NAME, name == null ? "" : name);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        setBeamColor(input.getIntOr("BeamColor", 0x55FF55));
        setWaypointName(input.getStringOr("WaypointName", ""));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("BeamColor", getBeamColor());
        output.putString("WaypointName", getWaypointName());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 256.0 * 256.0;
    }
}
