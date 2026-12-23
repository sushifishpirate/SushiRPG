package com.sushifishpirate.sushirpg.item;

import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Central registry that maps items to their {@link ClassItemCategory}.
 * <p>
 * Rules:
 * <ol>
 *   <li>Explicitly registered items take top priority.</li>
 *   <li>Unregistered items are {@link ClassItemCategory#GENERIC} (usable by all).</li>
 * </ol>
 * Custom SushiRPG items will be registered here as they're created.
 */
public final class ClassItemRegistry {

    private static final Map<Item, ClassItemCategory> REGISTRY = new HashMap<>();

    private ClassItemRegistry() {}

    // ── Registration ───────────────────────────────────────────

    /** Register a single item to a class category. */
    public static void register(Item item, ClassItemCategory category) {
        REGISTRY.put(item, category);
    }

    // ── Queries ────────────────────────────────────────────────

    /**
     * Returns the class category for an item stack.
     * Returns {@link ClassItemCategory#GENERIC} if the item is not registered
     * (vanilla items without a class binding).
     */
    public static ClassItemCategory getCategory(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ClassItemCategory.GENERIC;
        ClassItemCategory cat = REGISTRY.get(stack.getItem());
        return cat != null ? cat : ClassItemCategory.GENERIC;
    }

    /**
     * Returns true if the given class is allowed to use / equip this item.
     * <ul>
     *   <li>GENERIC items → always allowed.</li>
     *   <li>Class-locked items → only allowed if playerClass matches the category's owner.</li>
     *   <li>null playerClass (no class chosen yet) → class-locked items are forbidden.</li>
     * </ul>
     */
    public static boolean canClassUse(RpgClass playerClass, ItemStack stack) {
        ClassItemCategory cat = getCategory(stack);
        if (!cat.isClassLocked()) return true;              // GENERIC → everyone
        if (playerClass == null) return false;               // no class → can't use locked items
        return cat.ownerClass() == playerClass;              // must match
    }

    /**
     * User-facing name of the required class, e.g. "Assassin".
     * Returns null for GENERIC items.
     */
    public static String requiredClassName(ItemStack stack) {
        ClassItemCategory cat = getCategory(stack);
        if (!cat.isClassLocked()) return null;
        return switch (cat.ownerClass()) {
            case ASSASSIN -> "Assassin";
            case MAGE     -> "Mage";
            case WARRIOR  -> "Warrior";
            case TANK     -> "Tank";
            case ARCHER   -> "Archer";
        };
    }

    /**
     * Returns the display string for a category, e.g. "Umbral Armor" or "Dagger Weapon".
     */
    public static String categoryDisplayString(ItemStack stack) {
        ClassItemCategory cat = getCategory(stack);
        if (!cat.isClassLocked()) return null;
        return cat.displayName() + " " + switch (cat.type()) {
            case ARMOR     -> "Armor";
            case WEAPON    -> "Weapon";
            case ACCESSORY -> "Accessory";
            case GENERIC   -> "";
        };
    }

    // ── Default registrations ──────────────────────────────────

    /**
     * Called from {@link com.sushifishpirate.sushirpg.Sushirpg#onInitialize()}.
     * Register your custom RPG items here as they're created.
     * Vanilla items are GENERIC by default (everyone can use them).
     */
    public static void registerDefaults() {
        // ═══════════════════════════════════════════════════════
        // Register custom SushiRPG items to their class categories here.
        // Example (when items are created later):
        //   register(SushirpgItems.SHADOW_DAGGER,    ClassItemCategory.DAGGER);
        //   register(SushirpgItems.UMBRAL_CHESTPLATE, ClassItemCategory.UMBRAL);
        //   register(SushirpgItems.ARCANE_STAFF,      ClassItemCategory.STAFF);
        //   register(SushirpgItems.IRON_MACE,         ClassItemCategory.MACE);
        //   register(SushirpgItems.OAK_LONGBOW,       ClassItemCategory.LONGBOW);
        // ═══════════════════════════════════════════════════════
    }
}
