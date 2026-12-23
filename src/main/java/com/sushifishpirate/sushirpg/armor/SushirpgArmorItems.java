package com.sushifishpirate.sushirpg.armor;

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
public final class SushirpgArmorItems {

    private static final ResourceKey<CreativeModeTab> COMBAT_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("combat")
    );

    public static final Item ROGUE_HELMET = register("rogue_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rogue_helmet")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET)
            )
    );
    public static final Item ROGUE_CHESTPLATE = register("rogue_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rogue_chestplate")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item ROGUE_LEGGINGS = register("rogue_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rogue_leggings")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.LEGGINGS)
            )
    );
    public static final Item ROGUE_BOOTS = register("rogue_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rogue_boots")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS)
            )
    );
    public static final Item STALKER_HELMET = register("stalker_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("stalker_helmet")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.HELMET)
            )
    );
    public static final Item STALKER_CHESTPLATE = register("stalker_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("stalker_chestplate")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item STALKER_LEGGINGS = register("stalker_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("stalker_leggings")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.LEGGINGS)
            )
    );
    public static final Item STALKER_BOOTS = register("stalker_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("stalker_boots")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.BOOTS)
            )
    );
    public static final Item SHADOW_HELMET = register("shadow_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("shadow_helmet")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET)
            )
    );
    public static final Item SHADOW_CHESTPLATE = register("shadow_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("shadow_chestplate")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SHADOW_LEGGINGS = register("shadow_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("shadow_leggings")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.LEGGINGS)
            )
    );
    public static final Item SHADOW_BOOTS = register("shadow_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("shadow_boots")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS)
            )
    );
    public static final Item PHANTOM_HELMET = register("phantom_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("phantom_helmet")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET)
            )
    );
    public static final Item PHANTOM_CHESTPLATE = register("phantom_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("phantom_chestplate")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE)
            )
    );
    public static final Item PHANTOM_LEGGINGS = register("phantom_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("phantom_leggings")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.LEGGINGS)
            )
    );
    public static final Item PHANTOM_BOOTS = register("phantom_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("phantom_boots")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.BOOTS)
            )
    );
    public static final Item NIGHTFALL_HELMET = register("nightfall_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("nightfall_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item NIGHTFALL_CHESTPLATE = register("nightfall_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("nightfall_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item NIGHTFALL_LEGGINGS = register("nightfall_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("nightfall_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item NIGHTFALL_BOOTS = register("nightfall_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("nightfall_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item SPECTER_HELMET = register("specter_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("specter_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item SPECTER_CHESTPLATE = register("specter_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("specter_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SPECTER_LEGGINGS = register("specter_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("specter_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item SPECTER_BOOTS = register("specter_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("specter_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item SOLDIER_HELMET = register("soldier_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("soldier_helmet")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET)
            )
    );
    public static final Item SOLDIER_CHESTPLATE = register("soldier_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("soldier_chestplate")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SOLDIER_LEGGINGS = register("soldier_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("soldier_leggings")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.LEGGINGS)
            )
    );
    public static final Item SOLDIER_BOOTS = register("soldier_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("soldier_boots")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS)
            )
    );
    public static final Item FIGHTER_HELMET = register("fighter_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fighter_helmet")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.HELMET)
            )
    );
    public static final Item FIGHTER_CHESTPLATE = register("fighter_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fighter_chestplate")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item FIGHTER_LEGGINGS = register("fighter_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fighter_leggings")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.LEGGINGS)
            )
    );
    public static final Item FIGHTER_BOOTS = register("fighter_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fighter_boots")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.BOOTS)
            )
    );
    public static final Item BERSERKER_HELMET = register("berserker_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("berserker_helmet")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET)
            )
    );
    public static final Item BERSERKER_CHESTPLATE = register("berserker_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("berserker_chestplate")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.CHESTPLATE)
            )
    );
    public static final Item BERSERKER_LEGGINGS = register("berserker_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("berserker_leggings")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.LEGGINGS)
            )
    );
    public static final Item BERSERKER_BOOTS = register("berserker_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("berserker_boots")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS)
            )
    );
    public static final Item GLADIATOR_HELMET = register("gladiator_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("gladiator_helmet")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET)
            )
    );
    public static final Item GLADIATOR_CHESTPLATE = register("gladiator_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("gladiator_chestplate")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE)
            )
    );
    public static final Item GLADIATOR_LEGGINGS = register("gladiator_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("gladiator_leggings")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.LEGGINGS)
            )
    );
    public static final Item GLADIATOR_BOOTS = register("gladiator_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("gladiator_boots")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.BOOTS)
            )
    );
    public static final Item WARLORD_HELMET = register("warlord_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("warlord_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item WARLORD_CHESTPLATE = register("warlord_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("warlord_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item WARLORD_LEGGINGS = register("warlord_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("warlord_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item WARLORD_BOOTS = register("warlord_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("warlord_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item CONQUEROR_HELMET = register("conqueror_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("conqueror_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item CONQUEROR_CHESTPLATE = register("conqueror_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("conqueror_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item CONQUEROR_LEGGINGS = register("conqueror_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("conqueror_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item CONQUEROR_BOOTS = register("conqueror_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("conqueror_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item GUARD_HELMET = register("guard_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guard_helmet")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET)
            )
    );
    public static final Item GUARD_CHESTPLATE = register("guard_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guard_chestplate")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item GUARD_LEGGINGS = register("guard_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guard_leggings")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.LEGGINGS)
            )
    );
    public static final Item GUARD_BOOTS = register("guard_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guard_boots")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS)
            )
    );
    public static final Item SENTINEL_HELMET = register("sentinel_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sentinel_helmet")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.HELMET)
            )
    );
    public static final Item SENTINEL_CHESTPLATE = register("sentinel_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sentinel_chestplate")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SENTINEL_LEGGINGS = register("sentinel_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sentinel_leggings")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.LEGGINGS)
            )
    );
    public static final Item SENTINEL_BOOTS = register("sentinel_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sentinel_boots")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.BOOTS)
            )
    );
    public static final Item GUARDIAN_HELMET = register("guardian_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guardian_helmet")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET)
            )
    );
    public static final Item GUARDIAN_CHESTPLATE = register("guardian_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guardian_chestplate")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.CHESTPLATE)
            )
    );
    public static final Item GUARDIAN_LEGGINGS = register("guardian_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guardian_leggings")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.LEGGINGS)
            )
    );
    public static final Item GUARDIAN_BOOTS = register("guardian_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("guardian_boots")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS)
            )
    );
    public static final Item JUGGERNAUT_HELMET = register("juggernaut_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("juggernaut_helmet")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET)
            )
    );
    public static final Item JUGGERNAUT_CHESTPLATE = register("juggernaut_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("juggernaut_chestplate")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE)
            )
    );
    public static final Item JUGGERNAUT_LEGGINGS = register("juggernaut_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("juggernaut_leggings")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.LEGGINGS)
            )
    );
    public static final Item JUGGERNAUT_BOOTS = register("juggernaut_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("juggernaut_boots")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.BOOTS)
            )
    );
    public static final Item FORTRESS_HELMET = register("fortress_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fortress_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item FORTRESS_CHESTPLATE = register("fortress_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fortress_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item FORTRESS_LEGGINGS = register("fortress_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fortress_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item FORTRESS_BOOTS = register("fortress_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("fortress_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item COLOSSUS_HELMET = register("colossus_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("colossus_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item COLOSSUS_CHESTPLATE = register("colossus_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("colossus_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item COLOSSUS_LEGGINGS = register("colossus_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("colossus_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item COLOSSUS_BOOTS = register("colossus_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("colossus_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item HUNTER_HELMET = register("hunter_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunter_helmet")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET)
            )
    );
    public static final Item HUNTER_CHESTPLATE = register("hunter_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunter_chestplate")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item HUNTER_LEGGINGS = register("hunter_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunter_leggings")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.LEGGINGS)
            )
    );
    public static final Item HUNTER_BOOTS = register("hunter_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunter_boots")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS)
            )
    );
    public static final Item RANGER_HELMET = register("ranger_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("ranger_helmet")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.HELMET)
            )
    );
    public static final Item RANGER_CHESTPLATE = register("ranger_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("ranger_chestplate")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item RANGER_LEGGINGS = register("ranger_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("ranger_leggings")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.LEGGINGS)
            )
    );
    public static final Item RANGER_BOOTS = register("ranger_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("ranger_boots")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.BOOTS)
            )
    );
    public static final Item MARKSMAN_HELMET = register("marksman_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("marksman_helmet")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET)
            )
    );
    public static final Item MARKSMAN_CHESTPLATE = register("marksman_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("marksman_chestplate")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.CHESTPLATE)
            )
    );
    public static final Item MARKSMAN_LEGGINGS = register("marksman_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("marksman_leggings")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.LEGGINGS)
            )
    );
    public static final Item MARKSMAN_BOOTS = register("marksman_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("marksman_boots")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS)
            )
    );
    public static final Item SHARPSHOOTER_HELMET = register("sharpshooter_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sharpshooter_helmet")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET)
            )
    );
    public static final Item SHARPSHOOTER_CHESTPLATE = register("sharpshooter_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sharpshooter_chestplate")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SHARPSHOOTER_LEGGINGS = register("sharpshooter_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sharpshooter_leggings")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.LEGGINGS)
            )
    );
    public static final Item SHARPSHOOTER_BOOTS = register("sharpshooter_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sharpshooter_boots")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.BOOTS)
            )
    );
    public static final Item DEADEYE_HELMET = register("deadeye_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("deadeye_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item DEADEYE_CHESTPLATE = register("deadeye_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("deadeye_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item DEADEYE_LEGGINGS = register("deadeye_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("deadeye_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item DEADEYE_BOOTS = register("deadeye_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("deadeye_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item PREDATOR_HELMET = register("predator_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("predator_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item PREDATOR_CHESTPLATE = register("predator_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("predator_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item PREDATOR_LEGGINGS = register("predator_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("predator_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item PREDATOR_BOOTS = register("predator_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("predator_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item APPRENTICE_HELMET = register("apprentice_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("apprentice_helmet")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET)
            )
    );
    public static final Item APPRENTICE_CHESTPLATE = register("apprentice_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("apprentice_chestplate")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item APPRENTICE_LEGGINGS = register("apprentice_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("apprentice_leggings")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.LEGGINGS)
            )
    );
    public static final Item APPRENTICE_BOOTS = register("apprentice_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("apprentice_boots")))
                    .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS)
            )
    );
    public static final Item SORCERER_HELMET = register("sorcerer_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sorcerer_helmet")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.HELMET)
            )
    );
    public static final Item SORCERER_CHESTPLATE = register("sorcerer_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sorcerer_chestplate")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SORCERER_LEGGINGS = register("sorcerer_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sorcerer_leggings")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.LEGGINGS)
            )
    );
    public static final Item SORCERER_BOOTS = register("sorcerer_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("sorcerer_boots")))
                    .humanoidArmor(ArmorMaterials.COPPER, ArmorType.BOOTS)
            )
    );
    public static final Item MYSTIC_HELMET = register("mystic_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("mystic_helmet")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET)
            )
    );
    public static final Item MYSTIC_CHESTPLATE = register("mystic_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("mystic_chestplate")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.CHESTPLATE)
            )
    );
    public static final Item MYSTIC_LEGGINGS = register("mystic_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("mystic_leggings")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.LEGGINGS)
            )
    );
    public static final Item MYSTIC_BOOTS = register("mystic_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("mystic_boots")))
                    .humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS)
            )
    );
    public static final Item ENCHANTER_HELMET = register("enchanter_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("enchanter_helmet")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET)
            )
    );
    public static final Item ENCHANTER_CHESTPLATE = register("enchanter_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("enchanter_chestplate")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE)
            )
    );
    public static final Item ENCHANTER_LEGGINGS = register("enchanter_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("enchanter_leggings")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.LEGGINGS)
            )
    );
    public static final Item ENCHANTER_BOOTS = register("enchanter_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("enchanter_boots")))
                    .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.BOOTS)
            )
    );
    public static final Item ARCHMAGE_HELMET = register("archmage_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("archmage_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item ARCHMAGE_CHESTPLATE = register("archmage_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("archmage_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item ARCHMAGE_LEGGINGS = register("archmage_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("archmage_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item ARCHMAGE_BOOTS = register("archmage_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("archmage_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );
    public static final Item SPELLWEAVER_HELMET = register("spellweaver_helmet",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("spellweaver_helmet")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET)
            )
    );
    public static final Item SPELLWEAVER_CHESTPLATE = register("spellweaver_chestplate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("spellweaver_chestplate")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.CHESTPLATE)
            )
    );
    public static final Item SPELLWEAVER_LEGGINGS = register("spellweaver_leggings",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("spellweaver_leggings")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.LEGGINGS)
            )
    );
    public static final Item SPELLWEAVER_BOOTS = register("spellweaver_boots",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("spellweaver_boots")))
                    .humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS)
            )
    );

    private SushirpgArmorItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Sushirpg.id(name), item);
    }

    public static void register() {
        ClassItemRegistry.register(ROGUE_HELMET, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(ROGUE_CHESTPLATE, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(ROGUE_LEGGINGS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(ROGUE_BOOTS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(STALKER_HELMET, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(STALKER_CHESTPLATE, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(STALKER_LEGGINGS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(STALKER_BOOTS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SHADOW_HELMET, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SHADOW_CHESTPLATE, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SHADOW_LEGGINGS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SHADOW_BOOTS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(PHANTOM_HELMET, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(PHANTOM_CHESTPLATE, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(PHANTOM_LEGGINGS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(PHANTOM_BOOTS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(NIGHTFALL_HELMET, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(NIGHTFALL_CHESTPLATE, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(NIGHTFALL_LEGGINGS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(NIGHTFALL_BOOTS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SPECTER_HELMET, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SPECTER_CHESTPLATE, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SPECTER_LEGGINGS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SPECTER_BOOTS, ClassItemCategory.UMBRAL);
        ClassItemRegistry.register(SOLDIER_HELMET, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(SOLDIER_CHESTPLATE, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(SOLDIER_LEGGINGS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(SOLDIER_BOOTS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(FIGHTER_HELMET, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(FIGHTER_CHESTPLATE, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(FIGHTER_LEGGINGS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(FIGHTER_BOOTS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(BERSERKER_HELMET, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(BERSERKER_CHESTPLATE, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(BERSERKER_LEGGINGS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(BERSERKER_BOOTS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(GLADIATOR_HELMET, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(GLADIATOR_CHESTPLATE, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(GLADIATOR_LEGGINGS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(GLADIATOR_BOOTS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(WARLORD_HELMET, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(WARLORD_CHESTPLATE, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(WARLORD_LEGGINGS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(WARLORD_BOOTS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(CONQUEROR_HELMET, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(CONQUEROR_CHESTPLATE, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(CONQUEROR_LEGGINGS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(CONQUEROR_BOOTS, ClassItemCategory.VANGUARD);
        ClassItemRegistry.register(GUARD_HELMET, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARD_CHESTPLATE, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARD_LEGGINGS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARD_BOOTS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(SENTINEL_HELMET, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(SENTINEL_CHESTPLATE, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(SENTINEL_LEGGINGS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(SENTINEL_BOOTS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARDIAN_HELMET, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARDIAN_CHESTPLATE, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARDIAN_LEGGINGS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(GUARDIAN_BOOTS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(JUGGERNAUT_HELMET, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(JUGGERNAUT_CHESTPLATE, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(JUGGERNAUT_LEGGINGS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(JUGGERNAUT_BOOTS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(FORTRESS_HELMET, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(FORTRESS_CHESTPLATE, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(FORTRESS_LEGGINGS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(FORTRESS_BOOTS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(COLOSSUS_HELMET, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(COLOSSUS_CHESTPLATE, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(COLOSSUS_LEGGINGS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(COLOSSUS_BOOTS, ClassItemCategory.JUGGERNAUT);
        ClassItemRegistry.register(HUNTER_HELMET, ClassItemCategory.RANGER);
        ClassItemRegistry.register(HUNTER_CHESTPLATE, ClassItemCategory.RANGER);
        ClassItemRegistry.register(HUNTER_LEGGINGS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(HUNTER_BOOTS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(RANGER_HELMET, ClassItemCategory.RANGER);
        ClassItemRegistry.register(RANGER_CHESTPLATE, ClassItemCategory.RANGER);
        ClassItemRegistry.register(RANGER_LEGGINGS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(RANGER_BOOTS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(MARKSMAN_HELMET, ClassItemCategory.RANGER);
        ClassItemRegistry.register(MARKSMAN_CHESTPLATE, ClassItemCategory.RANGER);
        ClassItemRegistry.register(MARKSMAN_LEGGINGS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(MARKSMAN_BOOTS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(SHARPSHOOTER_HELMET, ClassItemCategory.RANGER);
        ClassItemRegistry.register(SHARPSHOOTER_CHESTPLATE, ClassItemCategory.RANGER);
        ClassItemRegistry.register(SHARPSHOOTER_LEGGINGS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(SHARPSHOOTER_BOOTS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(DEADEYE_HELMET, ClassItemCategory.RANGER);
        ClassItemRegistry.register(DEADEYE_CHESTPLATE, ClassItemCategory.RANGER);
        ClassItemRegistry.register(DEADEYE_LEGGINGS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(DEADEYE_BOOTS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(PREDATOR_HELMET, ClassItemCategory.RANGER);
        ClassItemRegistry.register(PREDATOR_CHESTPLATE, ClassItemCategory.RANGER);
        ClassItemRegistry.register(PREDATOR_LEGGINGS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(PREDATOR_BOOTS, ClassItemCategory.RANGER);
        ClassItemRegistry.register(APPRENTICE_HELMET, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(APPRENTICE_CHESTPLATE, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(APPRENTICE_LEGGINGS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(APPRENTICE_BOOTS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SORCERER_HELMET, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SORCERER_CHESTPLATE, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SORCERER_LEGGINGS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SORCERER_BOOTS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(MYSTIC_HELMET, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(MYSTIC_CHESTPLATE, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(MYSTIC_LEGGINGS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(MYSTIC_BOOTS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ENCHANTER_HELMET, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ENCHANTER_CHESTPLATE, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ENCHANTER_LEGGINGS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ENCHANTER_BOOTS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ARCHMAGE_HELMET, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ARCHMAGE_CHESTPLATE, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ARCHMAGE_LEGGINGS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(ARCHMAGE_BOOTS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SPELLWEAVER_HELMET, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SPELLWEAVER_CHESTPLATE, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SPELLWEAVER_LEGGINGS, ClassItemCategory.ARCANIST);
        ClassItemRegistry.register(SPELLWEAVER_BOOTS, ClassItemCategory.ARCANIST);

        RpgItemRarityRegistry.register(ROGUE_HELMET, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ROGUE_CHESTPLATE, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ROGUE_LEGGINGS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ROGUE_BOOTS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(STALKER_HELMET, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(STALKER_CHESTPLATE, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(STALKER_LEGGINGS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(STALKER_BOOTS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHADOW_HELMET, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHADOW_CHESTPLATE, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHADOW_LEGGINGS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHADOW_BOOTS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PHANTOM_HELMET, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PHANTOM_CHESTPLATE, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PHANTOM_LEGGINGS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PHANTOM_BOOTS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(NIGHTFALL_HELMET, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(NIGHTFALL_CHESTPLATE, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(NIGHTFALL_LEGGINGS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(NIGHTFALL_BOOTS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPECTER_HELMET, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPECTER_CHESTPLATE, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPECTER_LEGGINGS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPECTER_BOOTS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SOLDIER_HELMET, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SOLDIER_CHESTPLATE, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SOLDIER_LEGGINGS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SOLDIER_BOOTS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FIGHTER_HELMET, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FIGHTER_CHESTPLATE, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FIGHTER_LEGGINGS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FIGHTER_BOOTS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(BERSERKER_HELMET, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(BERSERKER_CHESTPLATE, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(BERSERKER_LEGGINGS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(BERSERKER_BOOTS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GLADIATOR_HELMET, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GLADIATOR_CHESTPLATE, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GLADIATOR_LEGGINGS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GLADIATOR_BOOTS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(WARLORD_HELMET, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(WARLORD_CHESTPLATE, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(WARLORD_LEGGINGS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(WARLORD_BOOTS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(CONQUEROR_HELMET, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(CONQUEROR_CHESTPLATE, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(CONQUEROR_LEGGINGS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(CONQUEROR_BOOTS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARD_HELMET, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARD_CHESTPLATE, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARD_LEGGINGS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARD_BOOTS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SENTINEL_HELMET, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SENTINEL_CHESTPLATE, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SENTINEL_LEGGINGS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SENTINEL_BOOTS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARDIAN_HELMET, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARDIAN_CHESTPLATE, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARDIAN_LEGGINGS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(GUARDIAN_BOOTS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(JUGGERNAUT_HELMET, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(JUGGERNAUT_CHESTPLATE, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(JUGGERNAUT_LEGGINGS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(JUGGERNAUT_BOOTS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FORTRESS_HELMET, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FORTRESS_CHESTPLATE, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FORTRESS_LEGGINGS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(FORTRESS_BOOTS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(COLOSSUS_HELMET, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(COLOSSUS_CHESTPLATE, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(COLOSSUS_LEGGINGS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(COLOSSUS_BOOTS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(HUNTER_HELMET, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(HUNTER_CHESTPLATE, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(HUNTER_LEGGINGS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(HUNTER_BOOTS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(RANGER_HELMET, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(RANGER_CHESTPLATE, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(RANGER_LEGGINGS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(RANGER_BOOTS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MARKSMAN_HELMET, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MARKSMAN_CHESTPLATE, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MARKSMAN_LEGGINGS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MARKSMAN_BOOTS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHARPSHOOTER_HELMET, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHARPSHOOTER_CHESTPLATE, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHARPSHOOTER_LEGGINGS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SHARPSHOOTER_BOOTS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(DEADEYE_HELMET, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(DEADEYE_CHESTPLATE, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(DEADEYE_LEGGINGS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(DEADEYE_BOOTS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PREDATOR_HELMET, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PREDATOR_CHESTPLATE, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PREDATOR_LEGGINGS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(PREDATOR_BOOTS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(APPRENTICE_HELMET, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(APPRENTICE_CHESTPLATE, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(APPRENTICE_LEGGINGS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(APPRENTICE_BOOTS, RpgItemRarity.COMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SORCERER_HELMET, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SORCERER_CHESTPLATE, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SORCERER_LEGGINGS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SORCERER_BOOTS, RpgItemRarity.UNCOMMON, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MYSTIC_HELMET, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MYSTIC_CHESTPLATE, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MYSTIC_LEGGINGS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(MYSTIC_BOOTS, RpgItemRarity.RARE, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ENCHANTER_HELMET, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ENCHANTER_CHESTPLATE, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ENCHANTER_LEGGINGS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ENCHANTER_BOOTS, RpgItemRarity.EPIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ARCHMAGE_HELMET, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ARCHMAGE_CHESTPLATE, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ARCHMAGE_LEGGINGS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(ARCHMAGE_BOOTS, RpgItemRarity.LEGENDARY, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPELLWEAVER_HELMET, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPELLWEAVER_CHESTPLATE, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPELLWEAVER_LEGGINGS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);
        RpgItemRarityRegistry.register(SPELLWEAVER_BOOTS, RpgItemRarity.MYTHIC, RpgItemCategory.ARMOR);

        CreativeModeTabEvents.modifyOutputEvent(COMBAT_TAB).register(output -> {
            output.accept(ROGUE_HELMET);
            output.accept(ROGUE_CHESTPLATE);
            output.accept(ROGUE_LEGGINGS);
            output.accept(ROGUE_BOOTS);
            output.accept(STALKER_HELMET);
            output.accept(STALKER_CHESTPLATE);
            output.accept(STALKER_LEGGINGS);
            output.accept(STALKER_BOOTS);
            output.accept(SHADOW_HELMET);
            output.accept(SHADOW_CHESTPLATE);
            output.accept(SHADOW_LEGGINGS);
            output.accept(SHADOW_BOOTS);
            output.accept(PHANTOM_HELMET);
            output.accept(PHANTOM_CHESTPLATE);
            output.accept(PHANTOM_LEGGINGS);
            output.accept(PHANTOM_BOOTS);
            output.accept(NIGHTFALL_HELMET);
            output.accept(NIGHTFALL_CHESTPLATE);
            output.accept(NIGHTFALL_LEGGINGS);
            output.accept(NIGHTFALL_BOOTS);
            output.accept(SPECTER_HELMET);
            output.accept(SPECTER_CHESTPLATE);
            output.accept(SPECTER_LEGGINGS);
            output.accept(SPECTER_BOOTS);
            output.accept(SOLDIER_HELMET);
            output.accept(SOLDIER_CHESTPLATE);
            output.accept(SOLDIER_LEGGINGS);
            output.accept(SOLDIER_BOOTS);
            output.accept(FIGHTER_HELMET);
            output.accept(FIGHTER_CHESTPLATE);
            output.accept(FIGHTER_LEGGINGS);
            output.accept(FIGHTER_BOOTS);
            output.accept(BERSERKER_HELMET);
            output.accept(BERSERKER_CHESTPLATE);
            output.accept(BERSERKER_LEGGINGS);
            output.accept(BERSERKER_BOOTS);
            output.accept(GLADIATOR_HELMET);
            output.accept(GLADIATOR_CHESTPLATE);
            output.accept(GLADIATOR_LEGGINGS);
            output.accept(GLADIATOR_BOOTS);
            output.accept(WARLORD_HELMET);
            output.accept(WARLORD_CHESTPLATE);
            output.accept(WARLORD_LEGGINGS);
            output.accept(WARLORD_BOOTS);
            output.accept(CONQUEROR_HELMET);
            output.accept(CONQUEROR_CHESTPLATE);
            output.accept(CONQUEROR_LEGGINGS);
            output.accept(CONQUEROR_BOOTS);
            output.accept(GUARD_HELMET);
            output.accept(GUARD_CHESTPLATE);
            output.accept(GUARD_LEGGINGS);
            output.accept(GUARD_BOOTS);
            output.accept(SENTINEL_HELMET);
            output.accept(SENTINEL_CHESTPLATE);
            output.accept(SENTINEL_LEGGINGS);
            output.accept(SENTINEL_BOOTS);
            output.accept(GUARDIAN_HELMET);
            output.accept(GUARDIAN_CHESTPLATE);
            output.accept(GUARDIAN_LEGGINGS);
            output.accept(GUARDIAN_BOOTS);
            output.accept(JUGGERNAUT_HELMET);
            output.accept(JUGGERNAUT_CHESTPLATE);
            output.accept(JUGGERNAUT_LEGGINGS);
            output.accept(JUGGERNAUT_BOOTS);
            output.accept(FORTRESS_HELMET);
            output.accept(FORTRESS_CHESTPLATE);
            output.accept(FORTRESS_LEGGINGS);
            output.accept(FORTRESS_BOOTS);
            output.accept(COLOSSUS_HELMET);
            output.accept(COLOSSUS_CHESTPLATE);
            output.accept(COLOSSUS_LEGGINGS);
            output.accept(COLOSSUS_BOOTS);
            output.accept(HUNTER_HELMET);
            output.accept(HUNTER_CHESTPLATE);
            output.accept(HUNTER_LEGGINGS);
            output.accept(HUNTER_BOOTS);
            output.accept(RANGER_HELMET);
            output.accept(RANGER_CHESTPLATE);
            output.accept(RANGER_LEGGINGS);
            output.accept(RANGER_BOOTS);
            output.accept(MARKSMAN_HELMET);
            output.accept(MARKSMAN_CHESTPLATE);
            output.accept(MARKSMAN_LEGGINGS);
            output.accept(MARKSMAN_BOOTS);
            output.accept(SHARPSHOOTER_HELMET);
            output.accept(SHARPSHOOTER_CHESTPLATE);
            output.accept(SHARPSHOOTER_LEGGINGS);
            output.accept(SHARPSHOOTER_BOOTS);
            output.accept(DEADEYE_HELMET);
            output.accept(DEADEYE_CHESTPLATE);
            output.accept(DEADEYE_LEGGINGS);
            output.accept(DEADEYE_BOOTS);
            output.accept(PREDATOR_HELMET);
            output.accept(PREDATOR_CHESTPLATE);
            output.accept(PREDATOR_LEGGINGS);
            output.accept(PREDATOR_BOOTS);
            output.accept(APPRENTICE_HELMET);
            output.accept(APPRENTICE_CHESTPLATE);
            output.accept(APPRENTICE_LEGGINGS);
            output.accept(APPRENTICE_BOOTS);
            output.accept(SORCERER_HELMET);
            output.accept(SORCERER_CHESTPLATE);
            output.accept(SORCERER_LEGGINGS);
            output.accept(SORCERER_BOOTS);
            output.accept(MYSTIC_HELMET);
            output.accept(MYSTIC_CHESTPLATE);
            output.accept(MYSTIC_LEGGINGS);
            output.accept(MYSTIC_BOOTS);
            output.accept(ENCHANTER_HELMET);
            output.accept(ENCHANTER_CHESTPLATE);
            output.accept(ENCHANTER_LEGGINGS);
            output.accept(ENCHANTER_BOOTS);
            output.accept(ARCHMAGE_HELMET);
            output.accept(ARCHMAGE_CHESTPLATE);
            output.accept(ARCHMAGE_LEGGINGS);
            output.accept(ARCHMAGE_BOOTS);
            output.accept(SPELLWEAVER_HELMET);
            output.accept(SPELLWEAVER_CHESTPLATE);
            output.accept(SPELLWEAVER_LEGGINGS);
            output.accept(SPELLWEAVER_BOOTS);
        });

        Sushirpg.LOGGER.info("Registered 120 RPG armor items (30 sets x 4 pieces).");
    }
}
