package com.sushifishpirate.sushirpg.client.tooltip;

import com.sushifishpirate.sushirpg.armor.ArmorSetDefinition;
import com.sushifishpirate.sushirpg.armor.ArmorSetRegistry;
import com.sushifishpirate.sushirpg.armor.ArmorStats;
import com.sushifishpirate.sushirpg.item.ClassItemCategory;
import com.sushifishpirate.sushirpg.item.ClassItemRegistry;
import com.sushifishpirate.sushirpg.item.RpgItemCategory;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.item.RpgItemRarityRegistry;
import com.sushifishpirate.sushirpg.weapon.WeaponDefinition;
import com.sushifishpirate.sushirpg.weapon.WeaponRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Handles RPG tooltip text preparation:
 * - Title line colored by item rarity (un-bolded as requested)
 * - Cleans enchantment lines and records tier levels for textured Roman numeral badges
 * - Adds spacing for bottom textured rarity and category badges (NO RAW TEXT BADGES!)
 */
public final class RpgTooltipEnhancer {

    public static ItemStack currentHoveredStack = ItemStack.EMPTY;
    public static final Map<Integer, Integer> currentLineEnchants = new HashMap<>();

    private static final Map<String, Integer> ROMAN_TO_INT = Map.of(
            "I", 1, "II", 2, "III", 3, "IV", 4, "V", 5,
            "VI", 6, "VII", 7, "VIII", 8, "IX", 9, "X", 10
    );

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (stack == null || stack.isEmpty() || lines == null || lines.isEmpty()) return;

            currentHoveredStack = stack;
            currentLineEnchants.clear();

            RpgItemRarity rarity = RpgItemRarityRegistry.getRarity(stack);
            RpgItemCategory category = RpgItemRarityRegistry.getCategory(stack);

            // 1. Color item title line with rarity color (NON-BOLD)
            Component originalName = lines.get(0);
            lines.set(0, Component.literal(originalName.getString())
                    .withStyle(Style.EMPTY.withColor(rarity.color()).withBold(false)));

            // 2. Format enchantments: keep enchant name and leave space on the right for textured badge
            formatEnchantmentLines(lines);

            // Find insertion index before vanilla 'When in/on ...' attribute lines
            int insertIndex = findAttributeInsertIndex(lines);

            List<Component> customLines = new ArrayList<>();
            // Class requirement & armor/weapon type
            addClassRequirementLines(stack, customLines);
            // Armor Set, stats, unbolded set bonus, 2-line lore
            addArmorSetLines(stack, customLines);
            // Weapon stats & 2-line lore
            addWeaponLines(stack, customLines);

            if (!customLines.isEmpty()) {
                lines.addAll(insertIndex, customLines);
            }

            // 3. Shop Cost & Stock before the bottom badge row (no overlap, 1-line gap)
            var customData = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (customData != null && customData.copyTag().contains("sushirpg_shop_stock")) {
                var tag = customData.copyTag();
                int cost = tag.getIntOr("sushirpg_shop_cost", 0);
                int stock = tag.getIntOr("sushirpg_shop_stock", 0);
                String stockColor = stock > 0 ? "§a" : "§c";
                lines.add(Component.literal(""));
                lines.add(Component.literal("§7Cost: §e" + cost + " §6Gold"));
                lines.add(Component.literal("§7Stock: " + stockColor + stock + " §7remaining"));
                lines.add(Component.literal(stock > 0 ? "§eClick to trade!" : "§cOut of stock!"));
            }
            lines.add(Component.literal(""));

