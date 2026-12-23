package com.sushifishpirate.sushirpg.item;

import com.sushifishpirate.sushirpg.rpgclass.PlayerClassData;
import com.sushifishpirate.sushirpg.rpgclass.RpgClass;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side event handlers that enforce class-based equipment restrictions.
 * <p>
 * Hooks into:
 * <ul>
 *   <li>{@link UseItemCallback} → blocks right-click equipping & using class-locked items</li>
 *   <li>{@link AttackEntityCallback} → blocks attacking with a class-locked weapon</li>
 * </ul>
 * <p>
 * Armor slot drag / shift-click is handled by the ArmorSlot mixin.
 */
public final class ClassEquipmentRestriction {

    private ClassEquipmentRestriction() {}

    public static void register() {
        // ── Block right-click use of class-locked items ────────
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;

            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty()) return InteractionResult.PASS;

            ClassItemCategory cat = ClassItemRegistry.getCategory(held);
            if (!cat.isClassLocked()) return InteractionResult.PASS;

            RpgClass playerClass = PlayerClassData.getPlayerClass(sp);
            if (ClassItemRegistry.canClassUse(playerClass, held)) return InteractionResult.PASS;

            // Blocked! Send actionbar message
            String required = ClassItemRegistry.requiredClassName(held);
            String catDisplay = cat.displayName();
            sp.sendSystemMessage(
                    Component.literal("§c§lOnly " + required + "s §ccan use §e" + catDisplay + " §citems!"),
                    true
            );
            return InteractionResult.FAIL;
        });

        // ── Block attacking with class-locked weapons ──────────
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;

            ItemStack held = player.getMainHandItem();
            if (held.isEmpty()) return InteractionResult.PASS;

            ClassItemCategory cat = ClassItemRegistry.getCategory(held);
            if (!cat.isClassLocked()) return InteractionResult.PASS;
            if (cat.type() != ClassItemCategory.Type.WEAPON) return InteractionResult.PASS;

            RpgClass playerClass = PlayerClassData.getPlayerClass(sp);
            if (ClassItemRegistry.canClassUse(playerClass, held)) return InteractionResult.PASS;

            // Blocked!
            String required = ClassItemRegistry.requiredClassName(held);
            String catDisplay = cat.displayName();
            sp.sendSystemMessage(
                    Component.literal("§c§lOnly " + required + "s §ccan wield §e" + catDisplay + " §cweapons!"),
                    true
            );
            return InteractionResult.FAIL;
        });
    }
}
