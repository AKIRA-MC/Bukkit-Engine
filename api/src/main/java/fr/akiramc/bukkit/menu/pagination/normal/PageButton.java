package fr.akiramc.bukkit.menu.pagination.normal;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.InventoryUpdate;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/**
 * Button that changes the page of a PaginatedMenu when clicked.
 */
public class PageButton extends Button {
    private final int mod;
    private final PaginatedMenu menu;
    private long lastClick = System.currentTimeMillis();

    public PageButton(final int mod, final PaginatedMenu menu) {
        this.mod = mod;
        this.menu = menu;
    }

    @Override
    public ItemStack getItem(final Player player) {
        ItemBuilder item = (this.mod > 0) ? new ItemBuilder(Heads.NEXT_PAGE.createItemStack(player))
                : new ItemBuilder(Heads.PREVIOUS_PAGE.createItemStack(player));
        if (this.hasNext(player)) {
            item.setName((this.mod > 0) ? "§6§l» §ePage Suivante" : "§6§l« §ePage Précédente");
        } else {
            item = new ItemBuilder(Material.AIR);
        }
        return item.toItemStack();
    }

    @Override
    public void clicked(final Player player, final int i, final ClickType clickType, final int hb) {
        if (System.currentTimeMillis() - lastClick < 100) {
            return;
        }

        lastClick = System.currentTimeMillis();
        if (this.hasNext(player) && menu.onChangePage(player, this.menu.getPage() + this.mod)) {
            this.menu.modPage(player, this.mod);
            InventoryUpdate.updateInventory(player, menu.getTitle(player));
            menu.onPostChangePage(player, this.menu.getPage() + this.mod);
        }
    }

    private boolean hasNext(final Player player) {
        final int pg = this.menu.getPage() + this.mod;
        return pg > 0 && this.menu.getPages(player) >= pg;
    }
}
