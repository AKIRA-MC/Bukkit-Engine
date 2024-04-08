package fr.akiramc.bukkit.player.menu.history.menu;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public abstract class AbstractHistoryMenu<T extends HistoryData> extends PaginatedMenu {
    protected final Menu oldMenu;
    protected final Profile profile;
    protected final T historyData;

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }
}
