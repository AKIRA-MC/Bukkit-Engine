package fr.akiramc.bukkit.menu.bukkit;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.EngineMenuHandler;
import fr.akiramc.bukkit.menu.Menu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

@RequiredArgsConstructor
public class MenuListener implements Listener {
    private final EngineMenuHandler instance;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onButtonPress(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        Menu openMenu = instance.getOpenedMenus().get(player.getUniqueId());

        if (openMenu == null) {
            return;
        }

        if (event.getSlot() != event.getRawSlot()) {
            if ((event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT)) {
                event.setCancelled(true);
            }
            return;
        }

        if (openMenu.getButtons().containsKey(event.getSlot())) {
            Button button = openMenu.getButtons().get(event.getSlot());
            boolean cancel = button.shouldCancel(player, event.getClick());

            if (!cancel && (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT)) {
                event.setCancelled(true);

                if (event.getCurrentItem() != null) {
                    player.getInventory().addItem(event.getCurrentItem());
                }
            } else {
                event.setCancelled(cancel);
            }

            openMenu.setInventoryChanged(true);
            if (event.getClick() != ClickType.DOUBLE_CLICK) {
                button.clicked(player, event.getClick());
                button.clicked(player, event.getSlot(), event.getClick(), event.getHotbarButton());
            }

            if (instance.getOpenedMenus().containsKey(player.getUniqueId())) {
                Menu newMenu = instance.getOpenedMenus().get(player.getUniqueId());

                if (newMenu == openMenu) {
                    boolean buttonUpdate = button.shouldUpdate(player, event.getClick()) || newMenu.isUpdateAfterClick();

                    if (buttonUpdate) {
                        openMenu.setClosedByMenu(true);
                        instance.openMenu(openMenu, player);
                    }
                }
            } else if (button.shouldUpdate(player, event.getClick())) {
                openMenu.setClosedByMenu(true);
                instance.openMenu(openMenu, player);
            }

            if (event.isCancelled()) {
                Bukkit.getScheduler().runTaskLater(instance.getBukkitEngine(), player::updateInventory, 1L);
            }
        } else {
            if (event.getCurrentItem() != null) {
                event.setCancelled(true);
            }

            if ((event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Menu openMenu = instance.getOpenedMenus().get(player.getUniqueId());

        if (openMenu != null) {
            openMenu.onClose(player);

            instance.getOpenedMenus().remove(player.getUniqueId());
        }
    }

}