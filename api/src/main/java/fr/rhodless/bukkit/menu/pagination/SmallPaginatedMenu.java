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


public abstract class SmallPaginatedMenu extends Menu {
    private int page;
    private int glassColor;
    private Menu oldMenu;

    public SmallPaginatedMenu() {
        this.page = 1;
        this.setUpdateAfterClick(false);
    }

    @Override
    public String getTitle(final Player player) {
        return this.getPrePaginatedTitle(player) + " (" + this.page + "/" + this.getPages(player) + ")";
    }

    public void modPage(final Player player, final int mod) {
        this.page += mod;
        this.getButtons().clear();

        BukkitAPI.getMenuHandler().openMenu(player, this);
    }

    public int getPages(final Player player) {
        final int buttonAmount = this.getAllPagesButtons(player).size();
        if (buttonAmount == 0) {
            return 1;
        }
        return (int) Math.ceil(buttonAmount / 5D);
    }

    @Override
    public Map<Integer, Button> getButtons(final Player player) {
        int minIndex = (this.page - 1) * 5;
        int maxIndex = this.page * 5;
        HashMap<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 18, 19, 25, 26}) {
            buttons.put(i, new GlassButton(this.getGlassColor()));
        }

        buttons.put(21, new SmallPageButton(-1, this));
        buttons.put(23, new SmallPageButton(1, this));

        for (Map.Entry<Integer, Button> entry : this.getAllPagesButtons(player).entrySet()) {
            int ind = entry.getKey();
            if (ind >= minIndex && ind < maxIndex) {
                buttons.put(ind - (5 * (this.page - 1)) + 11, entry.getValue());
            }
        }

        Map<Integer, Button> global = this.getGlobalButtons(player);
        if (global != null) {
            buttons.putAll(global);
        }

        if (this.getOldMenu() != null) {
            buttons.put(22, new BackButton(this.getOldMenu()));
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
