package com.sushifishpirate.sushirpg.client.shader;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

/**
 * Extracts the bundled SuperDuperVanilla shader pack, checks Iris on world join,
 * and prompts the player to enable it on the High profile if it isn't already active.
 */
public final class ShaderPromptManager {

    public static final String PACK_FILE_NAME = "SuperDuperVanilla.zip";
    private static final String BUNDLED_RESOURCE = "/assets/sushirpg/shaderpacks/" + PACK_FILE_NAME;

    private static final String HIGH_PROFILE_CONFIG = String.join("\n",
        "# SuperDuperVanilla - High Profile (auto-configured by Sushi RPG)",
        "ANTI_ALIASING=2",
        "SHARPEN_FILTER=false",
        "BLOOM=true",
        "SHADOW_MAPPING=true",
        "SHADOW_COLOR=true",
        "SHADOW_FILTER=true",
        "ENTITY_SHADOWS=false",
        "shadowDistance=128.0",
        "shadowMapResolution=2048",
        "UNDERWATER_CAUSTICS=1",
        "SSAO=false",
        "SSR=true",
        "RAYTRACER_STEPS=32",
        "RAYTRACER_BISTEPS=4",
        "ROUGH_REFLECTIONS=true",
        "PREVIOUS_FRAME=true",
        "VOLUMETRIC_LIGHTING=true",
        "CLOUD_TYPE=1",
        "PBR_MODE=2",
        ""
    );

    private static boolean pendingPrompt = false;
    private static int delayTicks = 0;

    private ShaderPromptManager() {}

    public static void register() {
        ensureShaderPackExtracted();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ensureShaderPackExtracted();
            if (!isSuperDuperVanillaActive()) {
                pendingPrompt = true;
                delayTicks = 20; // wait ~1s so world & initial screens settle
            } else {
                pendingPrompt = false;
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            pendingPrompt = false;
            delayTicks = 0;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!pendingPrompt || client.player == null || client.level == null) return;
            if (delayTicks > 0) {
                delayTicks--;
                return;
            }
            // Don't overwrite ClassSelectionScreen or any other open screen
            if (client.gui.screen() != null) {
                return;
            }
            pendingPrompt = false;
            if (!isSuperDuperVanillaActive()) {
                client.gui.setScreen(new ShaderPromptScreen());
            }
        });
    }

    public static void ensureShaderPackExtracted() {
        Path dir = getShaderpacksDirectory();
        if (dir == null) return;
        Path target = dir.resolve(PACK_FILE_NAME);
        if (Files.exists(target)) return;

        try (InputStream in = ShaderPromptManager.class.getResourceAsStream(BUNDLED_RESOURCE)) {
            if (in == null) {
                Sushirpg.LOGGER.error("[SushiRPG] Bundled shader pack missing: {}", BUNDLED_RESOURCE);
                return;
            }
            Files.createDirectories(dir);
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            Sushirpg.LOGGER.info("[SushiRPG] Extracted built-in shader pack to {}", target);
        } catch (IOException e) {
            Sushirpg.LOGGER.error("[SushiRPG] Failed to extract built-in shader pack", e);
        }
    }

    @SuppressWarnings("unchecked")
    public static boolean isSuperDuperVanillaActive() {
        try {
            Class<?> irisClass = Class.forName("net.irisshaders.iris.Iris");
            Object config = irisClass.getMethod("getIrisConfig").invoke(null);
            if (config == null) return false;
            boolean enabled = (boolean) config.getClass().getMethod("areShadersEnabled").invoke(config);
            if (!enabled) return false;
            Optional<String> packOpt = (Optional<String>) config.getClass().getMethod("getShaderPackName").invoke(config);
            if (packOpt.isEmpty()) return false;
            return packOpt.get().toLowerCase(java.util.Locale.ROOT).contains("superdupervanilla");
        } catch (Throwable t) {
            Sushirpg.LOGGER.warn("[SushiRPG] Unable to query Iris shader status", t);
            return false;
        }
    }

    public static void enableSuperDuperVanillaHigh() {
        ensureShaderPackExtracted();
        Path dir = getShaderpacksDirectory();
        if (dir != null) {
            Path configFile = dir.resolve(PACK_FILE_NAME + ".txt");
            try {
                Files.createDirectories(dir);
                Files.writeString(configFile, HIGH_PROFILE_CONFIG, StandardCharsets.UTF_8);
            } catch (IOException e) {
                Sushirpg.LOGGER.error("[SushiRPG] Failed to write SuperDuperVanilla High profile config", e);
            }
        }

        try {
            Class<?> irisClass = Class.forName("net.irisshaders.iris.Iris");
            Object config = irisClass.getMethod("getIrisConfig").invoke(null);
            if (config != null) {
                Class<?> cfgClass = config.getClass();
                cfgClass.getMethod("setShaderPackName", String.class).invoke(config, PACK_FILE_NAME);
                cfgClass.getMethod("setShadersEnabled", boolean.class).invoke(config, true);
                cfgClass.getMethod("save").invoke(config);
            }
            Method clearQueue = irisClass.getMethod("clearShaderPackOptionQueue");
            clearQueue.invoke(null);
            Method reload = irisClass.getMethod("reload");
            reload.invoke(null);
            Sushirpg.LOGGER.info("[SushiRPG] Enabled SuperDuperVanilla (High profile) via Iris.");
        } catch (Throwable t) {
            Sushirpg.LOGGER.error("[SushiRPG] Failed to enable SuperDuperVanilla via Iris", t);
        }
    }

    private static Path getShaderpacksDirectory() {
        try {
            Class<?> irisClass = Class.forName("net.irisshaders.iris.Iris");
            Object dir = irisClass.getMethod("getShaderpacksDirectory").invoke(null);
            if (dir instanceof Path p) return p;
        } catch (Throwable ignored) {}
        Minecraft mc = Minecraft.getInstance();
        return mc.gameDirectory != null ? mc.gameDirectory.toPath().resolve("shaderpacks") : null;
    }
}
