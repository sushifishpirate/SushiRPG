package com.sushifishpirate.sushirpg.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/**
 * 3-Row Chest GUI for Story Quest Log (Chapters & Quests), opened with 'L'.
 */
public final class QuestLogMenu {

    public static final String STATUS_COMPLETED = "§a§lCOMPLETED";
    public static final String STATUS_LOCKED = "§c§lLOCKED";
    public static final String STATUS_PENDING = "§e§lPENDING";

    private QuestLogMenu() {}

    public static void openMain(ServerPlayer player) {
        openPage(player, 0);
    }

    public static void openPage(ServerPlayer player, int page) {
        String title = switch (page) {
            case 1 -> "§6§lQuest Log §7» §eChapter 1";
            case 2 -> "§6§lQuest Log §7» §eChapter 2";
            default -> "§6§lStory Quest Log";
        };
        player.openMenu(new SimpleMenuProvider(
            (syncId, inv, p) -> new ReadOnlyQuestMenu(syncId, inv, player, page),
            Component.literal(title)
        ));
    }

    private static final class ReadOnlyQuestMenu extends ChestMenu {
        private final ServerPlayer serverPlayer;
        private final int page;

        ReadOnlyQuestMenu(int syncId, Inventory inv, ServerPlayer player, int page) {
            super(MenuType.GENERIC_9x3, syncId, inv, buildContainer(player, page), 3);
            this.serverPlayer = player;
            this.page = page;
        }

        @Override
        public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
            if (slotId >= 0 && slotId < 27) {
                if (page == 0) {
                    if (slotId == 12) { // Slot 13 (1-based): Chapter 1
                        openPage(serverPlayer, 1);
                    } else if (slotId == 14) { // Slot 15 (1-based): Chapter 2
                        Set<String> tags = serverPlayer.entityTags();
                        boolean ch1Done = tags.contains("ADAM_QUEST_1_COMPLETED") && tags.contains("SEBASTIAN_QUEST_1_COMPLETED");
                        if (ch1Done) {
                            openPage(serverPlayer, 2);
                        }
                    }
                } else if (slotId == 22) { // Back button
                    openPage(serverPlayer, 0);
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
    }

    private static Item mcItem(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(id));
    }

    private static SimpleContainer buildContainer(ServerPlayer player, int page) {
        SimpleContainer c = new SimpleContainer(27);
        ItemStack filler = new ItemStack(mcItem("gray_stained_glass_pane"));
        filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
        for (int i = 0; i < 27; i++) {
            c.setItem(i, filler.copy());
        }

        Set<String> tags = player.entityTags();
        boolean q1Done = tags.contains("A_NEW_BEGINNING_COMPLETED");
        boolean ch1Done = q1Done;

        if (page == 0) {
            // Slot 13 (index 12): Chapter 1
            ItemStack ch1 = makeChapterItem(
                "§6§lChapter 1: §fThe Awakening",
                ch1Done,
                false,
                List.of("§7Begin your journey in Valehart", "§7with Adam and Sebastian.")
            );
            c.setItem(12, ch1);

            // Slot 15 (index 14): Chapter 2
            ItemStack ch2 = makeChapterItem(
                "§6§lChapter 2: §fComing Soon",
                false,
                !ch1Done,
                List.of("§7Complete Chapter 1 to unlock", "§7the next chapter.")
            );
            c.setItem(14, ch2);
        } else if (page == 1) {
            // Quest 1: A New Beginning (Adam + Sebastian)
            String q1Status = q1Done ? STATUS_COMPLETED : STATUS_PENDING;
            Item q1Dye = mcItem(q1Done ? "lime_dye" : "gray_dye");
            c.setItem(11, makeQuestItem(
                q1Dye,
                "§f§lA New Beginning",
                List.of(
                    "Speak with Adam, The Guide,",
                    "and meet Sebastian in Valehart."
                ),
                q1Status
            ));

            // Quest 2: Coming Soon
            c.setItem(15, makeQuestItem(
                mcItem("red_dye"),
                "§c§lComing Soon",
                List.of(
                    "More quests in Chapter 1",
                    "are currently in development."
                ),
                STATUS_LOCKED
            ));

            c.setItem(22, makeBackButton());
        } else if (page == 2) {
            c.setItem(13, makeQuestItem(
                mcItem("red_dye"),
                "§c§lChapter 2 — Coming Soon",
                List.of(
                    "New story quests are",
                    "currently in development."
                ),
                STATUS_LOCKED
            ));
            c.setItem(22, makeBackButton());
        }

        return c;
    }

    private static ItemStack makeChapterItem(String title, boolean completed, boolean locked, List<String> loreLines) {
        ItemStack stack = new ItemStack(Items.WRITABLE_BOOK);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(title));
        if (completed) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal(""));
        for (String line : loreLines) {
            lore.add(Component.literal(line));
        }
        lore.add(Component.literal(""));
        lore.add(Component.literal(completed ? STATUS_COMPLETED : (locked ? STATUS_LOCKED : STATUS_PENDING)));
        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    /**
     * Builds a quest dye item using {QuestLoreLine1..N} + {QuestStatus} format.
     */
    private static ItemStack makeQuestItem(Item dye, String title, List<String> questLoreLines, String questStatus) {
        ItemStack stack = new ItemStack(dye);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(title));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal(""));
        for (String line : questLoreLines) {
            lore.add(Component.literal("§7" + line));
        }
        lore.add(Component.literal(""));
        lore.add(Component.literal(questStatus));
        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private static ItemStack makeBackButton() {
        ItemStack back = new ItemStack(Items.ARROW);
        back.set(DataComponents.CUSTOM_NAME, Component.literal("§c« Back"));
        return back;
    }
}
