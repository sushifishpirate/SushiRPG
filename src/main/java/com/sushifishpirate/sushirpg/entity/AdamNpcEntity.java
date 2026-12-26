package com.sushifishpirate.sushirpg.entity;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.phys.Vec3;

/**
 * Static, invulnerable 3D NPC entity for Adam.
 * Plays his "idle" animation when standing still, and "walking" when following a test path.
 */
public class AdamNpcEntity extends Monster {

    private static final EntityDataAccessor<Boolean> DATA_WALKING_PATH =
            SynchedEntityData.defineId(AdamNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_QUEST_STARTED =
            SynchedEntityData.defineId(AdamNpcEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double WALK_SPEED = 0.26;
    private double currentWalkSpeed = WALK_SPEED;
    private final Queue<BlockPos> pathQueue = new ArrayDeque<>();
    private final Queue<java.util.AbstractMap.SimpleEntry<List<BlockPos>, Double>> nextPaths = new ArrayDeque<>();
    private Runnable onPathsFinished = null;

    public void setOnPathsFinished(Runnable callback) {
        this.onPathsFinished = callback;
    }

    public AdamNpcEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setCustomName(Component.literal("Adam"));
        this.setCustomNameVisible(false);
        this.setPersistenceRequired();
        this.setGlowingTag(true);
    }

    @Override
    public int getTeamColor() {
        return 0x55FFFF;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WALKING_PATH, false);
        builder.define(DATA_QUEST_STARTED, false);
    }

    public boolean isQuestStarted() {
        return this.entityData.get(DATA_QUEST_STARTED);
    }

    public void setQuestStarted(boolean started) {
        this.entityData.set(DATA_QUEST_STARTED, started);
    }

    public boolean isWalkingPath() {
        return this.entityData.get(DATA_WALKING_PATH);
    }

    public void startTestWalk(List<BlockPos> blocks) {
        this.pathQueue.clear();
        this.nextPaths.clear();
        this.currentWalkSpeed = WALK_SPEED;
        if (blocks != null && !blocks.isEmpty()) {
            this.pathQueue.addAll(blocks);
            this.entityData.set(DATA_WALKING_PATH, true);
        } else {
            this.entityData.set(DATA_WALKING_PATH, false);
        }
    }

    public void startChainedPaths(List<BlockPos> first, double firstSpeed, List<BlockPos> second, double secondSpeed) {
        this.pathQueue.clear();
        this.nextPaths.clear();
        if (first != null && !first.isEmpty()) {
            this.currentWalkSpeed = firstSpeed;
            this.pathQueue.addAll(first);
            if (second != null && !second.isEmpty()) {
                this.nextPaths.add(new java.util.AbstractMap.SimpleEntry<>(second, secondSpeed));
            }
            this.entityData.set(DATA_WALKING_PATH, true);
        } else if (second != null && !second.isEmpty()) {
            this.currentWalkSpeed = secondSpeed;
            this.pathQueue.addAll(second);
            this.entityData.set(DATA_WALKING_PATH, true);
        } else {
            this.currentWalkSpeed = WALK_SPEED;
            this.entityData.set(DATA_WALKING_PATH, false);
        }
    }

