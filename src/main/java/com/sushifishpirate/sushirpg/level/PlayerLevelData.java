package com.sushifishpirate.sushirpg.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-authoritative persistent level and XP storage on players.
 * Preserved across player death/respawn via copyOnDeath().
 */
public final class PlayerLevelData {

    public record LevelProgress(int level, long xp) {
        public static final LevelProgress DEFAULT = new LevelProgress(0, 0L);

        public static final Codec<LevelProgress> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.INT.optionalFieldOf("level", 0).forGetter(LevelProgress::level),
                        Codec.LONG.optionalFieldOf("xp", 0L).forGetter(LevelProgress::xp)
                ).apply(instance, LevelProgress::new)
        );
    }

    private static final AttachmentType<LevelProgress> LEVEL_ATTACHMENT = AttachmentRegistry.create(
            Sushirpg.id("level_progress"),
            builder -> builder.persistent(LevelProgress.CODEC).copyOnDeath()
    );

    private PlayerLevelData() {
    }

    public static LevelProgress get(ServerPlayer player) {
        return player.getAttachedOrElse(LEVEL_ATTACHMENT, LevelProgress.DEFAULT);
    }

    public static void set(ServerPlayer player, LevelProgress progress) {
        player.setAttached(LEVEL_ATTACHMENT, progress);
    }
}
