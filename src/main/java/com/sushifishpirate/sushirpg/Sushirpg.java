package com.sushifishpirate.sushirpg;

import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import com.sushifishpirate.sushirpg.intro.IntroServerManager;
import com.sushifishpirate.sushirpg.level.PlayerLevelManager;
import com.sushifishpirate.sushirpg.level.SushirpgCommands;
import com.sushifishpirate.sushirpg.network.ClassNetworking;
import com.sushifishpirate.sushirpg.network.IntroNetworking;
import com.sushifishpirate.sushirpg.network.LevelNetworking;
import com.sushifishpirate.sushirpg.npc.NpcManager;
import com.sushifishpirate.sushirpg.quest.QuestManager;
import com.sushifishpirate.sushirpg.quest.QuestRegistry;
import com.sushifishpirate.sushirpg.quest.UiLayoutConfig;
import com.sushifishpirate.sushirpg.rpgclass.ClassManager;
import com.sushifishpirate.sushirpg.rpgclass.RpgClassRegistry;
import com.sushifishpirate.sushirpg.sound.SushirpgSounds;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point (runs on the client AND the dedicated server).
 * Must never reference client-only classes.
 */
public class Sushirpg implements ModInitializer {

    public static final String MOD_ID = "sushirpg";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        SushirpgSounds.register();
        SushirpgEntities.register();
        com.sushifishpirate.sushirpg.npc.NpcPathManager.register();
        com.sushifishpirate.sushirpg.npc.QuestStarterAreaManager.register();
        com.sushifishpirate.sushirpg.quest.MonsterCampCutsceneManager.register();
        com.sushifishpirate.sushirpg.quest.CutsceneStarterAreaManager.register();
        com.sushifishpirate.sushirpg.waypoint.WaypointBeamManager.register();
        com.sushifishpirate.sushirpg.region.RegionBarrierManager.register();
        com.sushifishpirate.sushirpg.data.SushiDataManager.register();
        com.sushifishpirate.sushirpg.item.PotionUseManager.register();
        com.sushifishpirate.sushirpg.mob.MobPathManager.register();
        com.sushifishpirate.sushirpg.world.BiomeSetterManager.register();
        com.sushifishpirate.sushirpg.world.AxiomBlueprintPaster.registerTick();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            com.sushifishpirate.sushirpg.world.AxiomBlueprintPaster.pasteIfNeeded(server.overworld());
        });
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.player;
            if (!player.entityTags().contains("sushirpg_spawned")) {
                player.addTag("sushirpg_spawned");
                var spawn = com.sushifishpirate.sushirpg.world.AxiomBlueprintPaster.getSavedSpawn(server.overworld());
                player.teleportTo(server.overworld(), spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, java.util.Set.of(), 0.0f, 0.0f, true);
            }
        });
        com.sushifishpirate.sushirpg.network.AdamDialogueNetworking.register();
        RpgClassRegistry.register();
        ClassNetworking.register();
        ClassManager.register();
        IntroNetworking.register();
        IntroServerManager.register();
        LevelNetworking.register();
        PlayerLevelManager.register();
        // Quest system
        QuestRegistry.registerDefaultQuests();
        UiLayoutConfig.load();
        QuestManager.register();
        NpcManager.register();
        // Item Rarity system
        com.sushifishpirate.sushirpg.item.RpgItemRarityRegistry.registerDefaults();
        // Custom SushiRPG Items & Class Category Registration
        com.sushifishpirate.sushirpg.item.SushirpgItems.register();
        com.sushifishpirate.sushirpg.item.ClassItemRegistry.registerDefaults();
        com.sushifishpirate.sushirpg.item.ClassEquipmentRestriction.register();
        // Stats System
        com.sushifishpirate.sushirpg.network.StatsNetworking.register();
        com.sushifishpirate.sushirpg.stats.PlayerStatsManager.register();
        // Ability & Mana System
        com.sushifishpirate.sushirpg.network.AbilityNetworking.register();
        com.sushifishpirate.sushirpg.mana.PlayerManaManager.register();
        com.sushifishpirate.sushirpg.ability.AbilityManager.register();
        com.sushifishpirate.sushirpg.ability.AbilityRegistry.register(new com.sushifishpirate.sushirpg.ability.assassin.ShadowStepAbility());
        com.sushifishpirate.sushirpg.ability.AbilityRegistry.register(new com.sushifishpirate.sushirpg.ability.assassin.ShadowburstAbility());
        // Custom Loot Animation & Boss Dropped Chest System
        com.sushifishpirate.sushirpg.network.ChestAnimationNetworking.register();
        com.sushifishpirate.sushirpg.loot.DroppedChestManager.register();
        // 30 Full Armor Sets & Set Bonus System
        com.sushifishpirate.sushirpg.armor.SushirpgArmorItems.register();
        com.sushifishpirate.sushirpg.armor.ArmorSetRegistry.load();
        com.sushifishpirate.sushirpg.armor.ArmorSetBonusManager.register();
        // 50 Class Weapons (10 per class)
        com.sushifishpirate.sushirpg.weapon.SushirpgWeapons.register();
        com.sushifishpirate.sushirpg.weapon.WeaponRegistry.load();
        com.sushifishpirate.sushirpg.network.DungeonNetworking.register();
        com.sushifishpirate.sushirpg.dungeon.DungeonManager.register();
        SushirpgCommands.register();
        LOGGER.info("Sushi RPG initialized.");
    }
}
