import json
import os
import struct
import zlib

BASE = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main"
JAVA_PKG = os.path.join(BASE, "java", "com", "sushifishpirate", "sushirpg")
weapon_dir = os.path.join(JAVA_PKG, "weapon")
os.makedirs(weapon_dir, exist_ok=True)
RES = os.path.join(BASE, "resources")

WEAPONS_DATA = [
    # ── Assassin ──
    ('rusted_knife', 'Rusted Knife', 'Assassin', 'DAGGER', 'COMMON', 3.0, -1.0, 120,
     {'evasion': 2, 'movement_speed': 1, 'crit_damage': 1},
     ['A jagged, pitted blade that still bites deep', 'in the shadows of backstreets.']),
    ('iron_dagger', 'Iron Dagger', 'Assassin', 'DAGGER', 'COMMON', 3.5, -1.0, 180,
     {'evasion': 3, 'movement_speed': 1, 'crit_damage': 2},
     ['Reliable cold iron shaped for swift thrusts', 'and silent takedowns.']),
    ('steel_shiv', 'Steel Shiv', 'Assassin', 'DAGGER', 'UNCOMMON', 4.0, -0.9, 260,
     {'evasion': 4, 'movement_speed': 2, 'crit_chance': 2, 'crit_damage': 2},
     ['Lightweight carbon steel honed to slip past', 'enemy armor seams effortlessly.']),
    ('bone_knife', 'Bone Knife', 'Assassin', 'DAGGER', 'UNCOMMON', 4.5, -0.8, 320,
     {'evasion': 5, 'movement_speed': 2, 'crit_chance': 3, 'crit_damage': 3},
     ['Carved from predatory beast bone, light as a feather', 'and thirsty for crimson.']),
    ('twin_daggers', 'Twin Daggers', 'Assassin', 'DAGGER', 'RARE', 5.0, -0.7, 450,
     {'evasion': 7, 'movement_speed': 3, 'crit_chance': 4, 'crit_damage': 5},
     ['A matched pair of balanced blades allowing a flurry', 'of lightning-fast strikes.']),
    ('serrated_blade', 'Serrated Blade', 'Assassin', 'DAGGER', 'RARE', 5.5, -0.7, 550,
     {'evasion': 8, 'movement_speed': 3, 'crit_chance': 5, 'crit_damage': 6},
     ['Barbed cruel teeth tear flesh upon withdrawal,', 'leaving agonizing wounds.']),
    ('silver_stiletto', 'Silver Stiletto', 'Assassin', 'DAGGER', 'EPIC', 6.5, -0.6, 750,
     {'evasion': 10, 'movement_speed': 4, 'crit_chance': 7, 'crit_damage': 8},
     ['Quicksilver needle-point steel designed for precision', 'strikes between ribs.']),
    ('hunters_dagger', 'Hunter\'s Dagger', 'Assassin', 'DAGGER', 'EPIC', 7.0, -0.6, 900,
     {'evasion': 12, 'movement_speed': 5, 'crit_chance': 8, 'crit_damage': 10},
     ['Seasoned stalker armament that turns agile evasion', 'into lethal momentum.']),
    ('blacksteel_dagger', 'Blacksteel Dagger', 'Assassin', 'DAGGER', 'LEGENDARY', 8.5, -0.5, 1300,
     {'evasion': 15, 'movement_speed': 6, 'crit_chance': 10, 'crit_damage': 14},
     ['Forged from void-tempered ore, it swallows sound', 'and strikes with ghostlike fury.']),
    ('assassins_blade', 'Assassin\'s Blade', 'Assassin', 'DAGGER', 'MYTHIC', 10.0, -0.4, 1800,
     {'evasion': 20, 'movement_speed': 8, 'crit_chance': 15, 'crit_damage': 20},
     ['The legendary pinnacle of assassin craftsmanship,', 'dancing through foes unseen.']),

    # ── Warrior ──
    ('rusted_sword', 'Rusted Sword', 'Warrior', 'BROADSWORD', 'COMMON', 4.5, -2.4, 130,
     {'strength': 1, 'crit_damage': 2},
     ['A battered militia blade, notched from countless clashes', 'on the front lines.']),
    ('iron_broadsword', 'Iron Broadsword', 'Warrior', 'BROADSWORD', 'COMMON', 5.5, -2.4, 220,
     {'strength': 2, 'crit_damage': 3},
     ['A sturdy double-edged sword packing dependable heft', 'behind every sweeping slash.']),
    ('steel_longsword', 'Steel Longsword', 'Warrior', 'BROADSWORD', 'UNCOMMON', 6.5, -2.3, 320,
     {'strength': 3, 'crit_damage': 4},
     ['Tempered longsword offering superior reach and cleaving', 'force in skirmishes.']),
    ('heavy_cleaver', 'Heavy Cleaver', 'Warrior', 'BATTLEAXE', 'UNCOMMON', 7.5, -2.6, 380,
     {'strength': 4, 'crit_damage': 6},
     ['Massive brutal blade built to chop through wood,', 'shield, and bone alike.']),
    ('battleaxe', 'Battleaxe', 'Warrior', 'BATTLEAXE', 'RARE', 8.5, -2.7, 500,
     {'strength': 6, 'crit_damage': 8},
     ['Two-handed war axe delivering earth-shattering strikes', 'that shatter guard stances.']),
    ('greatsword', 'Greatsword', 'Warrior', 'BROADSWORD', 'RARE', 9.5, -2.5, 620,
     {'strength': 7, 'crit_damage': 9},
     ['Colossal war sword that demands all your might,', 'mowing down enemy ranks.']),
    ('steel_greatsword', 'Steel Greatsword', 'Warrior', 'BROADSWORD', 'EPIC', 11.0, -2.4, 850,
     {'strength': 10, 'crit_damage': 12},
     ['Expertly counterbalanced titan steel, carving', 'wide arcs of devastation.']),
    ('warblade', 'Warblade', 'Warrior', 'BROADSWORD', 'EPIC', 12.0, -2.3, 1050,
     {'strength': 12, 'crit_damage': 14},
     ['A veteran champion\'s sword drenched in battle fury,', 'growing deadlier each swing.']),
    ('heavy_executioner', 'Heavy Executioner', 'Warrior', 'BATTLEAXE', 'LEGENDARY', 14.5, -2.6, 1400,
     {'strength': 16, 'crit_damage': 18},
     ['Grim wide-headed executioner plate that splits', 'fortified monstrosities in two.']),
    ('royal_greatsword', 'Royal Greatsword', 'Warrior', 'BROADSWORD', 'MYTHIC', 17.0, -2.2, 2000,
     {'strength': 22, 'crit_damage': 25},
     ['Sovereign war relic that pulverizes battlefields,', 'the ultimate instrument of carnage.']),

    # ── Tank ──
    ('wooden_club', 'Wooden Club', 'Tank', 'MACE', 'COMMON', 3.5, -2.8, 150,
     {'defence': 2, 'health': 2},
     ['A dense knotty club meant for breaking charges', 'and holding the perimeter.']),
    ('iron_mace', 'Iron Mace', 'Tank', 'MACE', 'COMMON', 4.5, -2.8, 250,
     {'defence': 3, 'health': 3},
     ['Flanged iron head delivering blunt concussive blows', 'through heavy armor.']),
    ('heavy_club', 'Heavy Club', 'Tank', 'MACE', 'UNCOMMON', 5.0, -2.9, 350,
     {'defence': 4, 'health': 5},
     ['Weighted reinforced log banded in iron, standing', 'as an immovable defensive pivot.']),
    ('steel_mace', 'Steel Mace', 'Tank', 'MACE', 'UNCOMMON', 6.0, -2.8, 420,
     {'defence': 6, 'health': 6},
     ['Hardened steel weapon built for garrison defenders', 'who hold the breach.']),
    ('spiked_mace', 'Spiked Mace', 'Tank', 'MACE', 'RARE', 7.0, -2.8, 600,
     {'defence': 8, 'health': 8},
     ['Brutal studs punch through plate armor, rattling', 'attackers to their core.']),
    ('iron_hammer', 'Iron Hammer', 'Tank', 'WARHAMMER', 'RARE', 7.5, -3.0, 700,
     {'defence': 10, 'health': 10},
     ['Massive forged hammer head that dents stone gates', 'and stops beastly charges.']),
    ('heavy_warhammer', 'Heavy Warhammer', 'Tank', 'WARHAMMER', 'EPIC', 8.5, -3.0, 950,
     {'defence': 13, 'health': 14},
     ['An imposing slab of fortified steel converting sheer', 'inertia into an impenetrable wall.']),
    ('reinforced_hammer', 'Reinforced Hammer', 'Tank', 'WARHAMMER', 'EPIC', 9.5, -2.9, 1150,
     {'defence': 16, 'health': 18},
     ['Double-banded masterwork warhammer capable of anchoring', 'an entire frontline.']),
    ('steel_maul', 'Steel Maul', 'Tank', 'WARHAMMER', 'LEGENDARY', 11.5, -3.0, 1600,
     {'defence': 22, 'health': 24},
     ['Crushing siege maul that shrugs off blows while', 'crumpling anything beneath it.']),
    ('royal_warhammer', 'Royal Warhammer', 'Tank', 'WARHAMMER', 'MYTHIC', 13.5, -2.8, 2200,
     {'defence': 30, 'health': 32},
     ['Grand imperial bulwark weapon that turns the wielder', 'into an indestructible walking castle.']),

    # ── Archer ──
    ('old_shortbow', 'Old Shortbow', 'Archer', 'SHORTBOW', 'COMMON', 3.0, -2.0, 140,
     {'crit_chance': 2, 'crit_damage': 4},
     ['Weathered string and bent yew wood that still', 'sends arrows true across meadows.']),
    ('hunting_bow', 'Hunting Bow', 'Archer', 'SHORTBOW', 'COMMON', 3.5, -2.0, 220,
     {'crit_chance': 3, 'crit_damage': 6},
     ['Nimble recurve bow favored by frontier scouts', 'tracking dangerous game.']),
    ('reinforced_bow', 'Reinforced Bow', 'Archer', 'LONGBOW', 'UNCOMMON', 4.5, -2.2, 320,
     {'crit_chance': 4, 'crit_damage': 8},
     ['Banded with treated sinew for heavier draw weight', 'and deeper arrow penetration.']),
    ('oak_longbow', 'Oak Longbow', 'Archer', 'LONGBOW', 'UNCOMMON', 5.0, -2.3, 400,
     {'crit_chance': 5, 'crit_damage': 10},
     ['Traditional archer\'s tall stave delivering lethal', 'punishment over extreme distances.']),
    ('composite_bow', 'Composite Bow', 'Archer', 'SHORTBOW', 'RARE', 6.0, -2.1, 550,
     {'crit_chance': 7, 'crit_damage': 14},
     ['Layered horn, wood, and sinew snapping with thunderous', 'velocity and devastating force.']),
    ('hunters_longbow', 'Hunter\'s Longbow', 'Archer', 'LONGBOW', 'RARE', 6.5, -2.3, 680,
     {'crit_chance': 8, 'crit_damage': 16},
     ['Apex woodsman armament engineered to pin down', 'and execute behemoths at range.']),
    ('recurve_bow', 'Recurve Bow', 'Archer', 'SHORTBOW', 'EPIC', 7.5, -2.0, 900,
     {'crit_chance': 11, 'crit_damage': 20},
     ['Masterfully arched limbs storing immense kinetic tension', 'for armor-piercing volleys.']),
    ('steel_crossbow', 'Steel Crossbow', 'Archer', 'LONGBOW', 'EPIC', 9.0, -2.5, 1100,
     {'crit_chance': 13, 'crit_damage': 24},
     ['Mechanized steel prod releasing bolts with siege-engine', 'impact and bone-crushing burst.']),
    ('war_longbow', 'War Longbow', 'Archer', 'LONGBOW', 'LEGENDARY', 10.5, -2.2, 1500,
     {'crit_chance': 17, 'crit_damage': 30},
     ['Legendary military bow whose whistling arrows blot out', 'the sun and shatter shield walls.']),
    ('royal_longbow', 'Royal Longbow', 'Archer', 'LONGBOW', 'MYTHIC', 13.0, -2.0, 2000,
     {'crit_chance': 22, 'crit_damage': 40},
     ['Gilded celestial bow whose pinpoint burst damage vaporizes', 'distant targets in an eye blink.']),

    # ── Mage ──
    ('wooden_wand', 'Wooden Wand', 'Mage', 'WAND', 'COMMON', 3.0, -2.0, 140,
     {'intelligence': 3, 'health': 1},
     ['A carved willow rod that faintly hums with dormant', 'primordial arcana.']),
    ('oak_wand', 'Oak Wand', 'Mage', 'WAND', 'COMMON', 3.5, -2.0, 200,
     {'intelligence': 5, 'health': 2},
     ['Sturdy core oak channeling elementary spells with', 'consistent, steady precision.']),
    ('apprentice_staff', 'Apprentice Staff', 'Mage', 'STAFF', 'UNCOMMON', 4.0, -2.2, 300,
     {'intelligence': 8, 'health': 3},
     ['Standard scholarly staff gifted to initiates learning', 'the arts of warding and mending.']),
    ('crystal_wand', 'Crystal Wand', 'Mage', 'WAND', 'UNCOMMON', 4.5, -1.9, 380,
     {'intelligence': 11, 'health': 4},
     ['Topped with a faceted quartz that amplifies magical', 'radiance and spell potency.']),
    ('birch_staff', 'Birch Staff', 'Mage', 'STAFF', 'RARE', 5.5, -2.2, 520,
     {'intelligence': 15, 'health': 6},
     ['Clean enchanted pale wood that purifies arcane backlash', 'and nurtures restorative energy.']),
    ('enchanted_staff', 'Enchanted Staff', 'Mage', 'STAFF', 'RARE', 6.0, -2.1, 650,
     {'intelligence': 19, 'health': 7},
     ['Pulsing with radiant glyphs that supercharge elemental', 'damage and allied warding.']),
    ('runic_staff', 'Runic Staff', 'Mage', 'STAFF', 'EPIC', 7.5, -2.0, 900,
     {'intelligence': 25, 'health': 10},
     ['Etched in ancient celestial runes that draw deep power', 'from ambient ley lines.']),
    ('crystal_staff', 'Crystal Staff', 'Mage', 'STAFF', 'EPIC', 8.5, -1.9, 1100,
     {'intelligence': 30, 'health': 12},
     ['A colossal resonating geode casting incandescent waves', 'of cataclysmic spellfire.']),
    ('elder_staff', 'Elder Staff', 'Mage', 'STAFF', 'LEGENDARY', 10.0, -1.8, 1500,
     {'intelligence': 40, 'health': 16},
     ['Grown from world tree roots, commanding absolute dominion', 'over life, death, and ether.']),
    ('arcane_staff', 'Arcane Staff', 'Mage', 'STAFF', 'MYTHIC', 12.5, -1.6, 2100,
     {'intelligence': 55, 'health': 22},
     ['Pure condensed cosmic starlight, reality itself ripples', 'at the archmage\'s command.'])
]

