package fr.akiramc.bukkit.lootboxes.inventory;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.lootboxes.data.LootboxType;
import fr.akiramc.bukkit.lootboxes.data.OwnedLootbox;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntity;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.big.BigPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LootboxInventory extends BigPaginatedMenu {

    private final LootboxEntity entity;

    public LootboxInventory(LootboxEntity entity) {
        this.entity = entity;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Mes lootboxes";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        // TODO: get from profile

        Set<OwnedLootbox> lootboxes = new HashSet<>();
        lootboxes.add(new OwnedLootbox(LootboxType.GOLD, System.currentTimeMillis()));
        lootboxes.add(new OwnedLootbox(LootboxType.GOLD, System.currentTimeMillis()));
        lootboxes.add(new OwnedLootbox(LootboxType.FABULOUS, System.currentTimeMillis()));

        for (OwnedLootbox lootbox : lootboxes) {
            buttons.put(buttons.size(), new LootboxButton(this.entity, lootbox, this));
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 6;
    }

    @Override
    public int getSize() {
        return 6 * 9;
    }

    private static class LootboxButton extends Button {

        private static final String ITEM_LORE =
                """
                §7Ouvre cette lootbox pour obtenir
                §7d'incroyables récompenses.
                
                §8Taux de chance:
                 §f▪ Rare: §9%rare_chance%
                 §f▪ Epique: §d%epic_chance%
                 §f▪ Légendaire: §6%legendary_chance%
                
                §fReçue le: §b%receive_date%
                
                §6§l» §eClique pour ouvrir
                """;

        private final LootboxEntity entity;
        private final OwnedLootbox lootbox;
        private final Menu parentMenu;

        private LootboxButton(LootboxEntity entity, OwnedLootbox lootbox, Menu parentMenu) {
            this.entity = entity;
            this.lootbox = lootbox;
            this.parentMenu = parentMenu;
        }

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder item = new ItemBuilder(lootbox.getType().getIcon());

            String lore = ITEM_LORE;
            lore = lore.replaceAll("%rare_chance%", "48.8%");
            lore = lore.replaceAll("%epic_chance%", "36.4%");
            lore = lore.replaceAll("%legendary_chance%", "14.8%");
            lore = lore.replaceAll("%receive_date%", "27/02/25");

            item.setLore(lore.split("\n"));

            return item.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();
            BukkitAPI.getMenuHandler().openMenu(player, new LootboxConfirmInventory(this.getItem(player), parentMenu, entity, lootbox));
        }
    }

}