    public void teleportAndWalk(List<BlockPos> blocks) {
        this.pathQueue.clear();
        if (blocks == null || blocks.isEmpty()) {
            this.entityData.set(DATA_WALKING_PATH, false);
            return;
        }
        BlockPos first = blocks.get(0);
        double sx = first.getX() + 0.5;
        double sy = first.getY() + 1.0;
        double sz = first.getZ() + 0.5;
        this.setPos(sx, sy, sz);
        this.setDeltaMovement(Vec3.ZERO);

        if (blocks.size() > 1) {
            BlockPos next = blocks.get(1);
            double dx = (next.getX() + 0.5) - sx;
            double dz = (next.getZ() + 0.5) - sz;
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
            this.setYHeadRot(yaw);
            this.pathQueue.addAll(blocks.subList(1, blocks.size()));
            this.entityData.set(DATA_WALKING_PATH, true);
        } else {
            this.entityData.set(DATA_WALKING_PATH, false);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void registerGoals() {
        // Static NPC: no autonomous AI goals
    }

    @Override
    protected net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer sp) {
            var qData = sp.getAttachedOrCreate(com.sushifishpirate.sushirpg.quest.PlayerQuestData.TYPE);
            var qp = qData.getProgress("clearing_the_threat");
            boolean kingDead = sp.entityTags().contains("GOBLIN_KING_DEFEATED")
                    || (qp != null && qp.getProgress("defeat_goblin_king") >= 1);
            if (kingDead && !sp.entityTags().contains("ADAM_QUEST_2_STAGE3_COMPLETED")) {
                sp.addTag("GOBLIN_KING_DEFEATED");
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                    sp, new com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage3Payload()
                );
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
            if (this.isQuestStarted() || sp.entityTags().contains("ADAM_QUEST_1_COMPLETED")) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                sp, new com.sushifishpirate.sushirpg.network.OpenAdamDialoguePayload()
            );
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        return net.minecraft.world.InteractionResult.CONSUME;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && !this.hasEffect(net.minecraft.world.effect.MobEffects.SPEED)) {
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SPEED,
                -1,
                2,
                false,
                false,
                false
            ));
        }
        if (this.level().isClientSide()) {
            return;
        }
        if (this.level() instanceof ServerLevel sl) {
            var sb = sl.getScoreboard();
            var team = sb.getPlayerTeam("sushirpg_aqua");
            if (team == null) {
                team = sb.addPlayerTeam("sushirpg_aqua");
                team.setColor(java.util.Optional.of(net.minecraft.world.scores.TeamColor.AQUA));
            }
            if (sb.getPlayersTeam(this.getStringUUID()) != team) {
                sb.addPlayerToTeam(this.getStringUUID(), team);
            }
        }
        if (this.pathQueue.isEmpty()) {
            if (isWalkingPath()) {
                this.entityData.set(DATA_WALKING_PATH, false);
            }
            return;
        }

        // Pause walking if no player is within 5 blocks so the player is never left behind
        var nearPlayer = this.level().getNearestPlayer(this, 5.0);
        if (nearPlayer == null) {
            if (isWalkingPath()) {
                this.entityData.set(DATA_WALKING_PATH, false);
            }
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (!isWalkingPath()) {
            this.entityData.set(DATA_WALKING_PATH, true);
        }

        BlockPos targetBlock = this.pathQueue.peek();
        double tx = targetBlock.getX() + 0.5;
        double ty = targetBlock.getY() + 1.0;
        double tz = targetBlock.getZ() + 0.5;

        double dx = tx - this.getX();
        double dy = ty - this.getY();
        double dz = tz - this.getZ();
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        if (horizDist <= this.currentWalkSpeed) {
            this.setPos(tx, ty, tz);
            this.setDeltaMovement(Vec3.ZERO);
            this.pathQueue.poll();
            if (this.pathQueue.isEmpty()) {
                if (!this.nextPaths.isEmpty()) {
                    var next = this.nextPaths.poll();
                    this.currentWalkSpeed = next.getValue();
                    this.pathQueue.addAll(next.getKey());
                } else {
                    this.currentWalkSpeed = WALK_SPEED;
                    this.entityData.set(DATA_WALKING_PATH, false);
                    if (this.onPathsFinished != null) {
                        Runnable cb = this.onPathsFinished;
                        this.onPathsFinished = null;
                        cb.run();
                    }
                }
            }
            return;
        }

        float yaw = (float) (Math.toDegrees(Math.atan2(-dx, dz)));
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);

        double stepX = (dx / horizDist) * this.currentWalkSpeed;
        double stepZ = (dz / horizDist) * this.currentWalkSpeed;
        double stepY = Math.abs(dy) < 0.15 ? dy : Math.signum(dy) * 0.15;
        this.setPos(this.getX() + stepX, this.getY() + stepY, this.getZ() + stepZ);
        this.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
