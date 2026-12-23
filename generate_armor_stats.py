import json
import os

RES = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main\resources"
json_path = os.path.join(RES, "data", "sushirpg", "armor_sets.json")

with open(json_path, "r", encoding="utf-8") as f:
    armor_sets = json.load(f)

# Piece multipliers for stat distribution:
# helmet: 0.9, chestplate: 1.3, leggings: 1.1, boots: 0.7
PIECES = ["helmet", "chestplate", "leggings", "boots"]
PIECE_MULT = {
    "helmet": 0.9,
    "chestplate": 1.3,
    "leggings": 1.1,
    "boots": 0.7
}

# Rarity base budgets (average per piece)
RARITY_BUDGET = {
    "common": 3,
    "uncommon": 5,
    "rare": 8,
    "epic": 12,
    "legendary": 16,
    "mythic": 22
}

def generate_stats(cls, rarity, piece):
    base = RARITY_BUDGET[rarity] * PIECE_MULT[piece]
    # Default stats
    h = 0   # health
    d = 0   # defence
    s = 0   # strength
    cd = 0  # critDamage
    cc = 0  # critChance
    ev = 0  # evasion
    it = 0  # intelligence
    ms = 0  # movementSpeed

    if cls == "assassin":
        # Primary: evasion, critDamage, critChance, movementSpeed; light health/def
        d = max(1, round(base * 0.15))
        ev = max(1, round(base * 0.35))
        cd = max(1, round(base * 0.30))
        if piece in ["boots", "leggings"]:
            ms = max(1, round(base * 0.20))
        else:
            cc = max(1, round(base * 0.20))

    elif cls == "warrior":
        # Primary: strength, health, defence, critDamage
        s = max(1, round(base * 0.40))
        h = max(2, round(base * 0.35))
        d = max(1, round(base * 0.25))
        if rarity in ["epic", "legendary", "mythic"]:
            cd = max(2, round(base * 0.20))

    elif cls == "tank":
        # Primary: health, defence; high durability & absorption
        h = max(3, round(base * 0.60))
        d = max(2, round(base * 0.45))
        if rarity in ["legendary", "mythic"]:
            s = max(1, round(base * 0.15))

    elif cls == "archer":
        # Primary: critChance, critDamage, movementSpeed, evasion
        d = max(1, round(base * 0.18))
        cc = max(1, round(base * 0.35))
        cd = max(1, round(base * 0.30))
        if piece in ["boots", "leggings"]:
            ms = max(1, round(base * 0.22))
        else:
            ev = max(1, round(base * 0.20))

    elif cls == "mage":
        # Primary: intelligence, health/mana pool, defence
        it = max(2, round(base * 0.55))
        h = max(1, round(base * 0.25))
        d = max(1, round(base * 0.20))
        if rarity in ["epic", "legendary", "mythic"]:
            cd = max(2, round(base * 0.20))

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
    piece_stats = {}
    for p in PIECES:
        piece_stats[p] = generate_stats(cls, rarity, p)
    set_data["stats"] = piece_stats

with open(json_path, "w", encoding="utf-8") as f:
    json.dump(armor_sets, f, indent=2)

print("Added balanced stats for all 30 sets and 120 pieces to armor_sets.json.")