            // 4. Bottom spacing for textured badges (NO plain text badges!)
            int rarityWidth = getRarityBadgeWidth(rarity);
            int categoryWidth = getCategoryBadgeWidth(category);
            int totalBadgeW = rarityWidth + categoryWidth + 6;
            int spaceChars = Math.max(16, (totalBadgeW + 3) / 4);
            lines.add(Component.literal(" ".repeat(spaceChars)));
        });
    }

    private static int findAttributeInsertIndex(List<Component> lines) {
        for (int i = 1; i < lines.size(); i++) {
            String text = lines.get(i).getString().toLowerCase();
            // Detect vanilla attribute section headers like "When on Head:", "When on Body:", etc.
            if (text.startsWith("when on ") || text.startsWith("when in ") || text.startsWith("when equipped")) {
                // If there's an empty line right before it, insert before that empty line
                if (i > 1 && lines.get(i - 1).getString().trim().isEmpty()) {
                    return i - 1;
                }
                return i;
            }
        }
        return lines.size();
    }

    private static void addClassRequirementLines(ItemStack stack, List<Component> lines) {
        ClassItemCategory cat = ClassItemRegistry.getCategory(stack);
        if (!cat.isClassLocked()) return;

        String required = ClassItemRegistry.requiredClassName(stack);
        String catDisplay = ClassItemRegistry.categoryDisplayString(stack);

        // Color code by class
        String classColor = switch (cat.ownerClass()) {
            case ASSASSIN -> "§c";   // Red
            case MAGE     -> "§5";   // Dark Purple
            case WARRIOR  -> "§9";   // Blue
            case TANK     -> "§b";   // Aqua / Teal
            case ARCHER   -> "§a";   // Green
        };

        lines.add(Component.literal(""));
        lines.add(Component.literal("§7Class: " + classColor + required));
        lines.add(Component.literal("§7Type: §f" + catDisplay));
    }

    private static void addArmorSetLines(ItemStack stack, List<Component> lines) {
        ArmorSetDefinition set = ArmorSetRegistry.getSetForItem(stack.getItem());
        if (set == null) return;

        String rarityColor = switch (set.rarity()) {
            case COMMON -> "§7";
            case UNCOMMON -> "§a";
            case RARE -> "§b";
            case EPIC -> "§d";
            case LEGENDARY -> "§6";
            case MYTHIC -> "§4";
            default -> "§f";
        };

        // Count equipped pieces of this specific set on the local player
        int equippedCount = 0;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            List<Item> equipped = new ArrayList<>(4);
            for (EquipmentSlot slot : new EquipmentSlot[]{
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack equippedStack = player.getItemBySlot(slot);
                if (!equippedStack.isEmpty()) {
                    equipped.add(equippedStack.getItem());
                }
            }
            equippedCount = set.countEquipped(equipped);
        }

        lines.add(Component.literal(""));
        lines.add(Component.literal(rarityColor + set.displayName() + " (" + equippedCount + "/4)"));

        // Item stats section
        ArmorStats stats = ArmorSetRegistry.getStatsForItem(stack.getItem());
        if (stats.hasAny()) {
            if (stats.health() > 0) lines.add(Component.literal(" §c❤ +" + stats.health() + " Max Health"));
            if (stats.defence() > 0) lines.add(Component.literal(" §9🛡 +" + stats.defence() + " Defense"));
            if (stats.strength() > 0) lines.add(Component.literal(" §4⚔ +" + stats.strength() + " Strength"));
            if (stats.intelligence() > 0) lines.add(Component.literal(" §b✦ +" + stats.intelligence() + " Intelligence"));
            if (stats.critChance() > 0) lines.add(Component.literal(" §e☣ +" + stats.critChance() + "% Crit Chance"));
            if (stats.critDamage() > 0) lines.add(Component.literal(" §6💥 +" + stats.critDamage() + "% Crit Damage"));
            if (stats.evasion() > 0) lines.add(Component.literal(" §a💨 +" + stats.evasion() + "% Evasion"));
            if (stats.movementSpeed() > 0) lines.add(Component.literal(" §f⚡ +" + stats.movementSpeed() + "% Speed"));
        }

        // Unbolded Set Bonus
        lines.add(Component.literal(""));
        lines.add(Component.literal(" §6Full Set Bonus:"));
        lines.add(Component.literal("  §e" + set.setBonus()));

        // 2-Line Lore
        List<String> loreLines = set.loreLines();
        if (loreLines != null && !loreLines.isEmpty()) {
            lines.add(Component.literal(""));
            for (String line : loreLines) {
                lines.add(Component.literal("§7§o\"" + line + "\""));
            }
        }
    }

    private static void addWeaponLines(ItemStack stack, List<Component> lines) {
        WeaponDefinition weapon = WeaponRegistry.getWeapon(stack.getItem());
        if (weapon == null) return;

        // Weapon bonus stats section
        ArmorStats stats = weapon.stats();
        if (stats != null && stats.hasAny()) {
            lines.add(Component.literal(""));
            if (stats.strength() > 0) lines.add(Component.literal(" §4⚔ +" + stats.strength() + " Strength"));
            if (stats.intelligence() > 0) lines.add(Component.literal(" §b✦ +" + stats.intelligence() + " Intelligence"));
            if (stats.critChance() > 0) lines.add(Component.literal(" §e☣ +" + stats.critChance() + "% Crit Chance"));
            if (stats.critDamage() > 0) lines.add(Component.literal(" §6💥 +" + stats.critDamage() + "% Crit Damage"));
            if (stats.evasion() > 0) lines.add(Component.literal(" §a💨 +" + stats.evasion() + "% Evasion"));
            if (stats.health() > 0) lines.add(Component.literal(" §c❤ +" + stats.health() + " Max Health"));
            if (stats.defence() > 0) lines.add(Component.literal(" §9🛡 +" + stats.defence() + " Defense"));
            if (stats.movementSpeed() > 0) lines.add(Component.literal(" §f⚡ +" + stats.movementSpeed() + "% Speed"));
        }

        // 2-Line Lore
        List<String> loreLines = weapon.loreLines();
        if (loreLines != null && !loreLines.isEmpty()) {
            lines.add(Component.literal(""));
            for (String line : loreLines) {
                lines.add(Component.literal("§7§o\"" + line + "\""));
            }
        }
    }

    private static void formatEnchantmentLines(List<Component> lines) {
        for (int i = 1; i < lines.size(); i++) {
            String str = lines.get(i).getString().trim();
            int lastSpace = str.lastIndexOf(' ');
            if (lastSpace > 0) {
                String suffix = str.substring(lastSpace + 1);
                Integer level = ROMAN_TO_INT.get(suffix);
                if (level != null) {
                    String enchantName = str.substring(0, lastSpace);
                    currentLineEnchants.put(i, level);
                    // Add whitespace padding so the Roman numeral badge doesn't overlap text
                    lines.set(i, Component.literal("§f" + enchantName + "       "));
                }
            }
        }
    }

    public static int getRarityBadgeWidth(RpgItemRarity rarity) {
        return switch (rarity) {
            case COMMON -> 48;
            case UNCOMMON -> 59;
            case RARE -> 32;
            case EPIC -> 29;
            case LEGENDARY -> 60;
            case FABLED -> 42;
            case MYTHIC -> 41;
        };
    }

    public static int getCategoryBadgeWidth(RpgItemCategory category) {
        return switch (category) {
            case WEAPON -> 46;
            case ARMOR -> 41;
            case TOOL -> 33;
            case FOOD -> 33;
            case BLOCK -> 39;
            case ITEM -> 29;
            case DECORATION -> 64;
            case CURRENCY -> 55;
            case ACCESSORY -> 61;
            case COSMETIC -> 53;
            case FURNITURE -> 56;
            case HAT -> 26;
            case PET -> 25;
            default -> 38;
        };
    }

    public static int getNumeralBadgeWidth(int level) {
        return switch (level) {
            case 1 -> 14;
            case 2, 3 -> 17;
            case 4 -> 19;
            case 5 -> 16;
            case 6, 7 -> 20;
            case 8 -> 24;
            case 9 -> 20;
            case 10 -> 18;
            default -> 16;
        };
    }
}
