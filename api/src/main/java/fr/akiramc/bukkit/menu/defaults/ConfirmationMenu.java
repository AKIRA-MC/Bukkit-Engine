package fr.akiramc.bukkit.menu.defaults;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Menu that asks for confirmation before executing an action.
 */
public class ConfirmationMenu extends Menu {
    private final String title;
    private final ItemStack displayItem;
    private final Menu oldMenu;
    private final Consumer<Player> action;

    public ConfirmationMenu(String title, ItemStack displayItem, Menu oldMenu, Consumer<Player> action) {
        this.title = title;
        this.displayItem = displayItem;
        this.oldMenu = oldMenu;
        this.action = action;
    }

    @Override
    public String getTitle(Player player) {
        return title;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{0, 9, 18, 8, 17, 26}) {
            buttons.put(i, new GlassButton(15));
        }

        for (int i : new int[]{1, 2, 3, 10, 12, 19, 20, 21}) {
            buttons.put(i, new GlassButton(5));
        }

        for (int i : new int[]{5, 6, 7, 14, 16, 23, 24, 25}) {
            buttons.put(i, new GlassButton(14));
        }

        buttons.put(11, new ValidateButton());
        buttons.put(15, new CancelButton());

        if (displayItem != null) {
            buttons.put(13, new InformationButton());
        }
        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class ValidateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName(CC.translate(player, "validate")).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            player.closeInventory();
            action.accept(player);
        }
    }

    private class CancelButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.RED_FORWARD.createItemStack(player)).setName(CC.translate(player, "cancel")).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }

    private class InformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = displayItem.getItemMeta().getLore();
            String lastLine = lore.get(lore.size() - 1);
            lastLine = lastLine.replace("§6§l» §e", "§4§l» §c§m");
            lore.set(lore.size() - 1, lastLine);

            return new ItemBuilder(displayItem).setLore(lore).toItemStack();
        }
    }
}
