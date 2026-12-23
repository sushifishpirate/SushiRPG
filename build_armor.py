import os

BASE = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main"
JAVA_PKG = os.path.join(BASE, "java", "com", "sushifishpirate", "sushirpg")
armor_dir = os.path.join(JAVA_PKG, "armor")
os.makedirs(armor_dir, exist_ok=True)

# 1. ArmorSetDefinition.java
armor_set_def_java = """package com.sushifishpirate.sushirpg.armor;

import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Immutable definition of a single armor set.
 */
public record ArmorSetDefinition(
        String id,
        String displayName,
        RpgClass rpgClass,
        RpgItemRarity rarity,
        String armorType,
        String setBonus,
        List<Item> pieces
) {
    public boolean contains(Item item) {
        return pieces.contains(item);
    }

    public int countEquipped(List<Item> equippedItems) {
        int count = 0;
        for (Item equipped : equippedItems) {
            if (pieces.contains(equipped)) count++;
        }
        return count;
    }

    public boolean isFullSet(List<Item> equippedItems) {
        return countEquipped(equippedItems) >= pieces.size() && !pieces.isEmpty();
    }
}
"""
with open(os.path.join(armor_dir, "ArmorSetDefinition.java"), "w", encoding="utf-8") as f:
    f.write(armor_set_def_java)

# 2. ArmorSetRegistry.java
armor_set_registry_java = """package com.sushifishpirate.sushirpg.armor;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.item.RpgItemRarity;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Loads armor set definitions from data/sushirpg/armor_sets.json
 */
public final class ArmorSetRegistry {

    private static final Map<String, ArmorSetDefinition> BY_NAME = new LinkedHashMap<>();
    private static final Map<Item, ArmorSetDefinition> BY_ITEM = new HashMap<>();

    private ArmorSetRegistry() {}

    public static void load() {
        BY_NAME.clear();
        BY_ITEM.clear();

        try (InputStream is = ArmorSetRegistry.class.getResourceAsStream("/data/sushirpg/armor_sets.json")) {
            if (is == null) {
                Sushirpg.LOGGER.error("armor_sets.json not found on classpath!");
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();

            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                String setId = entry.getKey();
                JsonObject obj = entry.getValue().getAsJsonObject();

                String displayName = obj.get("display_name").getAsString();
                RpgClass rpgClass = RpgClass.fromString(obj.get("class").getAsString());
                RpgItemRarity rarity = RpgItemRarity.valueOf(obj.get("rarity").getAsString().toUpperCase(Locale.ROOT));
                String armorType = obj.get("armor_type").getAsString();
                String setBonus = obj.get("set_bonus").getAsString();

                List<Item> pieces = new ArrayList<>();
                for (JsonElement pieceEl : obj.getAsJsonArray("pieces")) {
                    String pieceId = pieceEl.getAsString();
                    Identifier id = Sushirpg.id(pieceId);
                    Item item = BuiltInRegistries.ITEM.getValue(id);
                    if (item != null) {
                        pieces.add(item);
                    } else {
                        Sushirpg.LOGGER.warn("Armor set '{}' references unknown item: {}", setId, pieceId);
                    }
                }

                ArmorSetDefinition def = new ArmorSetDefinition(setId, displayName, rpgClass, rarity, armorType, setBonus, List.copyOf(pieces));
                BY_NAME.put(setId, def);
                for (Item piece : pieces) {
                    BY_ITEM.put(piece, def);
                }
            }

            Sushirpg.LOGGER.info("Loaded {} armor sets ({} items mapped).", BY_NAME.size(), BY_ITEM.size());
        } catch (Exception e) {
            Sushirpg.LOGGER.error("Failed to load armor_sets.json: {}", e.getMessage(), e);
        }
    }

    public static ArmorSetDefinition getSetForItem(Item item) {
        return BY_ITEM.get(item);
    }

    public static ArmorSetDefinition getSet(String id) {
        return BY_NAME.get(id);
    }

    public static Collection<ArmorSetDefinition> allSets() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }

    public static List<ArmorSetDefinition> setsForClass(RpgClass rpgClass) {
        List<ArmorSetDefinition> result = new ArrayList<>();
        for (ArmorSetDefinition def : BY_NAME.values()) {
            if (def.rpgClass() == rpgClass) result.add(def);
        }
        return result;
    }
}
"""
with open(os.path.join(armor_dir, "ArmorSetRegistry.java"), "w", encoding="utf-8") as f:
    f.write(armor_set_registry_java)

# 3. ArmorSetBonusManager.java
armor_set_bonus_java = """package com.sushifishpirate.sushirpg.armor;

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

    private static final Identifier MOD_SET_HEALTH = Sushirpg.id("armor_set_health");
    private static final Identifier MOD_SET_SPEED = Sushirpg.id("armor_set_speed");
    private static final Identifier MOD_SET_ATTACK = Sushirpg.id("armor_set_attack");
    private static final Identifier MOD_SET_ARMOR = Sushirpg.id("armor_set_armor");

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
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                equipped.add(stack.getItem());
            }
        }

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
        String[] tokens = before.split("\\\\s+");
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
"""
with open(os.path.join(armor_dir, "ArmorSetBonusManager.java"), "w", encoding="utf-8") as f:
    f.write(armor_set_bonus_java)

