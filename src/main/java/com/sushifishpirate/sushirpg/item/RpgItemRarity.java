package com.sushifishpirate.sushirpg.item;

/**
 * SushiRPG Item Rarity tiers.
 * Each rarity has a display name, color code (ARGB), and a ChatFormatting-compatible color char.
 */
public enum RpgItemRarity {
    COMMON    ("COMMON",    0xFF9E9E9E, 0xFF888888, "7"),  // Grey
    UNCOMMON  ("UNCOMMON",  0xFF55FF55, 0xFF44CC44, "a"),  // Lime
    RARE      ("RARE",      0xFF55FFFF, 0xFF44CCCC, "b"),  // Aqua
    EPIC      ("EPIC",      0xFFFF55FF, 0xFFCC44CC, "d"),  // Light Purple
    LEGENDARY ("LEGENDARY", 0xFFFFAA00, 0xFFCC8800, "6"),  // Gold
    FABLED    ("FABLED",    0xFFFF5555, 0xFFCC4444, "c"),  // Light Red
    MYTHIC    ("MYTHIC",    0xFFAA0000, 0xFF880000, "4");  // Dark Red

    private final String displayName;
    private final int color;         // Primary text/glow color (ARGB)
    private final int darkColor;     // Darker variant for borders/accents
    private final String colorCode;  // Minecraft §-code letter

    RpgItemRarity(String displayName, int color, int darkColor, String colorCode) {
        this.displayName = displayName;
        this.color = color;
        this.darkColor = darkColor;
        this.colorCode = colorCode;
    }

    public String displayName() { return displayName; }
    public int color() { return color; }
    public int darkColor() { return darkColor; }
    public String colorCode() { return colorCode; }

    /** Get the RGB only (no alpha) for use in glow effects. */
    public int rgb() { return color & 0x00FFFFFF; }

    /** Get float R/G/B components (0..1). */
    public float r() { return ((color >> 16) & 0xFF) / 255f; }
    public float g() { return ((color >> 8) & 0xFF) / 255f; }
    public float b() { return (color & 0xFF) / 255f; }
}
