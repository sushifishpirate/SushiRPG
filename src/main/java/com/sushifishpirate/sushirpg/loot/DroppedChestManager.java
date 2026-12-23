package com.sushifishpirate.sushirpg.loot;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.item.SushirpgItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.lang.reflect.Field;
import java.util.*;

/**
 * Handles spawning, physics-based dropping, aligned hitbox placement,
 * authentic Blockbench model keyframe opening animations, and key-gated interactions.
 */
public final class DroppedChestManager {

    private static final Map<UUID, DroppedChestInstance> ACTIVE_CHESTS = new HashMap<>();

    // Cached accessors retrieved safely via reflection
    private static EntityDataAccessor<Vector3fc> DATA_SCALE_ID;
    private static EntityDataAccessor<Vector3fc> DATA_TRANSLATION_ID;
    @SuppressWarnings("rawtypes")
    private static EntityDataAccessor DATA_LEFT_ROTATION_ID;
    private static EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID;
    private static EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID;
    private static EntityDataAccessor<ItemStack> DATA_ITEM_STACK_ID;
    private static EntityDataAccessor<Byte> DATA_ITEM_DISPLAY_ID;
    private static EntityDataAccessor<Float> DATA_INTERACTION_WIDTH_ID;
    private static EntityDataAccessor<Float> DATA_INTERACTION_HEIGHT_ID;
    private static EntityDataAccessor<Boolean> DATA_INTERACTION_RESPONSE_ID;

    private static final int TEAL_COLOR = 0x1AE8C8;
    private static final int RED_COLOR  = 0xE61A35;
    private static final float CHEST_SCALE = 1.0f;

    @SuppressWarnings("unchecked")
    private static <T> EntityDataAccessor<T> getField(Class<?> clazz, String name) {
        try {
            Field f = clazz.getDeclaredField(name);
            f.setAccessible(true);
            return (EntityDataAccessor<T>) f.get(null);
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to fetch entity data accessor {}.{}: {}", clazz.getSimpleName(), name, e.getMessage());
            return null;
        }
    }

    private DroppedChestManager() {}