# 1. Generate weapons.json in data/sushirpg/
weapons_json = {}
for iid, name, cls, cat, rarity, dmg, spd, dur, stats, lore in WEAPONS_DATA:
    weapons_json[iid] = {
        "display_name": name,
        "class": cls.lower(),
        "category": cat,
        "rarity": rarity.lower(),
        "damage": dmg,
        "speed": spd,
        "durability": dur,
        "stats": stats,
        "lore_lines": lore
    }

os.makedirs(os.path.join(RES, "data", "sushirpg"), exist_ok=True)
with open(os.path.join(RES, "data", "sushirpg", "weapons.json"), "w", encoding="utf-8") as f:
    json.dump(weapons_json, f, indent=2)

# 2. Update en_us.json
lang_path = os.path.join(RES, "assets", "sushirpg", "lang", "en_us.json")
with open(lang_path, "r", encoding="utf-8") as f:
    lang = json.load(f)

for iid, name, cls, cat, rarity, dmg, spd, dur, stats, lore in WEAPONS_DATA:
    lang[f"item.sushirpg.{iid}"] = name

with open(lang_path, "w", encoding="utf-8") as f:
    json.dump(lang, f, indent=2)

# 3. Generate item JSON and model JSON for each weapon
items_dir = os.path.join(RES, "assets", "sushirpg", "items")
models_dir = os.path.join(RES, "assets", "sushirpg", "models", "item")
os.makedirs(items_dir, exist_ok=True)
os.makedirs(models_dir, exist_ok=True)

