package com.sushifishpirate.sushirpg.client.quest;

import net.minecraft.core.BlockPos;

import java.util.Optional;

/**
 * Client-side store for active navigation waypoint (e.g. starter village).
 */
public final class ClientWaypointManager {

    private static Optional<BlockPos> targetPos = Optional.empty();

    private ClientWaypointManager() {}

    public static void setTarget(Optional<BlockPos> pos) {
        targetPos = pos;
    }

    public static Optional<BlockPos> getTarget() {
        return targetPos;
    }

    public static boolean hasTarget() {
        return targetPos.isPresent();
    }
}
