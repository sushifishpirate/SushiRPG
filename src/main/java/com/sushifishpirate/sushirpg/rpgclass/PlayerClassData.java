package com.sushifishpirate.sushirpg.rpgclass;

import com.mojang.serialization.Codec;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/**
 * Per-player, per-world persistent class selection.
 * Stored as a Fabric data attachment (survives death via copyOnDeath).
 */
public final class PlayerClassData {

    private static final AttachmentType<String> CLASS_CHOSEN = AttachmentRegistry.create(
            Sushirpg.id("class_chosen"),
            builder -> builder.persistent(Codec.STRING).copyOnDeath());

    private PlayerClassData() {
    }

    public static boolean hasClass(ServerPlayer player) {
        String cls = player.getAttachedOrElse(CLASS_CHOSEN, "");
        return !cls.isEmpty() && RpgClass.fromString(cls) != null;
    }

    public static RpgClass getPlayerClass(ServerPlayer player) {
        String cls = player.getAttachedOrElse(CLASS_CHOSEN, "");
        return cls.isEmpty() ? null : RpgClass.fromString(cls);
    }

    public static void setPlayerClass(ServerPlayer player, RpgClass rpgClass) {
        player.setAttached(CLASS_CHOSEN, rpgClass.name());
    }

    public static void clearPlayerClass(ServerPlayer player) {
        player.setAttached(CLASS_CHOSEN, "");
    }
}
