import os

BASE = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main"
JAVA_PKG = os.path.join(BASE, "java", "com", "sushifishpirate", "sushirpg")
armor_dir = os.path.join(JAVA_PKG, "armor")

CLASSES = {
    'ASSASSIN': {'armor_type': 'Light', 'category': 'UMBRAL'},
    'WARRIOR':  {'armor_type': 'Medium', 'category': 'VANGUARD'},
    'TANK':     {'armor_type': 'Heavy', 'category': 'JUGGERNAUT'},
    'ARCHER':   {'armor_type': 'Ranged', 'category': 'RANGER'},
    'MAGE':     {'armor_type': 'Magic', 'category': 'ARCANIST'},
}

RARITIES = ['COMMON', 'UNCOMMON', 'RARE', 'EPIC', 'LEGENDARY', 'MYTHIC']
PIECES = ['helmet', 'chestplate', 'leggings', 'boots']

RARITY_MATERIAL = {
    'COMMON': 'ArmorMaterials.LEATHER',
    'UNCOMMON': 'ArmorMaterials.COPPER',
    'RARE': 'ArmorMaterials.IRON',
    'EPIC': 'ArmorMaterials.DIAMOND',
    'LEGENDARY': 'ArmorMaterials.NETHERITE',
    'MYTHIC': 'ArmorMaterials.NETHERITE',
}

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
rarity_registrations = []
class_registrations = []
creative_tab_entries = []

slot_enum_map = {
    'helmet': 'ArmorType.HELMET',
    'chestplate': 'ArmorType.CHESTPLATE',
    'leggings': 'ArmorType.LEGGINGS',
    'boots': 'ArmorType.BOOTS'
}

for set_name, (rpg_class, rarity) in SETS.items():
    category = CLASSES[rpg_class]['category']
    mat = RARITY_MATERIAL[rarity]
    
    for i, piece in enumerate(PIECES):
        cn = const_name(set_name, piece)
        iid = item_id(set_name, piece)
        slot_type = slot_enum_map[piece]
        
        item_fields.append(
            f'    public static final Item {cn} = register("{iid}",\n'
            f'            new Item(new Item.Properties()\n'
            f'                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("{iid}")))\n'
            f'                    .humanoidArmor({mat}, {slot_type})\n'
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
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;

/**
 * All 120 RPG armor items (30 sets x 4 pieces).
 * Equippable humanoid armor locked by class and tagged by rarity.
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

with open(os.path.join(armor_dir, 'SushirpgArmorItems.java'), 'w', encoding='utf-8') as f:
    f.write(armor_items_java)

print("Generated SushirpgArmorItems.java successfully!")
