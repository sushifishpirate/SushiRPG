package com.sushifishpirate.sushirpg.world;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.sushifishpirate.sushirpg.Sushirpg;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Parses and pastes Sponge .schem (v2/v3) into the void Overworld at (0, 100, 0).
 */
public final class AxiomBlueprintPaster {

    private static final boolean PASTE_ENABLED = false; // Temp disabled while using "Temp RPG World"
    private static final String RESOURCE_PATH = "/data/sushirpg/structures/valehart_kingdom.schem";
    private static final BlockPos ORIGIN = new BlockPos(0, 100, 0);
    private static final java.util.Queue<BlockPos> PENDING_LIGHT_BLOCKS = new java.util.ArrayDeque<>();
    private static final java.util.Queue<BlockPos> PENDING_SKY_CHECKS = new java.util.ArrayDeque<>();

    private AxiomBlueprintPaster() {}

    public static void registerTick() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING_LIGHT_BLOCKS.isEmpty() && PENDING_SKY_CHECKS.isEmpty()) return;
            var overworld = server.overworld();
            var lightEngine = overworld.getChunkSource().getLightEngine();

            // Drain sky/surface light checks first (fast, lights grass/entities near spawn)
            int skyBudget = 200;
            while (skyBudget-- > 0 && !PENDING_SKY_CHECKS.isEmpty()) {
                BlockPos pos = PENDING_SKY_CHECKS.poll();
                try {
                    lightEngine.checkBlock(pos);
                } catch (Throwable ignored) {}
            }

            // Drain light-emitting blocks (minecraft:light, torches, lanterns, etc.)
            int blockBudget = 400;
            while (blockBudget-- > 0 && !PENDING_LIGHT_BLOCKS.isEmpty()) {
                BlockPos pos = PENDING_LIGHT_BLOCKS.poll();
                try {
                    lightEngine.checkBlock(pos);
                } catch (Throwable ignored) {}
            }
        });
    }

    public static void pasteIfNeeded(ServerLevel overworld) {
        if (!PASTE_ENABLED) return;
        Path marker = overworld.getServer().getWorldPath(LevelResource.ROOT).resolve("sushirpg_blueprint_pasted");
        if (Files.exists(marker)) return;

        try (InputStream raw = AxiomBlueprintPaster.class.getResourceAsStream(RESOURCE_PATH)) {
            if (raw == null) {
                Sushirpg.LOGGER.error("[SushiRPG] Missing schematic resource: {}", RESOURCE_PATH);
                return;
            }
            CompoundTag root = NbtIo.readCompressed(raw, NbtAccounter.unlimitedHeap());
            // Sponge v3 wraps everything inside "Schematic", v2 puts it at root
            CompoundTag schem = root.contains("Schematic") ? root.getCompoundOrEmpty("Schematic") : root;

            int width = schem.getShortOr("Width", (short) 0) & 0xFFFF;
            int height = schem.getShortOr("Height", (short) 0) & 0xFFFF;
            int length = schem.getShortOr("Length", (short) 0) & 0xFFFF;

            int offX = 0, offY = 0, offZ = 0;
            int[] offsetArr = schem.getIntArray("Offset").orElse(new int[0]);
            if (offsetArr.length == 3) {
                offX = offsetArr[0];
                offY = offsetArr[1];
                offZ = offsetArr[2];
            } else {
                CompoundTag meta = schem.getCompoundOrEmpty("Metadata");
                offX = meta.getIntOr("WEOffsetX", 0);
                offY = meta.getIntOr("WEOffsetY", 0);
                offZ = meta.getIntOr("WEOffsetZ", 0);
            }

            CompoundTag blocksTag = schem.contains("Blocks") ? schem.getCompoundOrEmpty("Blocks") : schem;
            CompoundTag paletteTag = blocksTag.getCompoundOrEmpty("Palette");
            byte[] blockData = blocksTag.getByteArray("Data").orElseGet(() -> blocksTag.getByteArray("BlockData").orElse(new byte[0]));

            int maxId = -1;
            Map<Integer, BlockState> paletteMap = new HashMap<>();
            for (String key : paletteTag.keySet()) {
                int id = paletteTag.getIntOr(key, -1);
                if (id >= 0) {
                    paletteMap.put(id, parseBlockState(key));
                    if (id > maxId) maxId = id;
                }
            }
            BlockState[] paletteArr = new BlockState[maxId + 1];
            boolean[] isEmissive = new boolean[maxId + 1];
            for (var entry : paletteMap.entrySet()) {
                BlockState st = entry.getValue();
                if (!st.isAir()) {
                    paletteArr[entry.getKey()] = st;
                    isEmissive[entry.getKey()] = st.getLightEmission() > 0;
                }
            }

            int startX = ORIGIN.getX() + offX;
            int startY = ORIGIN.getY() + offY;
            int startZ = ORIGIN.getZ() + offZ;

            int minY = overworld.getMinY();
            int maxY = overworld.getMaxY();
            int originX = ORIGIN.getX();
            int originZ = ORIGIN.getZ();

            int pastedBlocks = 0;
            int i = 0;
            int dataLen = blockData.length;
            var chunkCache = new HashMap<Long, net.minecraft.world.level.chunk.LevelChunk>();
            long lastCk = Long.MIN_VALUE;
            net.minecraft.world.level.chunk.LevelChunk lastChunk = null;
            int lastSecIdx = -1;
            net.minecraft.world.level.chunk.LevelChunkSection lastSection = null;

            for (int y = 0; y < height && i < dataLen; y++) {
                int wy = startY + y;
                boolean yValid = wy >= minY && wy <= maxY;
                for (int z = 0; z < length && i < dataLen; z++) {
                    int wz = startZ + z;
                    int cz = wz >> 4;
                    int lz = wz & 15;
                    for (int x = 0; x < width && i < dataLen; x++) {
                        int value = 0;
                        int shift = 0;
                        while (i < dataLen) {
                            byte b = blockData[i++];
                            value |= (b & 0x7F) << shift;
                            if ((b & 0x80) == 0) break;
                            shift += 7;
                        }
                        if (!yValid || value < 0 || value > maxId) continue;
                        BlockState state = paletteArr[value];
                        if (state == null) continue;

                        int wx = startX + x;
                        int cx = wx >> 4;
                        long ck = (((long) cx) << 32) | (cz & 0xFFFFFFFFL);
                        if (ck != lastCk) {
                            lastCk = ck;
                            lastChunk = chunkCache.get(ck);
                            if (lastChunk == null) {
                                lastChunk = overworld.getChunk(cx, cz);
                                chunkCache.put(ck, lastChunk);
                            }
                            lastSecIdx = lastChunk.getSectionIndex(wy);
                            lastSection = (lastSecIdx >= 0 && lastSecIdx < lastChunk.getSectionsCount())
                                    ? lastChunk.getSection(lastSecIdx) : null;
                        } else {
                            int secIdx = lastChunk.getSectionIndex(wy);
                            if (secIdx != lastSecIdx) {
                                lastSecIdx = secIdx;
                                lastSection = (secIdx >= 0 && secIdx < lastChunk.getSectionsCount())
                                        ? lastChunk.getSection(secIdx) : null;
                            }
                        }

                        if (lastSection != null) {
                            lastSection.setBlockState(wx & 15, wy & 15, lz, state, false);
                            if (isEmissive[value] && PENDING_LIGHT_BLOCKS.size() < 200_000) {
                                int dx = wx - originX;
                                int dz = wz - originZ;
                                if (dx * dx + dz * dz <= 160 * 160) {
                                    PENDING_LIGHT_BLOCKS.add(new BlockPos(wx, wy, wz));
                                }
                            }
                            pastedBlocks++;
                        }
                    }
                }
            }
            var heightmapTypes = java.util.EnumSet.of(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE
            );
            var biomeRegistry = overworld.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
            var paleGarden = biomeRegistry.getOrThrow(net.minecraft.world.level.biome.Biomes.PALE_GARDEN);

            var lightEngine = overworld.getChunkSource().getLightEngine();
            for (var chunk : chunkCache.values()) {
                var sections = chunk.getSections();
                var cpos = chunk.getPos();
                int chunkMinX = cpos.getMinBlockX();
                int chunkMaxX = cpos.getMaxBlockX();
                int chunkMinZ = cpos.getMinBlockZ();
                int chunkMaxZ = cpos.getMaxBlockZ();
                boolean inPaleZone = chunkMaxX >= -500 && chunkMinX <= 499 && chunkMaxZ >= -500 && chunkMinZ <= 499;
                for (int s = 0; s < sections.length; s++) {
                    sections[s].recalcBlockCounts();
                    if (inPaleZone) {
                        sections[s].fillBiomesFromNoise((qx, qy, qz) -> {
                            int bx = qx << 2;
                            int bz = qz << 2;
                            if (bx >= -500 && bx <= 499 && bz >= -500 && bz <= 499) {
                                return paleGarden;
                            }
                            return chunk.getNoiseBiome(qx, qy, qz);
                        }, chunkMinX >> 2, chunk.getSectionYFromSectionIndex(s) << 2, chunkMinZ >> 2);
                    }
                    if (!sections[s].hasOnlyAir()) {
                        lightEngine.updateSectionStatus(
                            net.minecraft.core.SectionPos.of(cpos, chunk.getSectionYFromSectionIndex(s)),
                            false
                        );
                    }
                }
                net.minecraft.world.level.levelgen.Heightmap.primeHeightmaps(chunk, heightmapTypes);
                chunk.initializeLightSources();
                chunk.setLightCorrect(true);
                chunk.markUnsaved();
            }

            // Queue a lightweight sky/block check at spawn & Adam so grass and NPCs are lit immediately
            var spawnArea = new BlockPos[]{
                new BlockPos(0, 101, 0),
                new BlockPos(9, 101, 22),
                new BlockPos(-12, 101, 72)
            };
            for (BlockPos center : spawnArea) {
                for (int dx = -16; dx <= 16; dx += 4) {
                    for (int dz = -16; dz <= 16; dz += 4) {
                        PENDING_SKY_CHECKS.add(center.offset(dx, 0, dz));
                    }
                }
            }

            BlockPos spawnPos = ORIGIN;
            if (!overworld.getBlockState(spawnPos).isAir()) {
                spawnPos = spawnPos.above();
            }
            overworld.setRespawnData(net.minecraft.world.level.storage.LevelData.RespawnData.of(overworld.dimension(), spawnPos, 0.0f, 0.0f));

            // Spawn Adam NPC at (9.5, 100, 22.5) facing yaw 156.0, pitch -2.1
            var adam = com.sushifishpirate.sushirpg.entity.SushirpgEntities.ADAM_NPC.create(
                overworld, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE
            );
            if (adam != null) {
                adam.setPos(9.5, 100.0, 22.5);
                adam.setYRot(156.0f);
                adam.setXRot(-2.1f);
                adam.setYHeadRot(156.0f);
                overworld.addFreshEntity(adam);
            }

            // Spawn Sebastian NPC at (-12.324, 100, 72.501) facing yaw -90.2, pitch 2.4
            var seb = com.sushifishpirate.sushirpg.entity.SushirpgEntities.SEBASTIAN_NPC.create(
                overworld, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE
            );
            if (seb != null) {
                seb.setPos(-12.324, 100.0, 72.501);
                seb.setYRot(-90.2f);
                seb.setXRot(2.4f);
                seb.setYHeadRot(-90.2f);
                overworld.addFreshEntity(seb);
            }

            Files.writeString(marker, "pasted=" + pastedBlocks + "\nspawn=" + spawnPos.getX() + "," + spawnPos.getY() + "," + spawnPos.getZ());
            Sushirpg.LOGGER.info("[SushiRPG] Pasted valehart_kingdom.schem ({} blocks), spawn={}", pastedBlocks, spawnPos);
        } catch (IOException e) {
            Sushirpg.LOGGER.error("[SushiRPG] Failed to paste valehart_kingdom.schem", e);
        }
    }

    private static BlockState parseBlockState(String spec) {
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, spec, false).blockState();
        } catch (CommandSyntaxException e) {
            return Blocks.AIR.defaultBlockState();
        }
    }

    public static BlockPos getSavedSpawn(ServerLevel overworld) {
        Path marker = overworld.getServer().getWorldPath(LevelResource.ROOT).resolve("sushirpg_blueprint_pasted");
        if (Files.exists(marker)) {
            try {
                for (String line : Files.readAllLines(marker)) {
                    if (line.startsWith("spawn=")) {
                        String[] parts = line.substring(6).split(",");
                        if (parts.length == 3) {
                            return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return ORIGIN;
    }
}
