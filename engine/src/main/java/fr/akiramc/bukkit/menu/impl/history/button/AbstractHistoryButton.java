package fr.akiramc.bukkit.menu.impl.history.button;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.impl.history.HistoryFilter;
import fr.akiramc.shared.history.History;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

@RequiredArgsConstructor
@Getter
public abstract class AbstractHistoryButton<T extends HistoryData> extends Button {

    private final Menu oldMenu;
    private final Profile profile;
    private final T historyData;
    private final HistoryFilter historyFilter;

    @Override
    public final void clicked(Player player, ClickType clickType) {
        if(historyFilter.getMenuClass() == null){
            return;
        }
        BukkitAPI.getMenuHandler().openMenu(player, historyFilter.getMenu(oldMenu, profile, historyData));
    }

    @Override
    public final void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
        super.clicked(player, slot, clickType, hotbarSlot);
    }
}