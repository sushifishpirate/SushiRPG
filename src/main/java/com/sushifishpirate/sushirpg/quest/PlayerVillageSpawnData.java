package com.sushifishpirate.sushirpg.quest;

import com.mojang.serialization.Codec;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * Stores the target village coordinates for a player's starter quest.
 */
public final class PlayerVillageSpawnData {

    public static final AttachmentType<Optional<BlockPos>> TARGET_VILLAGE = AttachmentRegistry.create(
            Sushirpg.id("target_village"),
            builder -> builder.persistent(BlockPos.CODEC.optionalFieldOf("pos").codec()).copyOnDeath()
    );

    private PlayerVillageSpawnData() {}

    public static Optional<BlockPos> getTarget(ServerPlayer player) {
        return player.getAttachedOrElse(TARGET_VILLAGE, Optional.empty());
    }

    public static void setTarget(ServerPlayer player, BlockPos pos) {
        player.setAttached(TARGET_VILLAGE, Optional.ofNullable(pos));
    }

    public static void clearTarget(ServerPlayer player) {
        player.setAttached(TARGET_VILLAGE, Optional.empty());
    }
}
