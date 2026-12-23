package com.sushifishpirate.sushirpg.quest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sushifishpirate.sushirpg.Sushirpg;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads and caches UI element positions from {@code config/sushirpg/ui_layout.json}.
 *
 * <p>Positions can be hot-reloaded at any time with {@link #load()} (wired to
 * {@code /sushirpg reload}).
 */
public final class UiLayoutConfig {

    // ── Anchor points ─────────────────────────────────────────────────────
    public enum Anchor {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        LEFT_CENTER, CENTER, RIGHT_CENTER,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
    }

    /** Position record for a single HUD element. */
    public static final class ElementPosition {
        public final Anchor anchor;
        public final int offsetX;
        public final int offsetY;

        public ElementPosition(Anchor anchor, int offsetX, int offsetY) {
            this.anchor  = anchor;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
        }
    }

    // ── Defaults ──────────────────────────────────────────────────────────
    private static final Map<String, ElementPosition> DEFAULTS = new HashMap<>();
    static {
        DEFAULTS.put("level_hud",     new ElementPosition(Anchor.TOP_LEFT, 10, 10));
        // Placed in the MIDDLE LEFT of the screen
        DEFAULTS.put("quest_tracker", new ElementPosition(Anchor.LEFT_CENTER, 10, 0));
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Path.of("config", "sushirpg", "ui_layout.json");

    private static final Map<String, ElementPosition> POSITIONS = new HashMap<>();

    private UiLayoutConfig() {}

    // ── Load ──────────────────────────────────────────────────────────────
    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            writeDefaults();
        }

        POSITIONS.clear();
        POSITIONS.putAll(DEFAULTS);

        boolean needsRewrite = false;

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root != null) {
                for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                    JsonObject obj = entry.getValue().getAsJsonObject();
                    Anchor anchor = Anchor.valueOf(obj.get("anchor").getAsString().toUpperCase());
                    int ox = obj.has("offset_x") ? obj.get("offset_x").getAsInt() : 0;
                    int oy = obj.has("offset_y") ? obj.get("offset_y").getAsInt() : 0;

                    // Migrate old positions to middle-left if needed
                    if ("quest_tracker".equals(entry.getKey()) && (anchor == Anchor.RIGHT_CENTER || (anchor == Anchor.TOP_LEFT && oy == 52))) {
                        anchor = Anchor.LEFT_CENTER;
                        ox = 10;
                        oy = 0;
                        needsRewrite = true;
                    }

                    POSITIONS.put(entry.getKey(), new ElementPosition(anchor, ox, oy));
                }
            }
            Sushirpg.LOGGER.info("[SushiRPG] Loaded UI layout config ({} entries)", POSITIONS.size());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("[SushiRPG] Failed to read ui_layout.json – using defaults", e);
        }

        if (needsRewrite) {
            saveCurrent();
        }
    }

    public static ElementPosition getPosition(String elementId) {
        return POSITIONS.getOrDefault(elementId, DEFAULTS.getOrDefault(elementId,
                new ElementPosition(Anchor.LEFT_CENTER, 10, 0)));
    }

    public static int resolveX(String elementId, int screenWidth, int elementWidth) {
        ElementPosition pos = getPosition(elementId);
        int base = switch (pos.anchor) {
            case TOP_LEFT, LEFT_CENTER, BOTTOM_LEFT -> 0;
            case TOP_CENTER, CENTER, BOTTOM_CENTER   -> (screenWidth - elementWidth) / 2;
            case TOP_RIGHT, RIGHT_CENTER, BOTTOM_RIGHT -> screenWidth - elementWidth;
        };
        return base + pos.offsetX;
    }

    public static int resolveY(String elementId, int screenHeight, int elementHeight) {
        ElementPosition pos = getPosition(elementId);
        int base = switch (pos.anchor) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT         -> 0;
            case LEFT_CENTER, CENTER, RIGHT_CENTER       -> (screenHeight - elementHeight) / 2;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> screenHeight - elementHeight;
        };
        return base + pos.offsetY;
    }

    private static void writeDefaults() {
        saveMap(DEFAULTS);
    }

    private static void saveCurrent() {
        saveMap(POSITIONS);
    }

    private static void saveMap(Map<String, ElementPosition> map) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            JsonObject root = new JsonObject();
            for (Map.Entry<String, ElementPosition> entry : map.entrySet()) {
                JsonObject elem = new JsonObject();
                elem.addProperty("anchor",   entry.getValue().anchor.name());
                elem.addProperty("offset_x", entry.getValue().offsetX);
                elem.addProperty("offset_y", entry.getValue().offsetY);
                root.add(entry.getKey(), elem);
            }
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
            Sushirpg.LOGGER.info("[SushiRPG] Saved ui_layout.json");
        } catch (IOException e) {
            Sushirpg.LOGGER.error("[SushiRPG] Failed to write ui_layout.json", e);
        }
    }
}
