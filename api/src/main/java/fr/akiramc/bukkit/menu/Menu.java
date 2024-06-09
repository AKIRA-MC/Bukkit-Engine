package fr.akiramc.bukkit.menu;

import fr.akiramc.bukkit.BukkitAPI;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

import java.util.HashMap;
import java.util.Map;

/**
 * Menu that can be opened by a player
 */
public abstract class Menu {
    protected boolean alreadyRequested = false;
    private Map<Integer, Button> buttons = new HashMap<>();
    private boolean autoUpdate = false;
    private boolean updateAfterClick = true;
    private boolean closedByMenu = false;
    private boolean openedByMenu = false;
    private boolean bordered = false;
    private boolean inventoryChanged = false;

    /**
     * Returns the size of buttons
     *
     * @param buttons {@link HashMap}
     * @return The amount of buttons
     */
    public int size(Map<Integer, Button> buttons) {
        int highest = 0;

        for (int buttonValue : buttons.keySet()) {
            if (buttonValue > highest) {
                highest = buttonValue;
            }
        }

        return (int) (Math.ceil((highest + 1) / 9D) * 9D);
    }

    /**
     * Opens the menu for the player
     *
     * @param player {@link Player} player viewing the menu
     */
    public void manualUpdate(Player player) {
        if (!player.isOnline() || !player.isValid() || player.isDead()) {
            return;
        }

        Menu openedMenu = BukkitAPI.getMenuHandler().getOpenedMenus().get(player.getUniqueId());
        if (openedMenu == null || !openedMenu.equals(this)) {
            return;
        }

        this.setOpenedByMenu(true);
        BukkitAPI.getMenuHandler().openMenu(player, this);
    }

    /**
     * Size of the inventory
     *
     * @return {@link Integer}
     */
    public int getSize() {
        return -1;
    }

    public int getSlot(int x, int y) {
        return ((9 * y) + x);
    }

    /**
     * Get menu's title
     *
     * @param player {@link Player} viewing the menu
     * @return {@link String} the title of the menu
     */
    public abstract String getTitle(Player player);

    /**
     * Get the type of inventory
     *
     * @return {@link InventoryType} the type of inventory
     */
    public InventoryType getInventoryType() {
        return null;
    }

    /**
     * Map of slots and buttons on that particular slot
     *
     * @param player {@link Player} player viewing the menu
     * @return {@link Map}
     */
    public abstract Map<Integer, Button> getButtons(Player player);

    /**
     * This method runs when the menu is opened
     *
     * @param player {@link Player} player viewing the menu
     */
    public void onOpen(Player player) {
    }

    /**
     * This method runs when the menu is closed
     *
     * @param player {@link Player} player viewing the menu
     */
    public void onClose(Player player) {
    }

    public Map<Integer, Button> getButtons() {
        return buttons;
    }

    public void setButtons(Map<Integer, Button> buttons) {
        this.buttons = buttons;
    }

    public boolean isAutoUpdate() {
        return autoUpdate;
    }

    public void setAutoUpdate(boolean autoUpdate) {
        this.autoUpdate = autoUpdate;
    }

    public boolean isUpdateAfterClick() {
        return updateAfterClick;
    }

    public void setUpdateAfterClick(boolean updateAfterClick) {
        this.updateAfterClick = updateAfterClick;
    }

    public boolean isClosedByMenu() {
        return closedByMenu;
    }

    public void setClosedByMenu(boolean closedByMenu) {
        this.closedByMenu = closedByMenu;
    }

    public boolean isOpenedByMenu() {
        return openedByMenu;
    }

    public void setOpenedByMenu(boolean openedByMenu) {
        this.openedByMenu = openedByMenu;
    }

    public boolean isBordered() {
        return bordered;
    }

    public void setBordered(boolean bordered) {
        this.bordered = bordered;
    }

    public boolean isInventoryChanged() {
        return inventoryChanged;
    }

    public void setInventoryChanged(boolean inventoryChanged) {
        this.inventoryChanged = inventoryChanged;
    }
}