for iid, name, cls, cat, rarity, dmg, spd, dur, stats, lore in WEAPONS_DATA:
    item_def = {
        "model": {
            "type": "minecraft:model",
            "model": f"sushirpg:item/{iid}"
        }
    }
    with open(os.path.join(items_dir, f"{iid}.json"), "w", encoding="utf-8") as f:
        json.dump(item_def, f, indent=2)

    model_def = {
        "parent": "minecraft:item/handheld",
        "textures": {
            "layer0": f"sushirpg:item/{iid}"
        }
    }
    with open(os.path.join(models_dir, f"{iid}.json"), "w", encoding="utf-8") as f:
        json.dump(model_def, f, indent=2)

# 4. Generate 16x16 pixel textures
tex_dir = os.path.join(RES, "assets", "sushirpg", "textures", "item")
os.makedirs(tex_dir, exist_ok=True)

def make_png(r, g, b, a=255):
    width, height = 16, 16
    raw_data = bytearray()
    for y in range(height):
        raw_data.append(0)
        for x in range(width):
            if x == 0 or x == 15 or y == 0 or y == 15:
                raw_data.extend([int(r*0.6), int(g*0.6), int(b*0.6), a])
            else:
                raw_data.extend([r, g, b, a])
    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag + data) & 0xffffffff)
    png = b'\x89PNG\r\n\x1a\n'
    png += chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(bytes(raw_data)))
    png += chunk(b'IEND', b'')
    return png

CLASS_COLORS = {
    'Assassin': (60, 180, 160),
    'Warrior': (200, 70, 50),
    'Tank': (80, 130, 180),
    'Archer': (100, 170, 70),
    'Mage': (160, 70, 210)
}

for iid, name, cls, cat, rarity, dmg, spd, dur, stats, lore in WEAPONS_DATA:
    tex_path = os.path.join(tex_dir, f"{iid}.png")
    if not os.path.exists(tex_path):
        c = CLASS_COLORS[cls]
        with open(tex_path, "wb") as f:
            f.write(make_png(*c))

print("JSONs, models, lang, and textures created for all 50 weapons.")
