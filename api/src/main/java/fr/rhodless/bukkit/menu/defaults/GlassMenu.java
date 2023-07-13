package fr.rhodless.bukkit.menu.defaults;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.GlassButton;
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

public abstract class GlassMenu extends Menu {

    @Override
    public Map<Integer, Button> getButtons(Player paramPlayer) {

        final HashMap<Integer, Button> buttons = new HashMap<>(getAllButtons(paramPlayer));

        int size = getSize() == -1 ? size(buttons) : getSize();

        for (int i : new int[]{0, 1, 7, 8, 9, 17, size - 18, size - 10, size - 9, size - 8, size - 2, size - 1}) {
            buttons.put(i, new GlassButton(this.getGlassColor()));
        }

        return buttons;

    }

    public abstract int getGlassColor();

    public abstract Map<Integer, Button> getAllButtons(Player player);

}
