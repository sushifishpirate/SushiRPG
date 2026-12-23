import json
import os

BASE = r"c:\Users\emmai\IdeaProjects\SushiRPG\src\main"
JAVA_PKG = os.path.join(BASE, "java", "com", "sushifishpirate", "sushirpg")
weapon_dir = os.path.join(JAVA_PKG, "weapon")
RES = os.path.join(BASE, "resources")

with open(os.path.join(RES, "data", "sushirpg", "weapons.json"), "r", encoding="utf-8") as f:
    weapons = json.load(f)

# Map rarity to ToolMaterial
TOOL_MATERIALS = {
    'common': 'ToolMaterial.WOOD',
    'uncommon': 'ToolMaterial.IRON',
    'rare': 'ToolMaterial.DIAMOND',
    'epic': 'ToolMaterial.DIAMOND',
    'legendary': 'ToolMaterial.NETHERITE',
    'mythic': 'ToolMaterial.NETHERITE'
}

fields = []
class_regs = []
rarity_regs = []
creative_entries = []

for iid, data in weapons.items():
    const_name = iid.upper()
    cat = data["category"]
    rarity = data["rarity"].upper()
    cls = data["class"]
    dmg = data["damage"]
    spd = data["speed"]
    mat = TOOL_MATERIALS[data["rarity"]]

    # Item instantiation:
    # bows use BowItem, crossbows use CrossbowItem, melee/staff use Item with .sword(mat, dmg, spd)
    if cat == "SHORTBOW" or (cat == "LONGBOW" and "crossbow" not in iid):
        instantiation = f'new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("{iid}"))).durability({data["durability"]}))'
    elif "crossbow" in iid:
        instantiation = f'new CrossbowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("{iid}"))).durability({data["durability"]}))'
    else:
        instantiation = f'new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("{iid}"))).sword({mat}, {dmg}f, {spd}f))'

    fields.append(f'    public static final Item {const_name} = register("{iid}", {instantiation});')
    class_regs.append(f'        ClassItemRegistry.register({const_name}, ClassItemCategory.{cat});')
    rarity_regs.append(f'        RpgItemRarityRegistry.register({const_name}, RpgItemRarity.{rarity}, RpgItemCategory.WEAPON);')
    creative_entries.append(f'            output.accept({const_name});')

java_code = f'''package com.sushifishpirate.sushirpg.weapon;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.item.*;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * All 50 RPG class weapons (10 per class x 5 classes).
 * Properly balanced with class restrictions, rarity tagging, and stats.
 */
public final class SushirpgWeapons {{

    private static final ResourceKey<CreativeModeTab> COMBAT_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("combat")
    );

{chr(10).join(fields)}

    private SushirpgWeapons() {{}}

    private static Item register(String name, Item item) {{
        return Registry.register(BuiltInRegistries.ITEM, Sushirpg.id(name), item);
    }}

    public static void register() {{
{chr(10).join(class_regs)}

{chr(10).join(rarity_regs)}

        CreativeModeTabEvents.modifyOutputEvent(COMBAT_TAB).register(output -> {{
{chr(10).join(creative_entries)}
        }});

        Sushirpg.LOGGER.info("Registered 50 RPG weapons (10 per class).");
    }}
}}
'''

with open(os.path.join(weapon_dir, "SushirpgWeapons.java"), "w", encoding="utf-8") as f:
    f.write(java_code)

print("Generated SushirpgWeapons.java successfully!")