# 4. SushirpgArmorItems.java generator
CLASSES = {
    'ASSASSIN': {'armor_type': 'Light', 'category': 'UMBRAL'},
    'WARRIOR':  {'armor_type': 'Medium', 'category': 'VANGUARD'},
    'TANK':     {'armor_type': 'Heavy', 'category': 'JUGGERNAUT'},
    'ARCHER':   {'armor_type': 'Ranged', 'category': 'RANGER'},
    'MAGE':     {'armor_type': 'Magic', 'category': 'ARCANIST'},
}

RARITIES = ['COMMON', 'UNCOMMON', 'RARE', 'EPIC', 'LEGENDARY', 'MYTHIC']
PIECES = ['helmet', 'chestplate', 'leggings', 'boots']

SETS = {
    'rogue':        ('ASSASSIN', 'COMMON'),
    'stalker':      ('ASSASSIN', 'UNCOMMON'),
    'shadow':       ('ASSASSIN', 'RARE'),
    'phantom':      ('ASSASSIN', 'EPIC'),
    'nightfall':    ('ASSASSIN', 'LEGENDARY'),
    'specter':      ('ASSASSIN', 'MYTHIC'),

    'soldier':      ('WARRIOR',  'COMMON'),
    'fighter':      ('WARRIOR',  'UNCOMMON'),
    'berserker':    ('WARRIOR',  'RARE'),
    'gladiator':    ('WARRIOR',  'EPIC'),
    'warlord':      ('WARRIOR',  'LEGENDARY'),
    'conqueror':    ('WARRIOR',  'MYTHIC'),

    'guard':        ('TANK',     'COMMON'),
    'sentinel':     ('TANK',     'UNCOMMON'),
    'guardian':     ('TANK',     'RARE'),
    'juggernaut':   ('TANK',     'EPIC'),
    'fortress':     ('TANK',     'LEGENDARY'),
    'colossus':     ('TANK',     'MYTHIC'),

    'hunter':       ('ARCHER',   'COMMON'),
    'ranger':       ('ARCHER',   'UNCOMMON'),
    'marksman':     ('ARCHER',   'RARE'),
    'sharpshooter': ('ARCHER',   'EPIC'),
    'deadeye':      ('ARCHER',   'LEGENDARY'),
    'predator':     ('ARCHER',   'MYTHIC'),

    'apprentice':   ('MAGE',     'COMMON'),
    'sorcerer':     ('MAGE',     'UNCOMMON'),
    'mystic':       ('MAGE',     'RARE'),
    'enchanter':    ('MAGE',     'EPIC'),
    'archmage':     ('MAGE',     'LEGENDARY'),
    'spellweaver':  ('MAGE',     'MYTHIC'),
}

def item_id(set_name, piece):
    return f"{set_name}_{piece}"

def const_name(set_name, piece):
    return f"{set_name.upper()}_{piece.upper()}"

item_fields = []
item_registrations = []
rarity_registrations = []
class_registrations = []
creative_tab_entries = []

slot_enum_map = {
    "helmet": "ArmorType.HELMET",
    "chestplate": "ArmorType.CHESTPLATE",
    "leggings": "ArmorType.LEGGINGS",
    "boots": "ArmorType.BOOTS"
}

for set_name, (rpg_class, rarity) in SETS.items():
    category = CLASSES[rpg_class]["category"]
    r_idx = RARITIES.index(rarity)
    
    for i, piece in enumerate(PIECES):
        cn = const_name(set_name, piece)
        iid = item_id(set_name, piece)
        slot_type = slot_enum_map[piece]
        durability = 150 + i * 30 + r_idx * 50
        
        item_fields.append(
            f'    public static final Item {cn} = register("{iid}",\n'
            f'            new ArmorItem(ArmorMaterials.IRON, {slot_type}, new Item.Properties()\n'
            f'                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("{iid}")))\n'
            f'                    .durability({durability})\n'
            f'            )\n'
            f'    );'
        )
        
        rarity_registrations.append(
            f'        RpgItemRarityRegistry.register({cn}, RpgItemRarity.{rarity}, RpgItemCategory.ARMOR);'
        )
        class_registrations.append(
            f'        ClassItemRegistry.register({cn}, ClassItemCategory.{category});'
        )
        creative_tab_entries.append(f'            output.accept({cn});')

armor_items_java = f'''package com.sushifishpirate.sushirpg.armor;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.item.*;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorItem.ArmorType;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

/**
 * All 120 RPG armor items (30 sets x 4 pieces).
 * Equippable ArmorItems locked by class and tagged by rarity.
 */
public final class SushirpgArmorItems {{

    private static final ResourceKey<CreativeModeTab> COMBAT_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("combat")
    );

{chr(10).join(item_fields)}

    private SushirpgArmorItems() {{}}

    private static Item register(String name, Item item) {{
        return Registry.register(BuiltInRegistries.ITEM, Sushirpg.id(name), item);
    }}

    public static void register() {{
{chr(10).join(class_registrations)}

{chr(10).join(rarity_registrations)}

        CreativeModeTabEvents.modifyOutputEvent(COMBAT_TAB).register(output -> {{
{chr(10).join(creative_tab_entries)}
        }});

        Sushirpg.LOGGER.info("Registered 120 RPG armor items (30 sets x 4 pieces).");
    }}
}}
'''

with open(os.path.join(armor_dir, "SushirpgArmorItems.java"), "w", encoding="utf-8") as f:
    f.write(armor_items_java)

print("Java files generated successfully.")
