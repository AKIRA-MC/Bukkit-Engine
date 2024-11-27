package fr.akiramc.bukkit.menu.button;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/**
 * Button that goes back to the previous menu when clicked.
 */
public class BackButton extends Button {
    private final Menu back;

    public BackButton(Menu back) {
        this.back = back;
    }

    @Override
    public ItemStack getItem(final Player player) {
        final ItemBuilder item = new ItemBuilder(Material.ARROW).setName(CC.translate(player, "back"));
        return item.toItemStack();
    }

    @Override
    public void clicked(final Player player, final int i, final ClickType clickType, final int hb) {
        BukkitAPI.getMenuHandler().openMenu(player, this.back);
    }
}