package com.sushifishpirate.sushirpg.dungeon;

import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Swirling Dungeon Portal entity that teleports players into a tiered Dungeon
 * (or back to the Overworld when spawned as a Return Portal).
 */
public class DungeonPortalEntity extends Entity {

    private static final EntityDataAccessor<String> DATA_TIER =
            SynchedEntityData.defineId(DungeonPortalEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_IS_RETURN =
            SynchedEntityData.defineId(DungeonPortalEntity.class, EntityDataSerializers.BOOLEAN);

    private int cooldownTicks = 0;

    public DungeonPortalEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setCustomNameVisible(true);
    }

    public static DungeonPortalEntity create(Level level, DungeonTier tier, boolean isReturn) {
        DungeonPortalEntity portal = new DungeonPortalEntity(SushirpgEntities.DUNGEON_PORTAL, level);
        portal.setTier(tier);
        portal.setReturnPortal(isReturn);
        return portal;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_TIER, DungeonTier.E.name());
        builder.define(DATA_IS_RETURN, false);
    }

    public DungeonTier getTier() {
        DungeonTier t = DungeonTier.fromString(this.entityData.get(DATA_TIER));
        return t != null ? t : DungeonTier.E;
    }

    public void setTier(DungeonTier tier) {
        this.entityData.set(DATA_TIER, tier.name());
        updatePortalName();
    }

    public boolean isReturnPortal() {
        return this.entityData.get(DATA_IS_RETURN);
    }

    public void setReturnPortal(boolean isReturn) {
        this.entityData.set(DATA_IS_RETURN, isReturn);
        updatePortalName();
    }

    private void updatePortalName() {
        if (isReturnPortal()) {
            this.setCustomName(Component.literal("§a§l[Return Portal] §fExit Dungeon"));
        } else {
            DungeonTier t = getTier();
            this.setCustomName(Component.literal(t.colorCode + "[" + t.displayName + "] §fDungeon Portal"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (cooldownTicks > 0) cooldownTicks--;

        if (this.level().isClientSide()) {
            // Swirling portal vortex particles
            double angle = this.tickCount * 0.25;
            for (int i = 0; i < 2; i++) {
                double a = angle + i * Math.PI;
                double ox = Math.cos(a) * 0.85;
                double oy = 0.4 + ((this.tickCount * 0.08 + i * 1.1) % 2.2);
                double oz = Math.sin(a) * 0.85;
                this.level().addParticle(
                        isReturnPortal() ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.PORTAL,
                        this.getX() + ox, this.getY() + oy, this.getZ() + oz,
                        0, 0.05, 0
                );
                if (!isReturnPortal() && this.random.nextInt(3) == 0) {
                    this.level().addParticle(
                            getTier().ordinal() >= DungeonTier.A.ordinal() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                            this.getX() + ox * 0.6, this.getY() + oy, this.getZ() + oz * 0.6,
                            0, 0.02, 0
                    );
                }
            }
        } else if (cooldownTicks == 0) {
            // Check if a player walked into the portal
            for (Player p : this.level().players()) {
                if (p instanceof ServerPlayer sp && sp.distanceToSqr(this) < 2.25) {
                    cooldownTicks = 40;
                    if (isReturnPortal()) {
                        DungeonManager.exitDungeon(sp);
                    } else {
                        DungeonManager.enterDungeon(sp, getTier());
                    }
                    break;
                }
            }
        }
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide() && player instanceof ServerPlayer sp) {
            if (isReturnPortal()) {
                DungeonManager.exitDungeon(sp);
            } else {
                DungeonManager.enterDungeon(sp, getTier());
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        setTier(DungeonTier.fromString(input.getStringOr("Tier", "E")));
        setReturnPortal(input.getBooleanOr("IsReturn", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString("Tier", getTier().name());
        output.putBoolean("IsReturn", isReturnPortal());
    }
}
