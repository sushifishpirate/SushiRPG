package com.sushifishpirate.sushirpg.item;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Central registry mapping every Minecraft item to an RPG rarity and category.
 *
 * Rules:
 * - Registered items take top priority.
 * - Unregistered items automatically use smart heuristic fallback (material & type analysis).
 * - Custom SushiRPG items register directly here.
 */
public final class RpgItemRarityRegistry {

    private record RarityEntry(RpgItemRarity rarity, RpgItemCategory category) {}

    private static final Map<Item, RarityEntry> REGISTRY = new HashMap<>();

    public static void register(Item item, RpgItemRarity rarity, RpgItemCategory category) {
        REGISTRY.put(item, new RarityEntry(rarity, category));
    }

    public static RpgItemRarity getRarity(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return RpgItemRarity.COMMON;
        RarityEntry entry = REGISTRY.get(stack.getItem());
        if (entry != null) return entry.rarity();

        return getRarity(stack.getItem());
    }

    public static RpgItemCategory getCategory(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return RpgItemCategory.OTHER;
        RarityEntry entry = REGISTRY.get(stack.getItem());
        if (entry != null) return entry.category();

        Item item = stack.getItem();
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (name.contains("sword") || name.contains("bow") || name.contains("crossbow") || name.contains("trident") || name.contains("mace")) {
            return RpgItemCategory.WEAPON;
        } else if (name.contains("helmet") || name.contains("chestplate") || name.contains("leggings") || name.contains("boots") || name.contains("shield")) {
            return RpgItemCategory.ARMOR;
        } else if (name.contains("pickaxe") || name.contains("axe") || name.contains("shovel") || name.contains("hoe") || name.contains("shears") || name.contains("fishing_rod")) {
            return RpgItemCategory.TOOL;
        } else if (stack.has(DataComponents.FOOD)) {
            return RpgItemCategory.FOOD;
        } else if (item instanceof BlockItem) {
            return RpgItemCategory.BLOCK;
        }
        return RpgItemCategory.ITEM;
    }

    public static RpgItemRarity getRarity(Item item) {
        RarityEntry entry = REGISTRY.get(item);
        if (entry != null) return entry.rarity();

        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (name.contains("nether_star") || name.contains("dragon_egg") || name.contains("elytra") || name.contains("command_block") || name.contains("barrier")) {
            return RpgItemRarity.MYTHIC;
        } else if (name.contains("totem") || name.contains("enchanted_golden_apple") || name.contains("heart_of_the_sea") || name.contains("conduit")) {
            return RpgItemRarity.FABLED;
        } else if (name.contains("netherite") || name.contains("trident") || name.contains("beacon") || name.contains("ancient_debris") || name.contains("wither_skeleton_skull")) {
            return RpgItemRarity.LEGENDARY;
        } else if (name.contains("diamond") || name.contains("shulker") || name.contains("ender_eye") || name.contains("ender_pearl") || name.contains("enchanted_book")) {
            return RpgItemRarity.EPIC;
        } else if (name.contains("iron") || name.contains("gold") || name.contains("chainmail") || name.contains("emerald") || name.contains("lapis") || name.contains("redstone") || name.contains("obsidian") || name.contains("blaze") || name.contains("ghast")) {
            return RpgItemRarity.RARE;
        } else if (name.contains("stone") || name.contains("leather") || name.contains("copper") || name.contains("coal") || name.contains("arrow") || name.contains("tnt") || name.contains("potion")) {
            return RpgItemRarity.UNCOMMON;
        }
        return RpgItemRarity.COMMON;
    }

    public static RpgItemCategory getCategory(Item item) {
        RarityEntry entry = REGISTRY.get(item);
        if (entry != null) return entry.category();

        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (name.contains("sword") || name.contains("bow") || name.contains("crossbow") || name.contains("trident") || name.contains("mace")) {
            return RpgItemCategory.WEAPON;
        } else if (name.contains("helmet") || name.contains("chestplate") || name.contains("leggings") || name.contains("boots") || name.contains("shield")) {
            return RpgItemCategory.ARMOR;
        } else if (name.contains("pickaxe") || name.contains("axe") || name.contains("shovel") || name.contains("hoe") || name.contains("shears") || name.contains("fishing_rod")) {
            return RpgItemCategory.TOOL;
        } else if (item instanceof BlockItem) {
            return RpgItemCategory.BLOCK;
        }
        return RpgItemCategory.ITEM;
    }

