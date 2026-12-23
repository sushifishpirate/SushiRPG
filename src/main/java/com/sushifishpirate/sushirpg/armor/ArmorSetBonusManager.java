package com.sushifishpirate.sushirpg.armor;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/**
 * Server-side manager that checks equipped armor each tick (throttled)
 * and applies/removes set bonuses as attribute modifiers.
 */
public final class ArmorSetBonusManager {

    private static final Map<UUID, String> ACTIVE_BONUSES = new HashMap<>();

    // Modifier IDs for set bonuses
    private static final Identifier MOD_SET_HEALTH = Sushirpg.id("armor_set_health");
    private static final Identifier MOD_SET_SPEED = Sushirpg.id("armor_set_speed");
    private static final Identifier MOD_SET_ATTACK = Sushirpg.id("armor_set_attack");
    private static final Identifier MOD_SET_ARMOR = Sushirpg.id("armor_set_armor");

    // Modifier IDs for individual armor piece stats
    private static final Identifier MOD_PIECE_HEALTH = Sushirpg.id("armor_piece_health");
    private static final Identifier MOD_PIECE_ARMOR = Sushirpg.id("armor_piece_armor");
    private static final Identifier MOD_PIECE_STRENGTH = Sushirpg.id("armor_piece_strength");
    private static final Identifier MOD_PIECE_SPEED = Sushirpg.id("armor_piece_speed");

    private static int tickCounter = 0;

