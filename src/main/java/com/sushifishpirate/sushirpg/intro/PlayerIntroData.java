package com.sushifishpirate.sushirpg.intro;

import com.mojang.serialization.Codec;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/**
 * Per-player, per-world "has seen the intro" flag.
 *
 * Stored as a persistent Fabric data attachment on the player. Player data lives in the world's
 * save folder, so the flag is naturally per player and per world, survives game restarts, and
 * copyOnDeath() keeps it across death and respawn. Only the server reads or writes it.
 */
public final class PlayerIntroData {

    private static final AttachmentType<Boolean> INTRO_COMPLETED = AttachmentRegistry.create(
            Sushirpg.id("intro_completed"),
            builder -> builder.persistent(Codec.BOOL).copyOnDeath());

    private PlayerIntroData() {
    }

    public static boolean isCompleted(ServerPlayer player) {
        return player.getAttachedOrElse(INTRO_COMPLETED, false);
    }

    public static void markCompleted(ServerPlayer player) {
        player.setAttached(INTRO_COMPLETED, true);
    }
}