    public static void registerDefaults() {
        // ═══ HEALTH POTIONS ════════════════════════════════════════════
        r(SushirpgItems.POTION_MINOR,    RpgItemRarity.COMMON,    RpgItemCategory.ITEM);
        r(SushirpgItems.POTION_SMALL,    RpgItemRarity.UNCOMMON,  RpgItemCategory.ITEM);
        r(SushirpgItems.POTION_LARGE,    RpgItemRarity.RARE,      RpgItemCategory.ITEM);
        r(SushirpgItems.POTION_SUPERIOR, RpgItemRarity.EPIC,      RpgItemCategory.ITEM);
        r(SushirpgItems.POTION_ETERNAL,  RpgItemRarity.LEGENDARY, RpgItemCategory.ITEM);

        // ═══ MYTHIC (Dark Red) ═════════════════════════════════════════
        r(Items.NETHER_STAR,            RpgItemRarity.MYTHIC, RpgItemCategory.ITEM);
        r(Items.DRAGON_EGG,             RpgItemRarity.MYTHIC, RpgItemCategory.ITEM);
        r(Items.ELYTRA,                 RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        r(Items.BEACON,                 RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.COMMAND_BLOCK,          RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.CHAIN_COMMAND_BLOCK,    RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.REPEATING_COMMAND_BLOCK,RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.STRUCTURE_BLOCK,        RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.JIGSAW,                 RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.BARRIER,                RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);
        r(Items.LIGHT,                  RpgItemRarity.MYTHIC, RpgItemCategory.BLOCK);

        // ═══ FABLED (Light Red) ════════════════════════════════════════
        r(Items.TOTEM_OF_UNDYING,       RpgItemRarity.FABLED, RpgItemCategory.ACCESSORY);
        r(Items.ENCHANTED_GOLDEN_APPLE, RpgItemRarity.FABLED, RpgItemCategory.FOOD);
        r(Items.END_CRYSTAL,            RpgItemRarity.FABLED, RpgItemCategory.ITEM);
        r(Items.DRAGON_BREATH,          RpgItemRarity.FABLED, RpgItemCategory.ITEM);
        r(Items.HEART_OF_THE_SEA,       RpgItemRarity.FABLED, RpgItemCategory.ITEM);
        r(Items.CONDUIT,                RpgItemRarity.FABLED, RpgItemCategory.BLOCK);

        // ═══ LEGENDARY (Gold) ══════════════════════════════════════════
        r(Items.NETHERITE_SWORD,        RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        r(Items.NETHERITE_AXE,          RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        r(Items.NETHERITE_PICKAXE,      RpgItemRarity.LEGENDARY, RpgItemCategory.TOOL);
        r(Items.NETHERITE_SHOVEL,       RpgItemRarity.LEGENDARY, RpgItemCategory.TOOL);
        r(Items.NETHERITE_HOE,          RpgItemRarity.LEGENDARY, RpgItemCategory.TOOL);
        r(Items.NETHERITE_HELMET,       RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        r(Items.NETHERITE_CHESTPLATE,   RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        r(Items.NETHERITE_LEGGINGS,     RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        r(Items.NETHERITE_BOOTS,        RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        r(Items.NETHERITE_INGOT,        RpgItemRarity.LEGENDARY, RpgItemCategory.ITEM);
        r(Items.NETHERITE_BLOCK,        RpgItemRarity.LEGENDARY, RpgItemCategory.BLOCK);
        r(Items.NETHERITE_SCRAP,        RpgItemRarity.LEGENDARY, RpgItemCategory.ITEM);
        r(Items.ANCIENT_DEBRIS,         RpgItemRarity.LEGENDARY, RpgItemCategory.BLOCK);
        r(Items.TRIDENT,                RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        r(Items.WITHER_SKELETON_SKULL,  RpgItemRarity.LEGENDARY, RpgItemCategory.ITEM);

        // ═══ EPIC (Light Purple) ═══════════════════════════════════════
        r(Items.DIAMOND_SWORD,          RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        r(Items.DIAMOND_AXE,            RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        r(Items.DIAMOND_PICKAXE,        RpgItemRarity.EPIC, RpgItemCategory.TOOL);
        r(Items.DIAMOND_SHOVEL,         RpgItemRarity.EPIC, RpgItemCategory.TOOL);
        r(Items.DIAMOND_HOE,            RpgItemRarity.EPIC, RpgItemCategory.TOOL);
        r(Items.DIAMOND_HELMET,         RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        r(Items.DIAMOND_CHESTPLATE,     RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        r(Items.DIAMOND_LEGGINGS,       RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        r(Items.DIAMOND_BOOTS,          RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        r(Items.DIAMOND,                RpgItemRarity.EPIC, RpgItemCategory.ITEM);
        r(Items.DIAMOND_BLOCK,          RpgItemRarity.EPIC, RpgItemCategory.BLOCK);
        r(Items.DIAMOND_ORE,            RpgItemRarity.EPIC, RpgItemCategory.BLOCK);
        r(Items.DEEPSLATE_DIAMOND_ORE,  RpgItemRarity.EPIC, RpgItemCategory.BLOCK);
        r(Items.ENCHANTING_TABLE,       RpgItemRarity.EPIC, RpgItemCategory.BLOCK);
        r(Items.ENDER_CHEST,            RpgItemRarity.EPIC, RpgItemCategory.BLOCK);
        r(Items.EXPERIENCE_BOTTLE,      RpgItemRarity.EPIC, RpgItemCategory.ITEM);
        r(Items.GOLDEN_APPLE,           RpgItemRarity.EPIC, RpgItemCategory.FOOD);
        r(Items.ENDER_PEARL,            RpgItemRarity.EPIC, RpgItemCategory.ITEM);
        r(Items.ENDER_EYE,              RpgItemRarity.EPIC, RpgItemCategory.ITEM);
        r(Items.SHULKER_SHELL,          RpgItemRarity.EPIC, RpgItemCategory.ITEM);
        r(Items.SHULKER_BOX,            RpgItemRarity.EPIC, RpgItemCategory.BLOCK);

        // ═══ RARE (Aqua) ═══════════════════════════════════════════════
        r(Items.IRON_SWORD,             RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        r(Items.IRON_AXE,               RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        r(Items.IRON_PICKAXE,           RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.IRON_SHOVEL,            RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.IRON_HOE,               RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.IRON_HELMET,            RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.IRON_CHESTPLATE,        RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.IRON_LEGGINGS,          RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.IRON_BOOTS,             RpgItemRarity.RARE, RpgItemCategory.ARMOR);

        r(Items.GOLDEN_SWORD,           RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        r(Items.GOLDEN_AXE,             RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        r(Items.GOLDEN_PICKAXE,         RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.GOLDEN_SHOVEL,          RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.GOLDEN_HOE,             RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.GOLDEN_HELMET,          RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.GOLDEN_CHESTPLATE,      RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.GOLDEN_LEGGINGS,        RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.GOLDEN_BOOTS,           RpgItemRarity.RARE, RpgItemCategory.ARMOR);

        r(Items.CHAINMAIL_HELMET,       RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.CHAINMAIL_CHESTPLATE,   RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.CHAINMAIL_LEGGINGS,     RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.CHAINMAIL_BOOTS,        RpgItemRarity.RARE, RpgItemCategory.ARMOR);

        r(Items.IRON_INGOT,             RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.IRON_BLOCK,             RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.GOLD_INGOT,             RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.GOLD_BLOCK,             RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.EMERALD,                RpgItemRarity.RARE, RpgItemCategory.CURRENCY);
        r(Items.EMERALD_BLOCK,          RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.LAPIS_LAZULI,           RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.LAPIS_BLOCK,            RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.REDSTONE,               RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.REDSTONE_BLOCK,         RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.OBSIDIAN,               RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.CRYING_OBSIDIAN,        RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.BOW,                    RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        r(Items.CROSSBOW,               RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        r(Items.SHIELD,                 RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        r(Items.SADDLE,                 RpgItemRarity.RARE, RpgItemCategory.ACCESSORY);
        r(Items.NAME_TAG,               RpgItemRarity.RARE, RpgItemCategory.ACCESSORY);
        r(Items.ANVIL,                  RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.BREWING_STAND,          RpgItemRarity.RARE, RpgItemCategory.BLOCK);
        r(Items.BLAZE_ROD,              RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.BLAZE_POWDER,           RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.GHAST_TEAR,             RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.AMETHYST_SHARD,         RpgItemRarity.RARE, RpgItemCategory.ITEM);
        r(Items.SPYGLASS,               RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.CLOCK,                  RpgItemRarity.RARE, RpgItemCategory.TOOL);
        r(Items.COMPASS,                RpgItemRarity.RARE, RpgItemCategory.TOOL);

        // ═══ UNCOMMON (Lime) ═══════════════════════════════════════════
        r(Items.STONE_SWORD,            RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        r(Items.STONE_AXE,              RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        r(Items.STONE_PICKAXE,          RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.STONE_SHOVEL,           RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.STONE_HOE,              RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);

        r(Items.LEATHER_HELMET,         RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        r(Items.LEATHER_CHESTPLATE,     RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        r(Items.LEATHER_LEGGINGS,       RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        r(Items.LEATHER_BOOTS,          RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);

        r(Items.COPPER_INGOT,           RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.RAW_IRON,               RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.RAW_GOLD,               RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.RAW_COPPER,             RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.COAL,                   RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.CHARCOAL,               RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.FLINT_AND_STEEL,        RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.FISHING_ROD,            RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.SHEARS,                 RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.LEAD,                   RpgItemRarity.UNCOMMON, RpgItemCategory.ACCESSORY);
        r(Items.BONE,                   RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.STRING,                 RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.GUNPOWDER,              RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.SLIME_BALL,             RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.LEATHER,                RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.ARROW,                  RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        r(Items.TNT,                    RpgItemRarity.UNCOMMON, RpgItemCategory.BLOCK);
        r(Items.BOOK,                   RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.ENCHANTED_BOOK,         RpgItemRarity.UNCOMMON, RpgItemCategory.ITEM);
        r(Items.BUCKET,                 RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.WATER_BUCKET,           RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.LAVA_BUCKET,            RpgItemRarity.UNCOMMON, RpgItemCategory.TOOL);
        r(Items.MILK_BUCKET,            RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);
        r(Items.TORCH,                  RpgItemRarity.UNCOMMON, RpgItemCategory.BLOCK);
        r(Items.LANTERN,                RpgItemRarity.UNCOMMON, RpgItemCategory.DECORATION);
        r(Items.CRAFTING_TABLE,         RpgItemRarity.UNCOMMON, RpgItemCategory.BLOCK);
        r(Items.FURNACE,                RpgItemRarity.UNCOMMON, RpgItemCategory.BLOCK);
        r(Items.CHEST,                  RpgItemRarity.UNCOMMON, RpgItemCategory.BLOCK);
        r(Items.COOKED_BEEF,            RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);
        r(Items.COOKED_PORKCHOP,        RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);
        r(Items.COOKED_CHICKEN,         RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);
        r(Items.COOKED_MUTTON,          RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);
        r(Items.COOKED_SALMON,          RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);
        r(Items.COOKED_COD,             RpgItemRarity.UNCOMMON, RpgItemCategory.FOOD);

        // ═══ COMMON (Grey) ═════════════════════════════════════════════
        r(Items.WOODEN_SWORD,           RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        r(Items.WOODEN_AXE,             RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        r(Items.WOODEN_PICKAXE,         RpgItemRarity.COMMON, RpgItemCategory.TOOL);
        r(Items.WOODEN_SHOVEL,          RpgItemRarity.COMMON, RpgItemCategory.TOOL);
        r(Items.WOODEN_HOE,             RpgItemRarity.COMMON, RpgItemCategory.TOOL);
        r(Items.BREAD,                  RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.APPLE,                  RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.POTATO,                 RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.CARROT,                 RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.BEETROOT,               RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.BEEF,                   RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.PORKCHOP,               RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.CHICKEN,                RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.MUTTON,                 RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.COD,                    RpgItemRarity.COMMON, RpgItemCategory.FOOD);
        r(Items.SALMON,                 RpgItemRarity.COMMON, RpgItemCategory.FOOD);
    }

    private static void r(Item item, RpgItemRarity rarity, RpgItemCategory category) {
        REGISTRY.put(item, new RarityEntry(rarity, category));
    }
}
