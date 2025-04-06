package fr.akiramc.bukkit.menu.pagination.big;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.util.chat.CC;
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
    private final BigPaginatedMenu menu;
    private long lastClick = System.currentTimeMillis();

    public PageButton(final int mod, final BigPaginatedMenu menu) {
        this.mod = mod;
        this.menu = menu;
    }

    @Override
    public ItemStack getItem(final Player player) {
        ItemBuilder item = (this.mod > 0) ? new ItemBuilder(Heads.NEXT_PAGE.createItemStack(player))
                : new ItemBuilder(Heads.PREVIOUS_PAGE.createItemStack(player));
        if (this.hasNext(player)) {
            int page = this.menu.getPage() + this.mod;
            int totalPages = this.menu.getPages(player);
            item.setName((this.mod > 0) ? CC.translate(player, "next_page", String.valueOf(page), String.valueOf(totalPages)) :
                    CC.translate(player, "previous_page", String.valueOf(page), String.valueOf(totalPages)));
        } else {
            item = new ItemBuilder(Material.AIR);
        }
        return item.toItemStack();
    }

    @Override
    public void clicked(final Player player, final int i, final ClickType clickType, final int hb) {
        lastClick = System.currentTimeMillis();
        if (this.hasNext(player) && menu.onChangePage(player, this.menu.getPage() + this.mod)) {
            this.menu.modPage(player, this.mod);
            InventoryUpdate.updateInventory(player, menu.getTitle(player));
            menu.onPostChangePage(player, this.menu.getPage());
        }
    }

    private boolean hasNext(final Player player) {
        final int pg = this.menu.getPage() + this.mod;
        return pg > 0 && this.menu.getPages(player) >= pg;
    }
}
