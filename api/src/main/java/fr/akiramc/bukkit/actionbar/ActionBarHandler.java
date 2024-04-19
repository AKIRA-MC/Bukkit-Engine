package fr.akiramc.bukkit.actionbar;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface ActionBarHandler {
    void addActionBarValue(Player player, ActionBarValue actionBarValue);

    void removeActionBarValue(Player player, String id);

    Collection<ActionBarValue> getActionBarValues(Player player);

    String getFinalRender(Player player);

    void startActionBarTask();
}
