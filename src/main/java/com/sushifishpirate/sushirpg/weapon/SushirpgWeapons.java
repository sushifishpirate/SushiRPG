package com.sushifishpirate.sushirpg.weapon;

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
public final class SushirpgWeapons {

    private static final ResourceKey<CreativeModeTab> COMBAT_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("combat")
    );

    public static final Item RUSTED_KNIFE = register("rusted_knife", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rusted_knife"))).sword(ToolMaterial.WOOD, 3.0f, -1.0f)));
    public static final Item IRON_DAGGER = register("iron_dagger", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("iron_dagger"))).sword(ToolMaterial.WOOD, 3.5f, -1.0f)));
    public static final Item STEEL_SHIV = register("steel_shiv", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("steel_shiv"))).sword(ToolMaterial.IRON, 4.0f, -0.9f)));
    public static final Item BONE_KNIFE = register("bone_knife", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("bone_knife"))).sword(ToolMaterial.IRON, 4.5f, -0.8f)));
    public static final Item TWIN_DAGGERS = register("twin_daggers", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("twin_daggers"))).sword(ToolMaterial.DIAMOND, 5.0f, -0.7f)));
    public static final Item SERRATED_BLADE = register("serrated_blade", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("serrated_blade"))).sword(ToolMaterial.DIAMOND, 5.5f, -0.7f)));
    public static final Item SILVER_STILETTO = register("silver_stiletto", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("silver_stiletto"))).sword(ToolMaterial.DIAMOND, 6.5f, -0.6f)));
    public static final Item HUNTERS_DAGGER = register("hunters_dagger", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunters_dagger"))).sword(ToolMaterial.DIAMOND, 7.0f, -0.6f)));
    public static final Item BLACKSTEEL_DAGGER = register("blacksteel_dagger", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("blacksteel_dagger"))).sword(ToolMaterial.NETHERITE, 8.5f, -0.5f)));
    public static final Item ASSASSINS_BLADE = register("assassins_blade", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("assassins_blade"))).sword(ToolMaterial.NETHERITE, 10.0f, -0.4f)));
    public static final Item RUSTED_SWORD = register("rusted_sword", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rusted_sword"))).sword(ToolMaterial.WOOD, 4.5f, -2.4f)));
    public static final Item IRON_BROADSWORD = register("iron_broadsword", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("iron_broadsword"))).sword(ToolMaterial.WOOD, 5.5f, -2.4f)));
    public static final Item STEEL_LONGSWORD = register("steel_longsword", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("steel_longsword"))).sword(ToolMaterial.IRON, 6.5f, -2.3f)));
    public static final Item HEAVY_CLEAVER = register("heavy_cleaver", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("heavy_cleaver"))).sword(ToolMaterial.IRON, 7.5f, -2.6f)));
    public static final Item BATTLEAXE = register("battleaxe", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("battleaxe"))).sword(ToolMaterial.DIAMOND, 8.5f, -2.7f)));
    public static final Item GREATSWORD = register("greatsword", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("greatsword"))).sword(ToolMaterial.DIAMOND, 9.5f, -2.5f)));
    public static final Item STEEL_GREATSWORD = register("steel_greatsword", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("steel_greatsword"))).sword(ToolMaterial.DIAMOND, 11.0f, -2.4f)));
    public static final Item WARBLADE = register("warblade", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("warblade"))).sword(ToolMaterial.DIAMOND, 12.0f, -2.3f)));
    public static final Item HEAVY_EXECUTIONER = register("heavy_executioner", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("heavy_executioner"))).sword(ToolMaterial.NETHERITE, 14.5f, -2.6f)));
    public static final Item ROYAL_GREATSWORD = register("royal_greatsword", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("royal_greatsword"))).sword(ToolMaterial.NETHERITE, 17.0f, -2.2f)));
    public static final Item WOODEN_CLUB = register("wooden_club", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("wooden_club"))).sword(ToolMaterial.WOOD, 3.5f, -2.8f)));
    public static final Item IRON_MACE = register("iron_mace", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("iron_mace"))).sword(ToolMaterial.WOOD, 4.5f, -2.8f)));
    public static final Item HEAVY_CLUB = register("heavy_club", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("heavy_club"))).sword(ToolMaterial.IRON, 5.0f, -2.9f)));
    public static final Item STEEL_MACE = register("steel_mace", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("steel_mace"))).sword(ToolMaterial.IRON, 6.0f, -2.8f)));
    public static final Item SPIKED_MACE = register("spiked_mace", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("spiked_mace"))).sword(ToolMaterial.DIAMOND, 7.0f, -2.8f)));
    public static final Item IRON_HAMMER = register("iron_hammer", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("iron_hammer"))).sword(ToolMaterial.DIAMOND, 7.5f, -3.0f)));
    public static final Item HEAVY_WARHAMMER = register("heavy_warhammer", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("heavy_warhammer"))).sword(ToolMaterial.DIAMOND, 8.5f, -3.0f)));
    public static final Item REINFORCED_HAMMER = register("reinforced_hammer", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("reinforced_hammer"))).sword(ToolMaterial.DIAMOND, 9.5f, -2.9f)));
    public static final Item STEEL_MAUL = register("steel_maul", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("steel_maul"))).sword(ToolMaterial.NETHERITE, 11.5f, -3.0f)));
    public static final Item ROYAL_WARHAMMER = register("royal_warhammer", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("royal_warhammer"))).sword(ToolMaterial.NETHERITE, 13.5f, -2.8f)));
    public static final Item OLD_SHORTBOW = register("old_shortbow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("old_shortbow"))).durability(140)));
    public static final Item HUNTING_BOW = register("hunting_bow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunting_bow"))).durability(220)));
    public static final Item REINFORCED_BOW = register("reinforced_bow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("reinforced_bow"))).durability(320)));
    public static final Item OAK_LONGBOW = register("oak_longbow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("oak_longbow"))).durability(400)));
    public static final Item COMPOSITE_BOW = register("composite_bow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("composite_bow"))).durability(550)));
    public static final Item HUNTERS_LONGBOW = register("hunters_longbow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("hunters_longbow"))).durability(680)));
    public static final Item RECURVE_BOW = register("recurve_bow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("recurve_bow"))).durability(900)));
    public static final Item STEEL_CROSSBOW = register("steel_crossbow", new CrossbowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("steel_crossbow"))).durability(1100)));
    public static final Item WAR_LONGBOW = register("war_longbow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("war_longbow"))).durability(1500)));
    public static final Item ROYAL_LONGBOW = register("royal_longbow", new BowItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("royal_longbow"))).durability(2000)));
    public static final Item WOODEN_WAND = register("wooden_wand", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("wooden_wand"))).sword(ToolMaterial.WOOD, 3.0f, -2.0f)));
    public static final Item OAK_WAND = register("oak_wand", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("oak_wand"))).sword(ToolMaterial.WOOD, 3.5f, -2.0f)));
    public static final Item APPRENTICE_STAFF = register("apprentice_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("apprentice_staff"))).sword(ToolMaterial.IRON, 4.0f, -2.2f)));
    public static final Item CRYSTAL_WAND = register("crystal_wand", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("crystal_wand"))).sword(ToolMaterial.IRON, 4.5f, -1.9f)));
    public static final Item BIRCH_STAFF = register("birch_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("birch_staff"))).sword(ToolMaterial.DIAMOND, 5.5f, -2.2f)));
    public static final Item ENCHANTED_STAFF = register("enchanted_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("enchanted_staff"))).sword(ToolMaterial.DIAMOND, 6.0f, -2.1f)));
    public static final Item RUNIC_STAFF = register("runic_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("runic_staff"))).sword(ToolMaterial.DIAMOND, 7.5f, -2.0f)));
    public static final Item CRYSTAL_STAFF = register("crystal_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("crystal_staff"))).sword(ToolMaterial.DIAMOND, 8.5f, -1.9f)));
    public static final Item ELDER_STAFF = register("elder_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("elder_staff"))).sword(ToolMaterial.NETHERITE, 10.0f, -1.8f)));
    public static final Item ARCANE_STAFF = register("arcane_staff", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("arcane_staff"))).sword(ToolMaterial.NETHERITE, 12.5f, -1.6f)));

    private SushirpgWeapons() {}

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Sushirpg.id(name), item);
    }

    public static void register() {
        ClassItemRegistry.register(RUSTED_KNIFE, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(IRON_DAGGER, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(STEEL_SHIV, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(BONE_KNIFE, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(TWIN_DAGGERS, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(SERRATED_BLADE, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(SILVER_STILETTO, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(HUNTERS_DAGGER, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(BLACKSTEEL_DAGGER, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(ASSASSINS_BLADE, ClassItemCategory.DAGGER);
        ClassItemRegistry.register(RUSTED_SWORD, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(IRON_BROADSWORD, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(STEEL_LONGSWORD, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(HEAVY_CLEAVER, ClassItemCategory.BATTLEAXE);
        ClassItemRegistry.register(BATTLEAXE, ClassItemCategory.BATTLEAXE);
        ClassItemRegistry.register(GREATSWORD, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(STEEL_GREATSWORD, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(WARBLADE, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(HEAVY_EXECUTIONER, ClassItemCategory.BATTLEAXE);
        ClassItemRegistry.register(ROYAL_GREATSWORD, ClassItemCategory.BROADSWORD);
        ClassItemRegistry.register(WOODEN_CLUB, ClassItemCategory.MACE);
        ClassItemRegistry.register(IRON_MACE, ClassItemCategory.MACE);
        ClassItemRegistry.register(HEAVY_CLUB, ClassItemCategory.MACE);
        ClassItemRegistry.register(STEEL_MACE, ClassItemCategory.MACE);
        ClassItemRegistry.register(SPIKED_MACE, ClassItemCategory.MACE);
        ClassItemRegistry.register(IRON_HAMMER, ClassItemCategory.WARHAMMER);
        ClassItemRegistry.register(HEAVY_WARHAMMER, ClassItemCategory.WARHAMMER);
        ClassItemRegistry.register(REINFORCED_HAMMER, ClassItemCategory.WARHAMMER);
        ClassItemRegistry.register(STEEL_MAUL, ClassItemCategory.WARHAMMER);
        ClassItemRegistry.register(ROYAL_WARHAMMER, ClassItemCategory.WARHAMMER);
        ClassItemRegistry.register(OLD_SHORTBOW, ClassItemCategory.SHORTBOW);
        ClassItemRegistry.register(HUNTING_BOW, ClassItemCategory.SHORTBOW);
        ClassItemRegistry.register(REINFORCED_BOW, ClassItemCategory.LONGBOW);
        ClassItemRegistry.register(OAK_LONGBOW, ClassItemCategory.LONGBOW);
        ClassItemRegistry.register(COMPOSITE_BOW, ClassItemCategory.SHORTBOW);
        ClassItemRegistry.register(HUNTERS_LONGBOW, ClassItemCategory.LONGBOW);
        ClassItemRegistry.register(RECURVE_BOW, ClassItemCategory.SHORTBOW);
        ClassItemRegistry.register(STEEL_CROSSBOW, ClassItemCategory.LONGBOW);
        ClassItemRegistry.register(WAR_LONGBOW, ClassItemCategory.LONGBOW);
        ClassItemRegistry.register(ROYAL_LONGBOW, ClassItemCategory.LONGBOW);
        ClassItemRegistry.register(WOODEN_WAND, ClassItemCategory.WAND);
        ClassItemRegistry.register(OAK_WAND, ClassItemCategory.WAND);
        ClassItemRegistry.register(APPRENTICE_STAFF, ClassItemCategory.STAFF);
        ClassItemRegistry.register(CRYSTAL_WAND, ClassItemCategory.WAND);
        ClassItemRegistry.register(BIRCH_STAFF, ClassItemCategory.STAFF);
        ClassItemRegistry.register(ENCHANTED_STAFF, ClassItemCategory.STAFF);
        ClassItemRegistry.register(RUNIC_STAFF, ClassItemCategory.STAFF);
        ClassItemRegistry.register(CRYSTAL_STAFF, ClassItemCategory.STAFF);
        ClassItemRegistry.register(ELDER_STAFF, ClassItemCategory.STAFF);
        ClassItemRegistry.register(ARCANE_STAFF, ClassItemCategory.STAFF);

        RpgItemRarityRegistry.register(RUSTED_KNIFE, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(IRON_DAGGER, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(STEEL_SHIV, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(BONE_KNIFE, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(TWIN_DAGGERS, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(SERRATED_BLADE, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(SILVER_STILETTO, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HUNTERS_DAGGER, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(BLACKSTEEL_DAGGER, RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ASSASSINS_BLADE, RpgItemRarity.MYTHIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(RUSTED_SWORD, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(IRON_BROADSWORD, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(STEEL_LONGSWORD, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HEAVY_CLEAVER, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(BATTLEAXE, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(GREATSWORD, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(STEEL_GREATSWORD, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(WARBLADE, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HEAVY_EXECUTIONER, RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ROYAL_GREATSWORD, RpgItemRarity.MYTHIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(WOODEN_CLUB, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(IRON_MACE, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HEAVY_CLUB, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(STEEL_MACE, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(SPIKED_MACE, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(IRON_HAMMER, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HEAVY_WARHAMMER, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(REINFORCED_HAMMER, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(STEEL_MAUL, RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ROYAL_WARHAMMER, RpgItemRarity.MYTHIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(OLD_SHORTBOW, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HUNTING_BOW, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(REINFORCED_BOW, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(OAK_LONGBOW, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(COMPOSITE_BOW, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(HUNTERS_LONGBOW, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(RECURVE_BOW, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(STEEL_CROSSBOW, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(WAR_LONGBOW, RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ROYAL_LONGBOW, RpgItemRarity.MYTHIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(WOODEN_WAND, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(OAK_WAND, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(APPRENTICE_STAFF, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(CRYSTAL_WAND, RpgItemRarity.UNCOMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(BIRCH_STAFF, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ENCHANTED_STAFF, RpgItemRarity.RARE, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(RUNIC_STAFF, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(CRYSTAL_STAFF, RpgItemRarity.EPIC, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ELDER_STAFF, RpgItemRarity.LEGENDARY, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(ARCANE_STAFF, RpgItemRarity.MYTHIC, RpgItemCategory.WEAPON);

        CreativeModeTabEvents.modifyOutputEvent(COMBAT_TAB).register(output -> {
            output.accept(RUSTED_KNIFE);
            output.accept(IRON_DAGGER);
            output.accept(STEEL_SHIV);
            output.accept(BONE_KNIFE);
            output.accept(TWIN_DAGGERS);
            output.accept(SERRATED_BLADE);
            output.accept(SILVER_STILETTO);
            output.accept(HUNTERS_DAGGER);
            output.accept(BLACKSTEEL_DAGGER);
            output.accept(ASSASSINS_BLADE);
            output.accept(RUSTED_SWORD);
            output.accept(IRON_BROADSWORD);
            output.accept(STEEL_LONGSWORD);
            output.accept(HEAVY_CLEAVER);
            output.accept(BATTLEAXE);
            output.accept(GREATSWORD);
            output.accept(STEEL_GREATSWORD);
            output.accept(WARBLADE);
            output.accept(HEAVY_EXECUTIONER);
            output.accept(ROYAL_GREATSWORD);
            output.accept(WOODEN_CLUB);
            output.accept(IRON_MACE);
            output.accept(HEAVY_CLUB);
            output.accept(STEEL_MACE);
            output.accept(SPIKED_MACE);
            output.accept(IRON_HAMMER);
            output.accept(HEAVY_WARHAMMER);
            output.accept(REINFORCED_HAMMER);
            output.accept(STEEL_MAUL);
            output.accept(ROYAL_WARHAMMER);
            output.accept(OLD_SHORTBOW);
            output.accept(HUNTING_BOW);
            output.accept(REINFORCED_BOW);
            output.accept(OAK_LONGBOW);
            output.accept(COMPOSITE_BOW);
            output.accept(HUNTERS_LONGBOW);
            output.accept(RECURVE_BOW);
            output.accept(STEEL_CROSSBOW);
            output.accept(WAR_LONGBOW);
            output.accept(ROYAL_LONGBOW);
            output.accept(WOODEN_WAND);
            output.accept(OAK_WAND);
            output.accept(APPRENTICE_STAFF);
            output.accept(CRYSTAL_WAND);
            output.accept(BIRCH_STAFF);
            output.accept(ENCHANTED_STAFF);
            output.accept(RUNIC_STAFF);
            output.accept(CRYSTAL_STAFF);
            output.accept(ELDER_STAFF);
            output.accept(ARCANE_STAFF);
        });

        Sushirpg.LOGGER.info("Registered 50 RPG weapons (10 per class).");
    }
}