    public static void register() {
        BossLootManager.load();

        // Retrieve pre-registered entity data accessors from vanilla
        DATA_SCALE_ID = getField(Display.class, "DATA_SCALE_ID");
        DATA_TRANSLATION_ID = getField(Display.class, "DATA_TRANSLATION_ID");
        DATA_LEFT_ROTATION_ID = getField(Display.class, "DATA_LEFT_ROTATION_ID");
        DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID = getField(Display.class, "DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID");
        DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID = getField(Display.class, "DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID");
        DATA_ITEM_STACK_ID = getField(Display.ItemDisplay.class, "DATA_ITEM_STACK_ID");
        DATA_ITEM_DISPLAY_ID = getField(Display.ItemDisplay.class, "DATA_ITEM_DISPLAY_ID");
        DATA_INTERACTION_WIDTH_ID = getField(Interaction.class, "DATA_WIDTH_ID");
        DATA_INTERACTION_HEIGHT_ID = getField(Interaction.class, "DATA_HEIGHT_ID");
        DATA_INTERACTION_RESPONSE_ID = getField(Interaction.class, "DATA_RESPONSE_ID");

        // 1. Right-click listener (UseEntityCallback)
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (!level.isClientSide() && entity instanceof Interaction interaction) {
                if (handleChestInteract(interaction, player, player.getItemInHand(hand))) {
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        // 2. Server-side attack listener (AttackEntityCallback)
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (!level.isClientSide() && entity instanceof Interaction interaction) {
                if (handleChestInteract(interaction, player, player.getItemInHand(hand))) {
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        // 3. Ambient particles, physics, animation ticking & lifecycle
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (ACTIVE_CHESTS.isEmpty()) return;

            Iterator<Map.Entry<UUID, DroppedChestInstance>> it = ACTIVE_CHESTS.entrySet().iterator();
            while (it.hasNext()) {
                DroppedChestInstance inst = it.next().getValue();
                if (!inst.tick()) {
                    inst.discard();
                    it.remove();
                }
            }
        });
    }

    private static boolean handleChestInteract(Interaction interaction, net.minecraft.world.entity.player.Player player, ItemStack heldItem) {
        return handleChestInteractByUuid(interaction.getUUID(), player, heldItem);
    }

    public static boolean handleChestInteractByUuid(UUID uuid, net.minecraft.world.entity.player.Player player, ItemStack heldItem) {
        DroppedChestInstance chest = ACTIVE_CHESTS.get(uuid);
        if (chest != null) {
            return chest.tryInteract(player, heldItem);
        }
        return false;
    }

    /**
     * Spawns a crate right on the ground at the given position (e.g. mob death location).
     */
    public static void spawnCrateOnGround(ServerLevel level, Vec3 pos, float yaw, String crateKey) {
        DroppedChestInstance inst = new DroppedChestInstance(level, pos, yaw, crateKey, Vec3.ZERO, true);
        ACTIVE_CHESTS.put(inst.interaction.getUUID(), inst);
    }

    /**
     * Executes the boss drop sequence with an arc leap.
     */
    public static void triggerBossDrop(ServerPlayer player, String chestKey) {
        try {
            Vec3 playerPos = player.position();
            Vec3 look = player.getLookAngle().normalize();
            float pitch = player.getXRot();
            float yaw = player.getYRot();
            ServerLevel level = (ServerLevel) player.level();

            Vec3 startPos;
            Vec3 initialVelocity;
            boolean startOnGround = false;

            if (pitch > 45.0f) {
                startPos = new Vec3(playerPos.x, playerPos.y, playerPos.z);
                initialVelocity = Vec3.ZERO;
                startOnGround = true;
            } else {
                startPos = new Vec3(playerPos.x, playerPos.y + 0.6, playerPos.z);
                initialVelocity = new Vec3(look.x * 0.15, 0.56, look.z * 0.15);
                level.playSound(null, startPos.x, startPos.y, startPos.z,
                        SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0f, 0.5f);
            }

            DroppedChestInstance inst = new DroppedChestInstance(level, startPos, yaw, chestKey, initialVelocity, startOnGround);
            ACTIVE_CHESTS.put(inst.interaction.getUUID(), inst);
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to execute triggerBossDrop: {}", e.getMessage(), e);
            player.sendSystemMessage(Component.literal("§cError triggering chest drop: " + e.getMessage()));
        }
    }

    private static class DroppedChestInstance {
        private final ServerLevel level;
        private Vec3 pos;
        private Vec3 velocity;
        private final float yaw;
        private final String crateKey;
        private final Vec3 anchorPos;

        // Visual Display Entities for the 4 animated model parts
        private final Display.ItemDisplay baseDisplay;
        private final Display.ItemDisplay topDisplay;
        private final Display.ItemDisplay lockDisplay;
        private final Display.ItemDisplay keyDisplay;
        private final Interaction interaction;

        // Model Bone Origins from Blockbench
        private final float topOriginY, topOriginZ;
        private final float lockOriginY, lockOriginZ;
        private final float keyOriginY, keyOriginZ;
        private final float keyTravelZ;

        private int ticks = 0;
        private boolean onGround;
        private boolean settled;
        private boolean opening = false;
        private int openTicks = 0;
        private static final int TOTAL_OPEN_TICKS = 43; // 2.12 seconds animation
        private static final int MAX_LIFETIME = 6000;
        private net.minecraft.world.entity.player.Player openingPlayer = null;

        public DroppedChestInstance(ServerLevel level, Vec3 pos, float yaw, String crateKey, Vec3 initialVelocity, boolean startOnGround) {
            this.level = level;
            this.pos = pos;
            this.velocity = initialVelocity;
            this.yaw = yaw;
            this.crateKey = crateKey.toLowerCase(Locale.ROOT);
            this.anchorPos = pos;
            this.onGround = startOnGround;
            this.settled = startOnGround;

            // Load bone origins & metrics based on crate tier
            if (this.crateKey.contains("rare")) {
                topOriginY = 10.1056f; topOriginZ = 5.4108f;
                lockOriginY = 7.8964f; lockOriginZ = -7.4108f;
                keyOriginY = 7.5833f; keyOriginZ = -20.4167f;
                keyTravelZ = 10.5f;
            } else if (this.crateKey.contains("epic")) {
                topOriginY = 12.2538f; topOriginZ = 7.75f;
                lockOriginY = 9.5831f; lockOriginZ = -7.75f;
                keyOriginY = 8.9333f; keyOriginZ = -20.4167f;
                keyTravelZ = 10.0f;
            } else if (this.crateKey.contains("legendary")) {
                topOriginY = 15.3038f; topOriginZ = 9.5625f;
                lockOriginY = 12.0085f; lockOriginZ = -9.5625f;
                keyOriginY = 12.2333f; keyOriginZ = -23.4167f;
                keyTravelZ = 10.0f;
            } else { // common or riftwake
                topOriginY = 7.7911f; topOriginZ = 4.9565f;
                lockOriginY = 6.1808f; lockOriginZ = 0.625f;
                keyOriginY = 5.5833f; keyOriginZ = -9.7917f;
                keyTravelZ = 8.0f;
            }

            // Create sub-part displays
            Item baseItem = getSubPartItem(this.crateKey, "base");
            Item topItem  = getSubPartItem(this.crateKey, "top");
            Item lockItem = getSubPartItem(this.crateKey, "lock");
            Item keyPartItem = getSubPartItem(this.crateKey, "key");

            this.baseDisplay = createPartDisplay(baseItem);
            this.topDisplay  = createPartDisplay(topItem);
            this.lockDisplay = createPartDisplay(lockItem);
            this.keyDisplay  = createPartDisplay(keyPartItem);

            // Key part starts scaled to 0 (hidden until unlocked)
            setPartTransform(this.keyDisplay, 0, 0, 0, 0, 0, 0, 0.0001f);

            level.addFreshEntity(baseDisplay);
            level.addFreshEntity(topDisplay);
            level.addFreshEntity(lockDisplay);
            level.addFreshEntity(keyDisplay);

            // Interaction hitbox
            this.interaction = new Interaction(EntityTypes.INTERACTION, level);
            this.interaction.setPos(pos.x, pos.y, pos.z);
            if (DATA_INTERACTION_WIDTH_ID != null) {
                this.interaction.getEntityData().set(DATA_INTERACTION_WIDTH_ID, 1.0f);
            }
            if (DATA_INTERACTION_HEIGHT_ID != null) {
                this.interaction.getEntityData().set(DATA_INTERACTION_HEIGHT_ID, 1.0f);
            }
            if (DATA_INTERACTION_RESPONSE_ID != null) {
                this.interaction.getEntityData().set(DATA_INTERACTION_RESPONSE_ID, true);
            }
            level.addFreshEntity(interaction);

            // Initial placement
            updatePartsPlacement();
        }

        private Item getSubPartItem(String crate, String part) {
            if (crate.contains("rare")) {
                return switch (part) {
                    case "top" -> SushirpgItems.RARE_CRATE_TOP;
                    case "lock" -> SushirpgItems.RARE_CRATE_LOCK;
                    case "key" -> SushirpgItems.RARE_CRATE_KEY;
                    default -> SushirpgItems.RARE_CRATE_BASE;
                };
            } else if (crate.contains("epic")) {
                return switch (part) {
                    case "top" -> SushirpgItems.EPIC_CRATE_TOP;
                    case "lock" -> SushirpgItems.EPIC_CRATE_LOCK;
                    case "key" -> SushirpgItems.EPIC_CRATE_KEY;
                    default -> SushirpgItems.EPIC_CRATE_BASE;
                };
            } else if (crate.contains("legendary")) {
                return switch (part) {
                    case "top" -> SushirpgItems.LEGENDARY_CRATE_TOP;
                    case "lock" -> SushirpgItems.LEGENDARY_CRATE_LOCK;
                    case "key" -> SushirpgItems.LEGENDARY_CRATE_KEY;
                    default -> SushirpgItems.LEGENDARY_CRATE_BASE;
                };
            } else {
                return switch (part) {
                    case "top" -> SushirpgItems.COMMON_CRATE_TOP;
                    case "lock" -> SushirpgItems.COMMON_CRATE_LOCK;
                    case "key" -> SushirpgItems.COMMON_CRATE_KEY;
                    default -> SushirpgItems.COMMON_CRATE_BASE;
                };
            }
        }

        private Display.ItemDisplay createPartDisplay(Item item) {
            Display.ItemDisplay disp = new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY, level);
            disp.setPos(anchorPos.x, anchorPos.y, anchorPos.z);
            if (DATA_ITEM_STACK_ID != null) {
                disp.getEntityData().set(DATA_ITEM_STACK_ID, new ItemStack(item));
            }
            if (DATA_ITEM_DISPLAY_ID != null) {
                disp.getEntityData().set(DATA_ITEM_DISPLAY_ID, (byte) ItemDisplayContext.FIXED.getId());
            }
            if (DATA_SCALE_ID != null) {
                disp.getEntityData().set(DATA_SCALE_ID, new Vector3f(CHEST_SCALE, CHEST_SCALE, CHEST_SCALE));
            }
            if (DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID != null) {
                disp.getEntityData().set(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, 2);
            }
            return disp;
        }

        @SuppressWarnings("unchecked")
        private void setPartTransform(Display.ItemDisplay disp, float tx, float ty, float tz, float rx, float ry, float rz, float scale) {
            if (DATA_TRANSLATION_ID != null && DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID != null) {
                // ItemDisplay centered at [0.5, 0.5, 0.5]; shifting Y by +0.5 * totalScale places the bottom of the model at pos.y
                float totalScale = CHEST_SCALE * scale;
                disp.getEntityData().set(DATA_TRANSLATION_ID, new Vector3f(tx, ty + (0.5f * totalScale), tz));
                disp.getEntityData().set(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, 0, true);
            }
            if (DATA_LEFT_ROTATION_ID != null) {
                EntityDataAccessor<Object> accessor = (EntityDataAccessor<Object>) (EntityDataAccessor<?>) DATA_LEFT_ROTATION_ID;
                Quaternionf rot = new Quaternionf()
                        .rotationY((float) Math.toRadians(-yaw))
                        .rotateXYZ((float) Math.toRadians(rx), (float) Math.toRadians(ry), (float) Math.toRadians(rz));
                disp.getEntityData().set(accessor, rot);
            }
            if (DATA_SCALE_ID != null) {
                float totalScale = CHEST_SCALE * scale;
                disp.getEntityData().set(DATA_SCALE_ID, new Vector3f(totalScale, totalScale, totalScale));
            }
        }

        public boolean tryInteract(net.minecraft.world.entity.player.Player player, ItemStack heldItem) {
            if (opening) return false;

            // Check matching key
            Item requiredKey = getMatchingKeyItem(crateKey);
            if (requiredKey != null) {
                if (heldItem == null || heldItem.getItem() != requiredKey) {
                    player.sendSystemMessage(Component.literal("§c🔒 This crate is locked! You need a " + getKeyName(crateKey) + " §cto unlock it."));
                    level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0f, 1.2f);
                    return true;
                }
                // Consume 1 key
                if (!player.isCreative()) {
                    heldItem.shrink(1);
                }
            }

            // Start opening animation
            startOpenAnimation(player);
            return true;
        }

        private Item getMatchingKeyItem(String crate) {
            if (crate.contains("rare")) return SushirpgItems.RARE_KEY;
            if (crate.contains("epic")) return SushirpgItems.EPIC_KEY;
            if (crate.contains("legendary")) return SushirpgItems.LEGENDARY_KEY;
            if (crate.contains("common")) return SushirpgItems.COMMON_KEY;
            return null; // Riftwake or other chests don't require key by default
        }

        private String getKeyName(String crate) {
            if (crate.contains("rare")) return "§9Rare Key";
            if (crate.contains("epic")) return "§5Epic Key";
            if (crate.contains("legendary")) return "§6Legendary Key";
            return "§fCommon Key";
        }

        public void startOpenAnimation(net.minecraft.world.entity.player.Player player) {
            this.opening = true;
            this.openTicks = 0;
            this.openingPlayer = player;

            // Unlock click sound
            level.playSound(null, pos.x, pos.y, pos.z,
                    SoundEvents.VAULT_INSERT_ITEM, SoundSource.BLOCKS, 1.2f, 1.0f);
        }

        public boolean tick() {
            if (!baseDisplay.isAlive() || !interaction.isAlive()) return false;
            ticks++;

            // Opening animation timeline
            if (opening) {
                openTicks++;
                animateCrateOpening(openTicks);

                if (openTicks >= TOTAL_OPEN_TICKS) {
                    finishOpenAndBurstLoot();
                    return false; // Done, discard
                }
                return true;
            }

            // Physics simulation before opening
            if (!settled) {
                double halfW = (CHEST_SCALE * 0.5) * 0.45;
                AABB checkBelow = new AABB(pos.x - halfW, pos.y - 0.05, pos.z - halfW,
                                           pos.x + halfW, pos.y + 0.01, pos.z + halfW);

                boolean hasGroundBelow = !level.noCollision(checkBelow);
                if (!hasGroundBelow || velocity.lengthSqr() > 0.0001) {
                    onGround = false;
                    velocity = new Vec3(velocity.x * 0.95, velocity.y - 0.04, velocity.z * 0.95);

                    double nextX = pos.x + velocity.x;
                    double nextY = pos.y + velocity.y;
                    double nextZ = pos.z + velocity.z;

                    AABB nextBox = new AABB(nextX - halfW, nextY, nextZ - halfW,
                                            nextX + halfW, nextY + 0.1, nextZ + halfW);

                    if (!level.noCollision(nextBox) && velocity.y < 0) {
                        velocity = Vec3.ZERO;
                        onGround = true;
                        settled = true;

                        level.playSound(null, pos.x, pos.y, pos.z,
                                SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 1.0f, 0.7f);
                        level.playSound(null, pos.x, pos.y, pos.z,
                                SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3f, 1.8f);

                        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.1, pos.z,
                                6, 0.4, 0.05, 0.4, 0.02);
                    } else {
                        pos = new Vec3(nextX, nextY, nextZ);
                    }
                } else {
                    onGround = true;
                    settled = true;
                    velocity = Vec3.ZERO;
                }

                updatePartsPlacement();
                interaction.setPos(pos.x, pos.y, pos.z);
            }

            // Ambient particles
            doAmbientParticles();
            return ticks < MAX_LIFETIME;
        }

