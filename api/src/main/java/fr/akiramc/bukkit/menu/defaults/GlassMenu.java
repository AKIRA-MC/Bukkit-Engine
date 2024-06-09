package fr.akiramc.bukkit.menu.defaults;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Menu that displays a glass pane around
 */
public abstract class GlassMenu extends Menu {

    @Override
    public Map<Integer, Button> getButtons(Player player) {

        final HashMap<Integer, Button> buttons = new HashMap<>(getAllButtons(player));
        int size = getSize() == -1 ? size(buttons) : getSize();

        for (int i : new int[]{0, 1, 7, 8, 9, 17, size - 18, size - 10, size - 9, size - 8, size - 2, size - 1}) {
            if (!buttons.containsKey(i)) {
                buttons.put(i, new GlassButton(this.getGlassColor()));
            }
        }

        return buttons;

    }

    public int getGlassColor() {
        return 15;
    }

    public abstract Map<Integer, Button> getAllButtons(Player player);

}
