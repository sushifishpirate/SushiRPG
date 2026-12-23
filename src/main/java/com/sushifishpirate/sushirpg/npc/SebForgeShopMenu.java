package com.sushifishpirate.sushirpg.npc;

import com.sushifishpirate.sushirpg.Sushirpg;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

/**
 * Seb's Forge Shop GUI (3-row chest) offering free Starter Gear (1 stock each).
 * Updates item stock in-place immediately when purchased without closing the GUI.
 */
public final class SebForgeShopMenu {

    private static final class ShopOffer {
        final int slot;
        final String itemId;
        final String displayName;
        final String description;
        final int cost;
        int stock;

        ShopOffer(int slot, String itemId, String displayName, String description, int cost, int stock) {
            this.slot = slot;
            this.itemId = itemId;
            this.displayName = displayName;
            this.description = description;
            this.cost = cost;
            this.stock = stock;
        }
    }

    private static final class PendingDialogue {
        final java.util.UUID playerId;
        int ticksRemaining;

        PendingDialogue(java.util.UUID playerId, int ticksRemaining) {
            this.playerId = playerId;
            this.ticksRemaining = ticksRemaining;
        }
    }

    private static final List<PendingDialogue> PENDING_DIALOGUES = new ArrayList<>();

    static {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING_DIALOGUES.isEmpty()) return;
            var it = PENDING_DIALOGUES.iterator();
            while (it.hasNext()) {
                PendingDialogue pd = it.next();
                pd.ticksRemaining--;
                if (pd.ticksRemaining <= 0) {
                    it.remove();
                    ServerPlayer sp = server.getPlayerList().getPlayer(pd.playerId);
                    if (sp != null) {
                        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                            sp, new com.sushifishpirate.sushirpg.network.OpenAdamQuest2Stage1Payload()
                        );
                    }
                }
            }
        });
    }

    private SebForgeShopMenu() {}

    public static void open(ServerPlayer player) {
        List<ShopOffer> offers = List.of(
            new ShopOffer(11, "rusted_knife", "§fRusted Knife", "§7A worn starter dagger forged for recruits.", 0, 1),
            new ShopOffer(12, "rogue_helmet", "§fRogue Helmet", "§7Light leather hood for swift movement.", 0, 1),
            new ShopOffer(13, "rogue_chestplate", "§fRogue Chestplate", "§7Supple jerkin reinforced at the shoulders.", 0, 1),
            new ShopOffer(14, "rogue_leggings", "§fRogue Leggings", "§7Flexible trousers stitched for agility.", 0, 1),
            new ShopOffer(15, "rogue_boots", "§fRogue Boots", "§7Soft-soled boots for silent steps.", 0, 1)
        );
        openWithOffers(player, offers);
    }

    private static void openWithOffers(ServerPlayer player, List<ShopOffer> offers) {
        SimpleContainer container = new SimpleContainer(27);
        ItemStack filler = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("gray_stained_glass_pane")));
        filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
        for (int i = 0; i < 27; i++) {
            container.setItem(i, filler.copy());
        }
        for (ShopOffer o : offers) {
            container.setItem(o.slot, buildDisplayStack(o));
        }

        player.openMenu(new SimpleMenuProvider(
            (syncId, inv, p) -> new ShopMenu(syncId, inv, container, offers),
            Component.literal("§6§lSeb's Forge Shop")
        ));
    }

    private static ItemStack buildDisplayStack(ShopOffer offer) {
        Item item = BuiltInRegistries.ITEM.getValue(Sushirpg.id(offer.itemId));
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(offer.displayName));

        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putInt("sushirpg_shop_cost", offer.cost);
        tag.putInt("sushirpg_shop_stock", offer.stock);
        stack.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        return stack;
    }

    private static final class ShopMenu extends ChestMenu {
        private final SimpleContainer container;
        private final List<ShopOffer> offers;
        private int closeCount = 0;
        private boolean handledClose = false;

        ShopMenu(int syncId, Inventory inv, SimpleContainer container, List<ShopOffer> offers) {
            this(syncId, inv, container, offers, 0);
        }

        ShopMenu(int syncId, Inventory inv, SimpleContainer container, List<ShopOffer> offers, int closeCount) {
            super(MenuType.GENERIC_9x3, syncId, inv, container, 3);
            this.container = container;
            this.offers = offers;
            this.closeCount = closeCount;
        }

        @Override
        public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
            if (slotId >= 0 && slotId < 27) {
                for (ShopOffer offer : offers) {
                    if (offer.slot == slotId && offer.stock > 0) {
                        offer.stock--;
                        Item item = BuiltInRegistries.ITEM.getValue(Sushirpg.id(offer.itemId));
                        ItemStack reward = new ItemStack(item, 1);
                        if (!player.getInventory().add(reward) && player.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                            player.spawnAtLocation(sl, reward);
                        }
                        // Instant in-place refresh without closing the shop
                        container.setItem(offer.slot, buildDisplayStack(offer));
                        broadcastChanges();
                        boolean allBought = offers.stream().noneMatch(o -> o.stock > 0);
                        if (allBought && player instanceof ServerPlayer sp) {
                            sp.closeContainer();
                        }
                        break;
                    }
                }
                return;
            }
            if (clickType == ContainerInput.QUICK_MOVE) {
                return;
            }
            super.clicked(slotId, button, clickType, player);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public void removed(Player player) {
            super.removed(player);
            if (handledClose) return;
            handledClose = true;
            if (player instanceof ServerPlayer sp) {
                boolean hasRemaining = offers.stream().anyMatch(o -> o.stock > 0);
                if (hasRemaining) {
                    int nextCount = closeCount + 1;
                    if (nextCount == 1 || nextCount % 5 == 0) {
                        sp.sendSystemMessage(Component.literal(
                            "§e[NPC] §a§lSebastian §7> §fGrab all your §eStarter Gear §fbefore leaving!"
                        ));
                    }
                    var server = sp.level().getServer();
                    if (server != null) {
                        server.execute(() -> sp.openMenu(new SimpleMenuProvider(
                            (syncId, inv, p) -> new ShopMenu(syncId, inv, container, offers, nextCount),
                            Component.literal("§6§lSeb's Forge Shop")
                        )));
                    }
                } else {
                    sp.addTag("QUEST_1_COMPLETED");
                    com.sushifishpirate.sushirpg.quest.QuestManager.clearQuests(sp);
                    PENDING_DIALOGUES.add(new PendingDialogue(sp.getUUID(), 70));
                }
            }
        }
    }
}
