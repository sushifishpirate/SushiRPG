package com.sushifishpirate.sushirpg.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Static, invulnerable 3D NPC entity for Sebastian, The Master Smith.
 * Plays "alone" (80%) or "fidget" (20%) until right-clicked, then plays "greet" once
 * followed by "idle" on loop.
 */
public class SebastianNpcEntity extends Monster {

    private static final EntityDataAccessor<String> DATA_ANIM =
            SynchedEntityData.defineId(SebastianNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_ANIM_TICK =
            SynchedEntityData.defineId(SebastianNpcEntity.class, EntityDataSerializers.INT);

    private boolean greeted = false;
    private int stateTicks = 0;
    private int greetCooldown = 0;
    private final java.util.Map<java.util.UUID, Integer> lockedClicks = new java.util.HashMap<>();

    public SebastianNpcEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setCustomName(Component.literal("Sebastian"));
        this.setCustomNameVisible(false);
        this.setPersistenceRequired();
        this.setGlowingTag(true);
    }

    @Override
    public int getTeamColor() {
        return 0x55FF55;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANIM, "alone");
        builder.define(DATA_ANIM_TICK, 0);
    }

    public String getCurrentAnim() {
        return this.entityData.get(DATA_ANIM);
    }

    public int getAnimStartTick() {
        return this.entityData.get(DATA_ANIM_TICK);
    }

    private void setAnim(String anim) {
        this.entityData.set(DATA_ANIM, anim);
        this.entityData.set(DATA_ANIM_TICK, this.tickCount);
        this.stateTicks = 0;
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
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.level() instanceof ServerLevel sl) {
            var sb = sl.getScoreboard();
            var team = sb.getPlayerTeam("sushirpg_green");
            if (team == null) {
                team = sb.addPlayerTeam("sushirpg_green");
                team.setColor(java.util.Optional.of(net.minecraft.world.scores.TeamColor.GREEN));
            }
            if (sb.getPlayersTeam(this.getStringUUID()) != team) {
                sb.addPlayerToTeam(this.getStringUUID(), team);
            }
        }
        if (greetCooldown > 0) {
            greetCooldown--;
        }
        stateTicks++;
        String cur = getCurrentAnim();
        if ("greet".equals(cur)) {
            if (stateTicks >= 35) { // 1.72s
                setAnim("idle");
            }
        } else if (!greeted) {
            if ("fidget".equals(cur) && stateTicks >= 84) { // 4.16s
                setAnim("alone");
            } else if ("alone".equals(cur) && stateTicks >= 22) { // 1.04s
                if (this.random.nextFloat() < 0.20F) {
                    setAnim("fidget");
                } else {
                    setAnim("alone");
                }
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer sp) {
            if (!sp.entityTags().contains("ADAM_QUEST_1_COMPLETED")) {
                int count = lockedClicks.getOrDefault(sp.getUUID(), 0) + 1;
                lockedClicks.put(sp.getUUID(), count);
                if (count % 10 == 0) {
                    sp.sendSystemMessage(Component.literal(
                        "§e[NPC] §a§lSebastian §7> §fPlease speak with §bAdam §fbefore §6Interacting §fwith me."
                    ));
                }
                return InteractionResult.PASS;
            }
            if (greetCooldown > 0) {
                return InteractionResult.PASS;
            }
            greetCooldown = 120; // Silent 6-second cooldown so player cannot spam greet
            greeted = true;
            setAnim("greet");
            if (!sp.entityTags().contains("SEBASTIAN_QUEST_1_COMPLETED")) {
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                    sp, new com.sushifishpirate.sushirpg.network.OpenSebastianDialoguePayload()
                );
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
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
