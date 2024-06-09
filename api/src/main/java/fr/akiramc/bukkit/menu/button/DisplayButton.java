package fr.akiramc.bukkit.menu.button;

import fr.akiramc.bukkit.menu.Button;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/**
 * Button that displays an item when clicked.
 */
public class DisplayButton extends Button {

    private final ItemStack itemStack;
    private final boolean cancel;

    public DisplayButton(ItemStack itemStack) {
        this.itemStack = itemStack;
        this.cancel = true;
    }

    @Override
    public ItemStack getItem(Player player) {
        if (this.itemStack == null) {
            return new ItemStack(Material.AIR);
        } else {
            return this.itemStack;
        }
    }

    @Override
    public boolean shouldCancel(Player player, ClickType clickType) {
        return this.cancel;
    }
}