        private void updatePartsPlacement() {
            float tx = (float)(pos.x - anchorPos.x);
            float ty = (float)(pos.y - anchorPos.y);
            float tz = (float)(pos.z - anchorPos.z);

            setPartTransform(baseDisplay, tx, ty, tz, 0, 0, 0, 1.0f);
            setPartTransform(topDisplay,  tx, ty, tz, 0, 0, 0, 1.0f);
            setPartTransform(lockDisplay, tx, ty, tz, 0, 0, 0, 1.0f);
        }

        /**
         * Evaluates the authentic Blockbench keyframe channels at tick t (converted to seconds).
         */
        private void animateCrateOpening(int currentTick) {
            float sec = currentTick * 0.05f;

            // 1. Root Animation
            float rootRotX = 0f;
            float rootRotZ = 0f;
            float rootPosY = 0f;

            if (sec < 0.23585f) {
                float a = sec / 0.23585f;
                rootRotX = 10.0f * a;
                rootPosY = 3.0f * a;
            } else if (sec < 0.4717f) {
                float a = (sec - 0.23585f) / (0.4717f - 0.23585f);
                rootRotX = 10.0f * (1.0f - a);
                rootPosY = 3.0f * (1.0f - a);
                rootRotZ = 5.0f * a;
            } else if (sec < 0.56604f) {
                float a = (sec - 0.4717f) / (0.56604f - 0.4717f);
                rootRotZ = 5.0f + (-5.0f - 5.0f) * a;
            } else if (sec < 0.66038f) {
                float a = (sec - 0.56604f) / (0.66038f - 0.56604f);
                rootRotZ = -5.0f * (1.0f - a);
            }

            // Sound cues at key animation stages
            if (currentTick == 12) { // ~0.6s: Key appears
                level.playSound(null, pos.x, pos.y, pos.z,
                        SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0f, 1.4f);
            }
            if (currentTick == 24) { // ~1.2s: Key inserts & turns
                level.playSound(null, pos.x, pos.y, pos.z,
                        SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.2f, 1.2f);
            }
            if (currentTick == 29) { // ~1.45s: Lock unlatches & lid bursts open!
                level.playSound(null, pos.x, pos.y, pos.z,
                        SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1.3f, 0.9f);
                level.playSound(null, pos.x, pos.y, pos.z,
                        SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.2f, 1.3f);
            }

            // 2. Key Animation
            float keyScale = 0f;
            float keyPosZ = 0f;
            float keyRotZ = 0f;

            if (sec >= 0.61321f && sec < 0.80189f) {
                float a = (sec - 0.61321f) / (0.80189f - 0.61321f);
                keyScale = 1.5f * a;
            } else if (sec >= 0.80189f && sec < 0.99057f) {
                float a = (sec - 0.80189f) / (0.99057f - 0.80189f);
                keyScale = 1.5f - 0.5f * a;
            } else if (sec >= 0.99057f && sec < 1.46226f) {
                keyScale = 1.0f;
            } else if (sec >= 1.46226f && sec < 1.65094f) {
                float a = (sec - 1.46226f) / (1.65094f - 1.46226f);
                keyScale = 1.0f - a;
            }

            if (sec >= 0.99057f && sec < 1.17925f) {
                float a = (sec - 0.99057f) / (1.17925f - 0.99057f);
                keyPosZ = keyTravelZ * a;
            } else if (sec >= 1.17925f) {
                keyPosZ = keyTravelZ;
            }

            if (sec >= 1.17925f && sec < 1.41509f) {
                float a = (sec - 1.17925f) / (1.41509f - 1.17925f);
                keyRotZ = 90.0f * a;
            } else if (sec >= 1.41509f) {
                keyRotZ = 90.0f;
            }

            // 3. Top (Lid) Animation (rotates open by 60 degrees around origin)
            float topRotX = 0f;
            if (sec >= 1.32075f && sec < 1.46226f) {
                float a = (sec - 1.32075f) / (1.46226f - 1.32075f);
                topRotX = -5.0f * a;
            } else if (sec >= 1.46226f && sec < 1.60377f) {
                float a = (sec - 1.46226f) / (1.60377f - 1.46226f);
                topRotX = -5.0f + 65.0f * a; // opens to 60 deg
            } else if (sec >= 1.60377f && sec < 1.98113f) {
                topRotX = 60.0f;
            } else if (sec >= 1.98113f && sec < 2.12264f) {
                float a = (sec - 1.98113f) / (2.12264f - 1.98113f);
                topRotX = 60.0f - 65.0f * a; // slightly slams down to -5
            }

            // 4. Lock Animation (pops off: rotates -87.5 deg, pops down -18 units)
            float lockRotX = 0f;
            float lockPosY = 0f;
            if (sec >= 1.32075f && sec < 1.65094f) {
                float a = (sec - 1.32075f) / (1.65094f - 1.32075f);
                lockRotX = -87.5f * a;
                lockPosY = -18.0f * a;
            } else if (sec >= 1.65094f && sec < 1.88679f) {
                lockRotX = -87.5f;
                lockPosY = -18.0f;
            } else if (sec >= 1.88679f && sec < 2.12264f) {
                float a = (sec - 1.88679f) / (2.12264f - 1.88679f);
                lockRotX = -87.5f * (1.0f - a);
                lockPosY = -18.0f * (1.0f - a);
            }

            // Apply transformations to displays
            float baseTx = (float)(pos.x - anchorPos.x);
            float baseTy = (float)(pos.y - anchorPos.y) + (rootPosY / 16.0f) * CHEST_SCALE;
            float baseTz = (float)(pos.z - anchorPos.z);

            // Base displays
            setPartTransform(baseDisplay, baseTx, baseTy, baseTz, rootRotX, 0, rootRotZ, 1.0f);

            // Top display (pivot offset relative to root)
            float topDy = (topOriginY / 16.0f) * CHEST_SCALE;
            float topDz = (topOriginZ / 16.0f) * CHEST_SCALE;
            double topRad = Math.toRadians(topRotX);
            float topOffsetDy = (float) ((topOriginY / 16.0f) * (1.0 - Math.cos(topRad)) - (topOriginZ / 16.0f) * Math.sin(topRad)) * CHEST_SCALE;
            float topOffsetDz = (float) ((topOriginZ / 16.0f) * (1.0 - Math.cos(topRad)) + (topOriginY / 16.0f) * Math.sin(topRad)) * CHEST_SCALE;

            setPartTransform(topDisplay, baseTx, baseTy + topOffsetDy, baseTz + topOffsetDz, rootRotX + topRotX, 0, rootRotZ, 1.0f);

            // Lock display
            float lockOffsetDy = (lockPosY / 16.0f) * CHEST_SCALE;
            setPartTransform(lockDisplay, baseTx, baseTy + lockOffsetDy, baseTz, rootRotX + lockRotX, 0, rootRotZ, 1.0f);

            // Key display
            float keyOffsetDz = (keyPosZ / 16.0f) * CHEST_SCALE;
            setPartTransform(keyDisplay, baseTx, baseTy, baseTz + keyOffsetDz, rootRotX, 0, rootRotZ + keyRotZ, keyScale);
        }

