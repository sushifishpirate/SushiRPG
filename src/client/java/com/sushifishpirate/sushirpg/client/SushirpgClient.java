package com.sushifishpirate.sushirpg.client;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.entity.*;
import com.sushifishpirate.sushirpg.client.intro.IntroClientNetworking;
import com.sushifishpirate.sushirpg.client.level.ClientLevelManager;
import com.sushifishpirate.sushirpg.client.level.LevelHudElement;
import com.sushifishpirate.sushirpg.client.npc.NpcClientNetworking;
import com.sushifishpirate.sushirpg.client.quest.ClientQuestManager;
import com.sushifishpirate.sushirpg.client.quest.QuestHudElement;
import com.sushifishpirate.sushirpg.client.quest.WaypointArrowHudElement;
import com.sushifishpirate.sushirpg.client.rpgclass.ClassClientNetworking;
import com.sushifishpirate.sushirpg.entity.SushirpgEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

/** Client entry point. Only loaded on the client, so client-only classes are safe here. */
public class SushirpgClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        IntroClientNetworking.register();
        com.sushifishpirate.sushirpg.client.ui.MobHealthBarHud.register();
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            var item = stack.getItem();
            if (item == com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_MINOR) {
                lines.add(net.minecraft.network.chat.Component.empty());
                lines.add(net.minecraft.network.chat.Component.literal("§7Restores §c1 Heart §7instantly."));
                lines.add(net.minecraft.network.chat.Component.literal("§8Right-click to drink • 3s cooldown"));
            } else if (item == com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_SMALL) {
                lines.add(net.minecraft.network.chat.Component.empty());
                lines.add(net.minecraft.network.chat.Component.literal("§7Restores §c2 Hearts §7instantly."));
                lines.add(net.minecraft.network.chat.Component.literal("§8Right-click to drink • 3s cooldown"));
            } else if (item == com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_LARGE) {
                lines.add(net.minecraft.network.chat.Component.empty());
                lines.add(net.minecraft.network.chat.Component.literal("§7Restores §c3 Hearts §7instantly."));
                lines.add(net.minecraft.network.chat.Component.literal("§8Right-click to drink • 3s cooldown"));
            } else if (item == com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_SUPERIOR) {
                lines.add(net.minecraft.network.chat.Component.empty());
                lines.add(net.minecraft.network.chat.Component.literal("§7Restores §c4 Hearts §7instantly."));
                lines.add(net.minecraft.network.chat.Component.literal("§8Right-click to drink • 3s cooldown"));
            } else if (item == com.sushifishpirate.sushirpg.item.SushirpgItems.POTION_ETERNAL) {
                lines.add(net.minecraft.network.chat.Component.empty());
                lines.add(net.minecraft.network.chat.Component.literal("§7Restores §c5 Hearts §7instantly."));
                lines.add(net.minecraft.network.chat.Component.literal("§8Right-click to drink • 3s cooldown"));
            }
        });
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen.getTitle().getString().contains("Seb's Forge Shop")) {
                net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.allowKeyPress(screen).register((scr, key) -> {
                    int kc = key.keycode();
                    if (kc == com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE || client.options.keyInventory.matches(key)) {
                        return false;
                    }
                    return true;
                });
            }
            net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen).register((scr, click) -> {
                if (client.level == null && click.button() == 0 && (scr instanceof com.sushifishpirate.sushirpg.client.gui.screens.RpgTitleScreen || scr instanceof net.minecraft.client.gui.screens.TitleScreen)) {
                    if (com.sushifishpirate.sushirpg.client.gui.TitleMusicPlayerOverlay.handleClick(click.x(), click.y(), scr.width, scr.height)) {
                        return false;
                    }
                }
                return true;
            });
        });
        ClassClientNetworking.register();
        ClientLevelManager.register();
        HudElementRegistry.addLast(Sushirpg.id("level_hud"), new LevelHudElement());
        // Mana Bar HUD & Ability HUD
        com.sushifishpirate.sushirpg.client.mana.ClientManaManager.register();
        com.sushifishpirate.sushirpg.client.ability.ClientAbilityInput.register();
        HudElementRegistry.addLast(Sushirpg.id("mana_hud"), new com.sushifishpirate.sushirpg.client.mana.ManaHudElement());
        HudElementRegistry.addLast(Sushirpg.id("ability_hud"), new com.sushifishpirate.sushirpg.client.ability.AbilityHudElement());
        // Stats System
        com.sushifishpirate.sushirpg.client.stats.ClientStatsManager.register();
        com.sushifishpirate.sushirpg.client.stats.ClientStatsInput.register();
        // Quest system & NPC dialogue
        ClientQuestManager.register();
        QuestHudElement.register();
        WaypointArrowHudElement.register();
        NpcClientNetworking.register();
        var questLogKey = net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
                new net.minecraft.client.KeyMapping(
                        "key.sushirpg.quest_log",
                        com.mojang.blaze3d.platform.InputConstants.KEY_O,
                        net.minecraft.client.KeyMapping.Category.GAMEPLAY
                )
        );
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (questLogKey.consumeClick()) {
                if (client.player != null) {
                    net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
                            new com.sushifishpirate.sushirpg.network.OpenQuestLogPayload()
                    );
                }
            }
        });
        // Custom Tooltips & Item Rarity
        com.sushifishpirate.sushirpg.client.tooltip.RpgTooltipEnhancer.register();
        // Chest Totem Animation
        com.sushifishpirate.sushirpg.client.animation.ClientChestAnimationHandler.register();
        // Dungeon Boss Cutscene
        com.sushifishpirate.sushirpg.client.dungeon.DungeonCutsceneManager.register();
        com.sushifishpirate.sushirpg.client.quest.MonsterCampCutsceneClient.register();
        // Shadowburst Ability 2 Cutscene
        com.sushifishpirate.sushirpg.client.ability.ShadowburstCutsceneManager.register();

        // ── Custom Entity Model Layers ──────────────────────────────────────
        ModelLayerRegistry.registerModelLayer(WildfireBossRenderer.MODEL_LAYER, WildfireBossModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(com.sushifishpirate.sushirpg.client.entity.projectile.FlameOrbRenderer.MODEL_LAYER,
                com.sushifishpirate.sushirpg.client.entity.projectile.FlameOrbModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(com.sushifishpirate.sushirpg.client.entity.projectile.MagmaSpearRenderer.MODEL_LAYER,
                com.sushifishpirate.sushirpg.client.entity.projectile.MagmaSpearModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(com.sushifishpirate.sushirpg.client.entity.projectile.BlazingDiscRenderer.MODEL_LAYER,
                com.sushifishpirate.sushirpg.client.entity.projectile.BlazingDiscModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(DungeonPortalRenderer.MODEL_LAYER, DungeonPortalModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ShadowburstEffectRenderer.MODEL_LAYER, ShadowburstEffectModel::createBodyLayer);

        // ── Custom Entity Renderers ─────────────────────────────────────────
        EntityRendererRegistry.register(SushirpgEntities.WILDFIRE_BOSS, WildfireBossRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.FLAME_ORB, com.sushifishpirate.sushirpg.client.entity.projectile.FlameOrbRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.MAGMA_SPEAR, com.sushifishpirate.sushirpg.client.entity.projectile.MagmaSpearRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.BLAZING_DISC, com.sushifishpirate.sushirpg.client.entity.projectile.BlazingDiscRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.DUNGEON_PORTAL, DungeonPortalRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.SHADOWBURST_EFFECT, ShadowburstEffectRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.WAYPOINT_BEAM, WaypointBeamRenderer::new);

        // Goblin Pack 3D Mobs
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_ARCHER, ctx -> new GoblinBbRenderer(ctx, "goblin_archer.bbmodel", "goblin.png", 0.45F));
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_CLUB, ctx -> new GoblinBbRenderer(ctx, "goblin_club.bbmodel", "goblin.png", 0.5F));
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_SWORD, ctx -> new GoblinBbRenderer(ctx, "goblin_sword.bbmodel", "goblin.png", 0.5F));
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_SHAMAN, ctx -> new GoblinBbRenderer(ctx, "goblin_shaman.bbmodel", "goblinshaman.png", 0.5F));
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_KING, ctx -> new GoblinBbRenderer(ctx, "goblin_king.bbmodel", "goblinking.png", 0.85F));
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_TREASURE, ctx -> new GoblinBbRenderer(ctx, "goblin_treasure.bbmodel", "goblintreasure.png", 0.55F));
        EntityRendererRegistry.register(SushirpgEntities.GOBLIN_UNDEAD, ctx -> new GoblinBbRenderer(ctx, "goblin_undead.bbmodel", "goblinskeleton.png", 0.45F));

        // NPCs & Bosses
        EntityRendererRegistry.register(SushirpgEntities.ADAM_NPC, AdamRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.SEBASTIAN_NPC, SebastianRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.CUSTOM_NPC, com.sushifishpirate.sushirpg.client.entity.CustomNpcBbRenderer::new);
        EntityRendererRegistry.register(SushirpgEntities.MAGE_BOSS, MageBossRenderer::new);
    }
}
