package com.sushifishpirate.sushirpg.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

/**
 * Reusable entity for all 22 fantasy_npc_bundle NPCs.
 * Stores its model/type name (e.g. "adventurer", "blacksmith") in synched data & NBT.
 */
public class CustomNpcEntity extends Monster {

    public static final List<String> ALL_NPC_NAMES = List.of(
            "adventurer", "auctioneer", "banker", "blacksmith", "cook",
            "farmer", "farmer2", "farmer3", "fisherman", "hunter",
            "king", "knight", "knight_commander", "librarian", "lumberjack",
            "mage", "mechanic", "miner", "miner2", "miner3",
            "repaier", "witch"
    );

    private static final EntityDataAccessor<String> DATA_NPC_TYPE =
            SynchedEntityData.defineId(CustomNpcEntity.class, EntityDataSerializers.STRING);

    public CustomNpcEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setNoAi(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_NPC_TYPE, "adventurer");
    }

    public String getNpcType() {
        return this.entityData.get(DATA_NPC_TYPE);
    }

    public void setNpcType(String npcType) {
        this.entityData.set(DATA_NPC_TYPE, npcType != null ? npcType : "adventurer");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("NpcType", getNpcType());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setNpcType(input.getStringOr("NpcType", "adventurer"));
    }
}