        private void finishOpenAndBurstLoot() {
            // Levelup and fanfare chimes
            level.playSound(null, pos.x, pos.y, pos.z,
                    SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0f, 1.3f);
            level.playSound(null, pos.x, pos.y, pos.z,
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.2f, 1.6f);

            // Particles
            level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 1.0, pos.z, 2, 0.3, 0.3, 0.3, 0.05);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 1.0, pos.z, 25, 0.6, 0.6, 0.6, 0.1);
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, pos.x, pos.y + 1.0, pos.z, 30, 0.8, 0.8, 0.8, 0.15);

            // Roll drops
            List<ItemStack> drops = BossLootManager.rollDrops(crateKey, 3);
            if (openingPlayer != null) {
                openingPlayer.sendSystemMessage(Component.literal("§6§l[CRATE OPENED] §e" + crateKey.replace("_", " ").toUpperCase(Locale.ROOT) + " BURST!"));
            }

            Random rng = new Random();
            for (ItemStack drop : drops) {
                double vx = (rng.nextDouble() - 0.5) * 0.35;
                double vy = 0.45 + (rng.nextDouble() * 0.15);
                double vz = (rng.nextDouble() - 0.5) * 0.35;

                ItemEntity itemEntity = new ItemEntity(level, pos.x, pos.y + 0.8, pos.z, drop, vx, vy, vz);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);

                if (openingPlayer != null) {
                    openingPlayer.sendSystemMessage(Component.literal("§7 ✦ §a" + drop.getCount() + "x §f" + drop.getHoverName().getString()));
                }
            }

            discard();
        }

        private void doAmbientParticles() {
            if (ticks % 5 == 0) {
                DustParticleOptions teal = new DustParticleOptions(TEAL_COLOR, 1.5f);
                DustParticleOptions red = new DustParticleOptions(RED_COLOR, 1.5f);

                double rad = Math.toRadians((ticks * 8) % 360);
                double r = CHEST_SCALE * 0.4;
                double px1 = pos.x + Math.cos(rad) * r;
                double pz1 = pos.z + Math.sin(rad) * r;
                double px2 = pos.x + Math.cos(rad + Math.PI) * r;
                double pz2 = pos.z + Math.sin(rad + Math.PI) * r;

                level.sendParticles(teal, px1, pos.y + 0.15, pz1, 1, 0, 0.05, 0, 0);
                level.sendParticles(red, px2, pos.y + 0.15, pz2, 1, 0, 0.05, 0, 0);
            }
        }

        public void discard() {
            if (baseDisplay.isAlive()) baseDisplay.discard();
            if (topDisplay.isAlive()) topDisplay.discard();
            if (lockDisplay.isAlive()) lockDisplay.discard();
            if (keyDisplay.isAlive()) keyDisplay.discard();
            if (interaction.isAlive()) interaction.discard();
        }
    }
}
