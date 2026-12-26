package com.sushifishpirate.sushirpg.item;

import com.sushifishpirate.sushirpg.Sushirpg;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * Registry for custom SushiRPG items.
 */
public final class SushirpgItems {

    private static final ResourceKey<CreativeModeTab> COMBAT_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("combat")
    );

    // ── Assassin Weapons ──────────────────────────────────────────
    public static final Item WOODEN_DAGGER = register("wooden_dagger",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("wooden_dagger")))
                    .sword(ToolMaterial.WOOD, 2.5f, -1.5f)
            )
    );

    // ── Dungeon Chest / Coffer Models ─────────────────────────────
    public static final Item RIFTWAKE_COFFER = register("riftwake_coffer",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("riftwake_coffer")))
                    .stacksTo(1)
            )
    );

    public static final Item NPC_WALKING_PATH_MAKER_STICK = register("npc_walking_path_maker_stick",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("npc_walking_path_maker_stick")))
                    .stacksTo(1)
            )
    );

    public static final Item NPC_WALKING_PATH_QUEST_STARTING_STICK = register("npc_walking_path_quest_starting_stick",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("npc_walking_path_quest_starting_stick")))
                    .stacksTo(1)
            )
    );

    public static final Item REGION_WAND = register("region_wand",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("region_wand")))
                    .stacksTo(1)
            )
    );

    public static final Item CUTSCENE_STARTER_STICK = register("cutscene_starter_stick",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("cutscene_starter_stick")))
                    .stacksTo(1)
            )
    );

    public static final Item POTION_SMALL = register("potion_small",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("potion_small")))
                    .stacksTo(16)
            )
    );

    public static final Item POTION_MINOR = register("potion_minor",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("potion_minor")))
                    .stacksTo(16)
            )
    );

    public static final Item POTION_LARGE = register("potion_large",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("potion_large")))
                    .stacksTo(16)
            )
    );

    public static final Item POTION_ETERNAL = register("potion_eternal",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("potion_eternal")))
                    .stacksTo(16)
            )
    );

    public static final Item POTION_SUPERIOR = register("potion_superior",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("potion_superior")))
                    .stacksTo(16)
            )
    );

    // ── 4 Tiered Crates (Full Models & Sub-parts) ───────────────────
    public static final Item COMMON_CRATE = register("common_crate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("common_crate")))
                    .stacksTo(1)
            )
    );
    public static final Item COMMON_CRATE_BASE = register("common_crate_base",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("common_crate_base")))
                    .stacksTo(1)
            )
    );
    public static final Item COMMON_CRATE_TOP = register("common_crate_top",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("common_crate_top")))
                    .stacksTo(1)
            )
    );
    public static final Item COMMON_CRATE_LOCK = register("common_crate_lock",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("common_crate_lock")))
                    .stacksTo(1)
            )
    );
    public static final Item COMMON_CRATE_KEY = register("common_crate_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("common_crate_key")))
                    .stacksTo(1)
            )
    );

    public static final Item RARE_CRATE = register("rare_crate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rare_crate")))
                    .stacksTo(1)
            )
    );
    public static final Item RARE_CRATE_BASE = register("rare_crate_base",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rare_crate_base")))
                    .stacksTo(1)
            )
    );
    public static final Item RARE_CRATE_TOP = register("rare_crate_top",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rare_crate_top")))
                    .stacksTo(1)
            )
    );
    public static final Item RARE_CRATE_LOCK = register("rare_crate_lock",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rare_crate_lock")))
                    .stacksTo(1)
            )
    );
    public static final Item RARE_CRATE_KEY = register("rare_crate_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rare_crate_key")))
                    .stacksTo(1)
            )
    );

    public static final Item EPIC_CRATE = register("epic_crate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("epic_crate")))
                    .stacksTo(1)
            )
    );
    public static final Item EPIC_CRATE_BASE = register("epic_crate_base",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("epic_crate_base")))
                    .stacksTo(1)
            )
    );
    public static final Item EPIC_CRATE_TOP = register("epic_crate_top",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("epic_crate_top")))
                    .stacksTo(1)
            )
    );
    public static final Item EPIC_CRATE_LOCK = register("epic_crate_lock",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("epic_crate_lock")))
                    .stacksTo(1)
            )
    );
    public static final Item EPIC_CRATE_KEY = register("epic_crate_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("epic_crate_key")))
                    .stacksTo(1)
            )
    );

    public static final Item LEGENDARY_CRATE = register("legendary_crate",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("legendary_crate")))
                    .stacksTo(1)
            )
    );
    public static final Item LEGENDARY_CRATE_BASE = register("legendary_crate_base",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("legendary_crate_base")))
                    .stacksTo(1)
            )
    );
    public static final Item LEGENDARY_CRATE_TOP = register("legendary_crate_top",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("legendary_crate_top")))
                    .stacksTo(1)
            )
    );
    public static final Item LEGENDARY_CRATE_LOCK = register("legendary_crate_lock",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("legendary_crate_lock")))
                    .stacksTo(1)
            )
    );
    public static final Item LEGENDARY_CRATE_KEY = register("legendary_crate_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("legendary_crate_key")))
                    .stacksTo(1)
            )
    );

    // ── 4 Keys To Open Crates ─────────────────────────────────────
    public static final Item COMMON_KEY = register("common_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("common_key")))
                    .stacksTo(64)
            )
    );
    public static final Item RARE_KEY = register("rare_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("rare_key")))
                    .stacksTo(64)
            )
    );
    public static final Item EPIC_KEY = register("epic_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("epic_key")))
                    .stacksTo(64)
            )
    );
    public static final Item LEGENDARY_KEY = register("legendary_key",
            new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Sushirpg.id("legendary_key")))
                    .stacksTo(64)
            )
    );

    private SushirpgItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Sushirpg.id(name), item);
    }

    public static void register() {
        // Class weapon category registration (Assassin weapon)
        ClassItemRegistry.register(WOODEN_DAGGER, ClassItemCategory.DAGGER);

        // RPG Rarity and visual category for tooltip badge & borders
        RpgItemRarityRegistry.register(WOODEN_DAGGER, RpgItemRarity.COMMON, RpgItemCategory.WEAPON);
        RpgItemRarityRegistry.register(RIFTWAKE_COFFER, RpgItemRarity.LEGENDARY, RpgItemCategory.OTHER);

        RpgItemRarityRegistry.register(COMMON_CRATE, RpgItemRarity.COMMON, RpgItemCategory.OTHER);
        RpgItemRarityRegistry.register(RARE_CRATE, RpgItemRarity.RARE, RpgItemCategory.OTHER);
        RpgItemRarityRegistry.register(EPIC_CRATE, RpgItemRarity.EPIC, RpgItemCategory.OTHER);
        RpgItemRarityRegistry.register(LEGENDARY_CRATE, RpgItemRarity.LEGENDARY, RpgItemCategory.OTHER);

        RpgItemRarityRegistry.register(COMMON_KEY, RpgItemRarity.COMMON, RpgItemCategory.OTHER);
        RpgItemRarityRegistry.register(RARE_KEY, RpgItemRarity.RARE, RpgItemCategory.OTHER);
        RpgItemRarityRegistry.register(EPIC_KEY, RpgItemRarity.EPIC, RpgItemCategory.OTHER);
        RpgItemRarityRegistry.register(LEGENDARY_KEY, RpgItemRarity.LEGENDARY, RpgItemCategory.OTHER);

        // Add to Combat creative tab
        CreativeModeTabEvents.modifyOutputEvent(COMBAT_TAB).register(output -> {
            output.accept(WOODEN_DAGGER);
            output.accept(RIFTWAKE_COFFER);

            output.accept(COMMON_CRATE);
            output.accept(COMMON_KEY);
            output.accept(RARE_CRATE);
            output.accept(RARE_KEY);
            output.accept(EPIC_CRATE);
            output.accept(EPIC_KEY);
            output.accept(LEGENDARY_CRATE);
            output.accept(LEGENDARY_KEY);
        });

        Sushirpg.LOGGER.info("Registered custom SushiRPG items, Crates, and Keys.");
    }
}
