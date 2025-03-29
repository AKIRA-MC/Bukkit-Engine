package fr.akiramc.bukkit.menu;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.bukkit.MenuListener;
import fr.akiramc.bukkit.menu.bukkit.MenuUpdateTask;
import lombok.Getter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class EngineMenuHandler implements MenuHandler {
    private final Map<UUID, Menu> openedMenus = new HashMap<>();
    private final BukkitEngine bukkitEngine;

    /**
     * Create an instance of MenuHandler with support for configuration
     *
     * @param bukkitEngine {@link BukkitEngine}
     */
    public EngineMenuHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        bukkitEngine.getServer().getPluginManager().registerEvents(new MenuListener(this), bukkitEngine);
        bukkitEngine.getServer().getScheduler().runTaskTimer(bukkitEngine, new MenuUpdateTask(this), 5L, 5L);
    }

    /**
     * Get the menu that is opened to the player by
     * their UniqueId
     *
     * @param player {@link Player}
     * @return {@link Menu} queried menu
     */
    public Menu getByPlayer(Player player) {
        return this.openedMenus.get(player.getUniqueId());
    }

    /**
     * Get the menu that is opened to the player by
     * their UniqueId
     *
     * @param player {@link Player}
     * @return {@link Menu} queried menu
     */
    @Override
    public Menu getByPlayer(UUID player) {
        return this.openedMenus.get(player);
    }

    @Override
    public void openMenu(Player player, Menu menu) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(bukkitEngine, () -> openMenu(player, menu));
            return;
        }

        openMenu(menu, player);
    }

    /**
     * Open the menu for the Player
     *
     * @param menu   The Menu player is supposed to get displayed
     * @param player Player viewing the menu
     */
    public void openMenu(Menu menu, Player player) {
        menu.setButtons(menu.getButtons(player));

        String title = menu.getTitle(player);

        int oldSize = menu.getSize() == -1 ? menu.size(menu.getButtons()) : menu.getSize();

        if (menu.isBordered()) {
            addBorderButtons(menu, oldSize);
        }

        Inventory inventory = null;

        int size = menu.getSize() == -1 ? menu.size(menu.getButtons()) : menu.getSize();
        boolean update = false;

        if (title.length() > 32) {
            title = title.substring(0, 32);
        }

        Menu previousMenu = openedMenus.get(player.getUniqueId());

        if (previousMenu != null && player.getOpenInventory() != null) {
            int previousSize = player.getOpenInventory().getTopInventory().getSize();

            if (previousSize == size && title.equals(player.getOpenInventory().getTitle())) {
                inventory = player.getOpenInventory().getTopInventory();
                update = true;
            } else {
                previousMenu.setClosedByMenu(true);
                previousMenu.onClose(player);

                openedMenus.remove(player.getUniqueId());
            }
        }

        InventoryType type = menu.getInventoryType();
        if (inventory == null) {
            if (type == null) {
                inventory = Bukkit.createInventory(player, size, title);
            } else {
                inventory = Bukkit.createInventory(player, type, title);
            }
        }
        inventory.setMaxStackSize(127);

        if (update) {
            Inventory temporaryInventory;
            if (type == null) {
                temporaryInventory = Bukkit.createInventory(player, inventory.getSize(), title);
            } else {
                temporaryInventory = Bukkit.createInventory(player, type, title);
            }
            temporaryInventory.setMaxStackSize(127);


            for (Map.Entry<Integer, Button> buttonEntry : menu.getButtons().entrySet()) {
                Button button = buttonEntry.getValue();
                boolean canClick = isOverrided(button);
                temporaryInventory.setItem(buttonEntry.getKey(), canClick ? button.getItem(player) : button.getUnClickableItem(player));
            }

            try {
                inventory.setContents(temporaryInventory.getContents());
                player.updateInventory();
            } catch (Exception ignored) {
            }
        } else {
            for (Map.Entry<Integer, Button> buttonEntry : menu.getButtons().entrySet()) {
                Button button = buttonEntry.getValue();
                boolean canClick = isOverrided(button);
                inventory.setItem(buttonEntry.getKey(), canClick ? button.getItem(player) : button.getUnClickableItem(player));
            }
            try {
                player.openInventory(inventory);
            } catch (Exception ignored) {
            }
        }

        openedMenus.put(player.getUniqueId(), menu);
        menu.onOpen(player);
    }

    public static boolean isOverrided(Button button) {
        boolean method1Overrided = false;
        boolean method2Overrided = false;

        try {
            Method method1 = button.getClass().getMethod("clicked", Player.class, ClickType.class);
            method1Overrided = method1.getDeclaringClass() != Button.class;
        } catch (NoSuchMethodException ignored) {
        }

        try {
            Method method2 = button.getClass().getMethod("clicked", Player.class, int.class, ClickType.class, int.class);
            method2Overrided = method2.getDeclaringClass() != Button.class;
        } catch (NoSuchMethodException ignored) {
        }

        return method1Overrided || method2Overrided;
    }

    public void addBorderButtons(Menu menu, int size) {
        int number = size >= 36 ? 36 : size >= 27 ? 27 : 18;

        for (int i = 0; i < 9; i++) {
            menu.getButtons().computeIfAbsent(i, k -> Button.placeholder());
        }

        menu.getButtons().put(9, Button.placeholder());
        menu.getButtons().put(17, Button.placeholder());

        if (number >= 27) {
            menu.getButtons().put(18, Button.placeholder());
            menu.getButtons().put(26, Button.placeholder());
        }

        if (number == 36) {
            menu.getButtons().put(27, Button.placeholder());
            menu.getButtons().put(35, Button.placeholder());
        }

        for (int i = number; i <= number + 8; i++) {
            menu.getButtons().computeIfAbsent(i, k -> Button.placeholder());
        }
    }
}
