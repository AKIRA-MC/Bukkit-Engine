package fr.rhodless.bukkit.menu.button;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiConsumer;

/*
 * This file is part of AKIRA.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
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
    public ItemStack getItem(Player p0) {
        return this.item;
    }

    @Override
    public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
        player.closeInventory();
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
