package fr.akiramc.bukkit.lootboxes.inventory;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.lootboxes.data.OwnedLootbox;
import fr.akiramc.bukkit.lootboxes.entity.LootboxEntity;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;

public class LootboxConfirmInventory extends ConfirmationMenu {

    public LootboxConfirmInventory(ItemStack display, Menu oldMenu, LootboxEntity lootboxEntity, OwnedLootbox selectedLootbox) {
        super("Confirmation d'ouverture", display, oldMenu, player -> {
            Bukkit.broadcastMessage("player " + player.getName() + " confirmed opening " + selectedLootbox.getType());
            BukkitEngine.getInstance().getLootboxHandler().openLootbox(lootboxEntity, selectedLootbox.getType(), player);
        });
    }
}
