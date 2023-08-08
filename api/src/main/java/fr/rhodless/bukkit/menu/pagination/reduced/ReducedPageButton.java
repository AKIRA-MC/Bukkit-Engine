package fr.rhodless.bukkit.menu.pagination.reduced;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.bukkit.util.nms.InventoryUpdate;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/*
 * This file is part of AKIRA.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */


public class ReducedPageButton extends Button {
    private final int mod;
    private final ReducedPaginatedMenu menu;

    public ReducedPageButton(final int mod, final ReducedPaginatedMenu menu) {
        this.mod = mod;
        this.menu = menu;
    }

    @Override
    public ItemStack getItem(final Player player) {
        ItemBuilder item = (this.mod > 0) ? new ItemBuilder(Heads.NEXT_PAGE.toItemStack()) : new ItemBuilder(Heads.PREVIOUS_PAGE.toItemStack());
        if (this.hasNext(player)) {
            item.setName((this.mod > 0) ? "§6§l» §fPage suivante" : "§8« §fPage précédente");
        } else {
            item = new ItemBuilder(Material.AIR);
        }
        return item.toItemStack();
    }

    @Override
    public void clicked(final Player player, final int i, final ClickType clickType, final int hb) {
        if (this.hasNext(player)) {
            this.menu.modPage(player, this.mod);
            Button.playNeutral(player);
            InventoryUpdate.updateInventory(player, menu.getTitle(player));
        }
    }

    private boolean hasNext(final Player player) {
        final int pg = this.menu.getPage() + this.mod;
        return pg > 0 && this.menu.getPages(player) >= pg;
    }
}