    private ArmorSetBonusManager() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 10 != 0) return;

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                checkAndApplySetBonus(player);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ACTIVE_BONUSES.remove(handler.player.getUUID());
        });
    }

    private static void checkAndApplySetBonus(ServerPlayer player) {
        List<Item> equipped = new ArrayList<>(4);
        int totalHealth = 0;
        int totalDefence = 0;
        int totalStrength = 0;
        int totalSpeed = 0;

        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                equipped.add(stack.getItem());
                ArmorStats stats = ArmorSetRegistry.getStatsForItem(stack.getItem());
                if (stats.hasAny()) {
                    totalHealth += stats.health();
                    totalDefence += stats.defence();
                    totalStrength += stats.strength();
                    totalSpeed += stats.movementSpeed();
                }
            }
        }

        // Apply piece stats
        applyPieceStatModifiers(player, totalHealth, totalDefence, totalStrength, totalSpeed);

        String newActiveSet = null;
        for (ArmorSetDefinition set : ArmorSetRegistry.allSets()) {
            if (set.isFullSet(equipped)) {
                newActiveSet = set.id();
                break;
            }
        }

        UUID playerId = player.getUUID();
        String currentSet = ACTIVE_BONUSES.get(playerId);

        if (Objects.equals(currentSet, newActiveSet)) return;

        if (currentSet != null) {
            removeAllBonusModifiers(player);
            ACTIVE_BONUSES.remove(playerId);

            ArmorSetDefinition oldSet = ArmorSetRegistry.getSet(currentSet);
            if (oldSet != null) {
                player.sendSystemMessage(
                        Component.literal("§7§o" + oldSet.displayName() + " bonus deactivated."),
                        true
                );
            }
        }

        if (newActiveSet != null) {
            ArmorSetDefinition set = ArmorSetRegistry.getSet(newActiveSet);
            if (set != null) {
                applyBonusModifiers(player, set);
                ACTIVE_BONUSES.put(playerId, newActiveSet);

                String rarityColor = switch (set.rarity()) {
                    case COMMON -> "§7";
                    case UNCOMMON -> "§a";
                    case RARE -> "§b";
                    case EPIC -> "§d";
                    case LEGENDARY -> "§6";
                    case MYTHIC -> "§4";
                    default -> "§f";
                };

                player.sendSystemMessage(
                        Component.literal(rarityColor + "§l" + set.displayName() + " §r" + rarityColor + "activated! §f" + set.setBonus()),
                        true
                );
            }
        }
    }

    private static void applyBonusModifiers(ServerPlayer player, ArmorSetDefinition set) {
        String bonus = set.setBonus().toLowerCase(Locale.ROOT);

        if (bonus.contains("movement speed")) {
            double percent = extractPercent(bonus, "movement speed");
            AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (attr != null) {
                attr.removeModifier(MOD_SET_SPEED);
                attr.addPermanentModifier(new AttributeModifier(
                        MOD_SET_SPEED, percent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        if (bonus.contains("max health")) {
            double percent = extractPercent(bonus, "max health");
            AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
            if (attr != null) {
                attr.removeModifier(MOD_SET_HEALTH);
                attr.addPermanentModifier(new AttributeModifier(
                        MOD_SET_HEALTH, percent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        if (bonus.contains("attack speed")) {
            double percent = extractPercent(bonus, "attack speed");
            AttributeInstance attr = player.getAttribute(Attributes.ATTACK_SPEED);
            if (attr != null) {
                attr.removeModifier(MOD_SET_ATTACK);
                attr.addPermanentModifier(new AttributeModifier(
                        MOD_SET_ATTACK, percent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        if (bonus.contains("defense")) {
            double percent = extractPercent(bonus, "defense");
            AttributeInstance attr = player.getAttribute(Attributes.ARMOR);
            if (attr != null) {
                attr.removeModifier(MOD_SET_ARMOR);
                attr.addPermanentModifier(new AttributeModifier(
                        MOD_SET_ARMOR, percent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        if (bonus.contains("damage") && !bonus.contains("critical damage")) {
            double percent = extractFirstPercent(bonus);
            AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attr != null) {
                attr.removeModifier(MOD_SET_ATTACK);
                attr.addPermanentModifier(new AttributeModifier(
                        MOD_SET_ATTACK, percent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        if (bonus.contains("critical damage")) {
            double percent = extractPercent(bonus, "critical damage");
            AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attr != null) {
                attr.removeModifier(MOD_SET_ATTACK);
                attr.addPermanentModifier(new AttributeModifier(
                        MOD_SET_ATTACK, percent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    private static void applyPieceStatModifiers(ServerPlayer player, int health, int defence, int strength, int speed) {
        // Health
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(MOD_PIECE_HEALTH);
            if (health > 0) {
                healthAttr.addPermanentModifier(new AttributeModifier(
                        MOD_PIECE_HEALTH, health, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // Defence (Armor attribute)
        AttributeInstance armorAttr = player.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(MOD_PIECE_ARMOR);
            if (defence > 0) {
                armorAttr.addPermanentModifier(new AttributeModifier(
                        MOD_PIECE_ARMOR, defence, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // Strength (Attack Damage)
        AttributeInstance strengthAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (strengthAttr != null) {
            strengthAttr.removeModifier(MOD_PIECE_STRENGTH);
            if (strength > 0) {
                strengthAttr.addPermanentModifier(new AttributeModifier(
                        MOD_PIECE_STRENGTH, strength, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // Movement Speed
        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(MOD_PIECE_SPEED);
            if (speed > 0) {
                speedAttr.addPermanentModifier(new AttributeModifier(
                        MOD_PIECE_SPEED, speed / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    private static void removeAllBonusModifiers(ServerPlayer player) {
        removeModifier(player, Attributes.MAX_HEALTH, MOD_SET_HEALTH);
        removeModifier(player, Attributes.MOVEMENT_SPEED, MOD_SET_SPEED);
        removeModifier(player, Attributes.ATTACK_DAMAGE, MOD_SET_ATTACK);
        removeModifier(player, Attributes.ATTACK_SPEED, MOD_SET_ATTACK);
        removeModifier(player, Attributes.ARMOR, MOD_SET_ARMOR);
    }

    private static void removeModifier(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, Identifier id) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst != null) inst.removeModifier(id);
    }

    private static double extractPercent(String bonus, String keyword) {
        int idx = bonus.indexOf(keyword);
        if (idx < 0) return 0;
        String before = bonus.substring(0, idx).trim();
        String[] tokens = before.split("\\s+");
        for (int i = tokens.length - 1; i >= 0; i--) {
            String t = tokens[i].replaceAll("[^0-9.]", "");
            if (!t.isEmpty()) {
                try { return Double.parseDouble(t); } catch (NumberFormatException e) { }
            }
        }
        return 0;
    }

    private static double extractFirstPercent(String bonus) {
        StringBuilder sb = new StringBuilder();
        boolean foundDigit = false;
        for (char c : bonus.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                sb.append(c);
                foundDigit = true;
            } else if (foundDigit) {
                break;
            }
        }
        try { return Double.parseDouble(sb.toString()); } catch (NumberFormatException e) { return 0; }
    }
}
