import json
import os

RES = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main\resources"
json_path = os.path.join(RES, "data", "sushirpg", "armor_sets.json")

with open(json_path, "r", encoding="utf-8") as f:
    armor_sets = json.load(f)

# 2-line lore mapping for all 30 sets
SET_LORE_2LINES = {
    # Assassin
    "rogue": ["Worn by cutpurses and vagabonds", "who strike from the dark alleys."],
    "stalker": ["Fitted leather enchanted to silence", "footfalls across damp cobblestone."],
    "shadow": ["Woven with threads of twilight,", "vanishing into the abyss."],
    "phantom": ["Spectral shrouds that phase through", "the physical plane."],
    "nightfall": ["Forged during the longest eclipse,", "drinking in all ambient light."],
    "specter": ["An ethereal second skin walking", "the boundary between life and death."],

    # Warrior
    "soldier": ["Standard-issue frontline steel,", "dented but resolute."],
    "fighter": ["Reinforced sparring plate seasoned", "in countless gladiator pits."],
    "berserker": ["Infused with primal fury,", "thirsting for the heat of battle."],
    "gladiator": ["Gilded arena armor worn by", "champions who never yield."],
    "warlord": ["Heavy regalia that commands armies", "and breaks siege lines."],
    "conqueror": ["Indomitable royal plating that has", "crushed empires underfoot."],

    # Tank
    "guard": ["Solid garrison armor built to hold", "ramparts against the tide."],
    "sentinel": ["Towering bulwark plate standing", "vigilant against impending doom."],
    "guardian": ["Blessed bastion armor protecting", "allies with an unwavering resolve."],
    "juggernaut": ["Unstoppable reinforced ironclad", "defense that shrugs off siege engines."],
    "fortress": ["Immovable stone-hard alloy", "transforming the wearer into a redoubt."],
    "colossus": ["Ancient monolith plate said to", "withstand the collapse of mountains."],

    # Archer
    "hunter": ["Light woodland garb tailored for", "tracking prey through thick canopies."],
    "ranger": ["Supple leather treated to endure", "harsh wilderness and sudden ambushes."],
    "marksman": ["Tailored composite gear granting", "pinpoint precision under pressure."],
    "sharpshooter": ["Fine-woven sniper mail designed for", "lethal strikes across vast horizons."],
    "deadeye": ["Whispering silken armor that never", "misses its fated target."],
    "predator": ["Apex beast scales attuned to the", "heartbeat of every living creature."],

    # Mage
    "apprentice": ["Simple linen robes imbued with faint", "traces of initial incantations."],
    "sorcerer": ["Inscribed with arcane sigils channeling", "raw elemental forces."],
    "mystic": ["Deep azure fabrics resonating with", "the cosmic hum of ley lines."],
    "enchanter": ["Flowing mantle woven with celestial", "runes that accelerate spellcraft."],
    "archmage": ["Grand spellbound vestments wielding", "command over high sorcery."],
    "spellweaver": ["Tapestry of pure astral ether spinning", "reality to the caster's will."]
}

# Piece multipliers:
# helmet: 0.9, chestplate: 1.3, leggings: 1.1, boots: 0.7
PIECES = ["helmet", "chestplate", "leggings", "boots"]
PIECE_MULT = {
    "helmet": 0.9,
    "chestplate": 1.3,
    "leggings": 1.1,
    "boots": 0.7
}

# Rarity base budgets (average total points per piece)
RARITY_BUDGET = {
    "common": 3,
    "uncommon": 5,
    "rare": 8,
    "epic": 12,
    "legendary": 16,
    "mythic": 22
}

def generate_rebalanced_stats(cls, rarity, piece):
    base = RARITY_BUDGET[rarity] * PIECE_MULT[piece]
    h = 0   # health
    d = 0   # defence
    s = 0   # strength
    cd = 0  # critDamage
    cc = 0  # critChance
    ev = 0  # evasion
    it = 0  # intelligence
    ms = 0  # movementSpeed

    if cls == "assassin":
        # semi-DPS & Evasion Based Class. Fast and evades attacks and does dmg, NOT the most dmg.
        # Mixture of Evasion, Speed, balanced Strength (semi-DPS) & minor Crit, light defense.
        ev = max(1, round(base * 0.40))
        s = max(1, round(base * 0.25))
        ms = max(1, round(base * 0.20))
        d = max(1, round(base * 0.15))
        if rarity in ["rare", "epic", "legendary", "mythic"]:
            cc = max(1, round(base * 0.15))

    elif cls == "mage":
        # DPS / Healer Class; Intelligence Based because Spells = Intelligence.
        # High Intelligence, Health (survival/healer pool), Defense.
        it = max(2, round(base * 0.60))
        h = max(1, round(base * 0.25))
        d = max(1, round(base * 0.15))

    elif cls == "warrior":
        # DPS Based but takes a lot of damage as well. High Strength & high Crit, low Defense, low Evasion.
        # "Gain some, lose some": pure damage machine with lower mitigation.
        s = max(2, round(base * 0.55))
        cd = max(1, round(base * 0.30))
        h = max(1, round(base * 0.15))
        d = max(1, round(base * 0.10))

    elif cls == "archer":
        # Ranged DPS but slow atk. BURST DMG but really slow.
        # Heavy Critical Damage & Critical Chance (massive burst on hit), slight movement speed.
        cd = max(2, round(base * 0.50))
        cc = max(1, round(base * 0.35))
        s = max(1, round(base * 0.15))
        d = max(1, round(base * 0.10))
        if piece == "boots":
            ms = max(1, round(base * 0.15))

    elif cls == "tank":
        # TANK class: legit just has a fuck-ton of Defense.
        # Massive Defense & massive Health pool.
        d = max(3, round(base * 0.65))
        h = max(2, round(base * 0.45))

    return {
        "health": h,
        "defence": d,
        "strength": s,
        "crit_damage": cd,
        "crit_chance": cc,
        "evasion": ev,
        "intelligence": it,
        "movement_speed": ms
    }

for set_id, set_data in armor_sets.items():
    cls = set_data["class"]
    rarity = set_data["rarity"]

    # 1. Update 2-line lore
    if set_id in SET_LORE_2LINES:
        set_data["lore_lines"] = SET_LORE_2LINES[set_id]
        set_data["lore"] = " ".join(SET_LORE_2LINES[set_id])

    # 2. Update rebalanced stats
    piece_stats = {}
    for p in PIECES:
        piece_stats[p] = generate_rebalanced_stats(cls, rarity, p)
    set_data["stats"] = piece_stats

with open(json_path, "w", encoding="utf-8") as f:
    json.dump(armor_sets, f, indent=2)

print("Updated armor_sets.json with 2-line lore and newly rebalanced stats.")
