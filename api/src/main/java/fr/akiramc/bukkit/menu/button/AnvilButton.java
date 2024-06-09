package fr.akiramc.bukkit.menu.button;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.anvil.AnvilGUI;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiConsumer;

/**
 * Button that opens an Anvil GUI when clicked.
 */
public class AnvilButton extends Button {
    private final ItemStack item;
    private final String menuName, initialText;
    private final BiConsumer<Player, String> action;

    public AnvilButton(ItemStack item, String menuName, String initialText, BiConsumer<Player, String> action) {
        this.item = item;
        this.menuName = menuName;
        this.initialText = initialText;
        this.action = action;
    }

    @Override
    public ItemStack getItem(Player player) {
        return this.item;
    }

    @Override
    public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
        new AnvilGUI.Builder()
                .onComplete((p, text) -> {
                    action.accept(p, text);
                    return AnvilGUI.Response.close();
                })
                .title(menuName)
                .text(this.initialText)
                .plugin(BukkitAPI.getPlugin())
                .open(player);
    }
}
