package fr.rhodless.bukkit.menu.pagination;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.button.GlassButton;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/*
 * This file is part of AKIRA.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */


public abstract class PaginatedMenu extends Menu {
    private int page;
    private int glassColor;
    private Menu oldMenu;

    public PaginatedMenu() {
        this.page = 1;
        this.setUpdateAfterClick(false);
    }

    @Override
    public String getTitle(final Player player) {
        return this.getPrePaginatedTitle(player) + " (" + this.page + "/" + this.getPages(player) + ")";
    }

    public final void modPage(final Player player, final int mod) {
        this.page += mod;
        this.getButtons().clear();

        BukkitAPI.getMenuHandler().openMenu(player, this);
    }

    public final int getPages(final Player player) {
        final int buttonAmount = this.getAllPagesButtons(player).size();
        if (buttonAmount == 0) {
            return 1;
        }
        return (int) Math.ceil(buttonAmount / 15D);
    }

    @Override
    public final Map<Integer, Button> getButtons(final Player player) {
        int minIndex = (this.page - 1) * 15;
        int maxIndex = this.page * 15;
        HashMap<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 27, 35, 36, 37, 43, 44}) {
            buttons.put(i, new GlassButton(this.getGlassColor()));
        }

        buttons.put(39, new PageButton(-1, this));
        buttons.put(41, new PageButton(1, this));

        for (Map.Entry<Integer, Button> entry : this.getAllPagesButtons(player).entrySet()) {
            int ind = entry.getKey();
            if (ind >= minIndex && ind < maxIndex) {
                ind -= (15 * (this.page - 1)) - 11;

                if (ind > 15 && ind <= 20) {
                    ind += 4;
                } else if (ind > 20 && ind <= 25) {
                    ind += 8;
                }
                buttons.put(ind, entry.getValue());
            }
        }

        Map<Integer, Button> global = this.getGlobalButtons(player);
        if (global != null) {
            buttons.putAll(global);
        }

        if (this.getOldMenu() != null) {
            buttons.put(40, new BackButton(this.getOldMenu()));
        }

        return buttons;
    }

    public Map<Integer, Button> getGlobalButtons(final Player player) {
        return null;
    }

    public abstract String getPrePaginatedTitle(final Player p0);

    public abstract Map<Integer, Button> getAllPagesButtons(final Player p0);

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getGlassColor() {
        return glassColor;
    }

    public void setGlassColor(int glassColor) {
        this.glassColor = glassColor;
    }

    public Menu getOldMenu() {
        return oldMenu;
    }

    public void setOldMenu(Menu oldMenu) {
        this.oldMenu = oldMenu;
    }
}
