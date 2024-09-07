package fr.akiramc.bukkit.player.menu.history.button;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.history.HistoryFilter;
import fr.akiramc.bukkit.player.menu.history.menu.AbstractHistoryMenu;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

@RequiredArgsConstructor
@Getter
public abstract class AbstractHistoryButton<T extends HistoryData> extends Button {
    protected final Menu oldMenu;
    protected final Menu menu;
    protected final Profile profile;
    protected final T historyData;
    protected final HistoryFilter historyFilter;

    @Override
    public final void clicked(Player player, ClickType clickType) {
        if (historyFilter.getMenuClass() == null) {
            return;
        }

        if (menu instanceof AbstractHistoryMenu<?>) {
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, historyFilter.getMenu(oldMenu, profile, historyData));
    }

    @Override
    public final void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
    }
}