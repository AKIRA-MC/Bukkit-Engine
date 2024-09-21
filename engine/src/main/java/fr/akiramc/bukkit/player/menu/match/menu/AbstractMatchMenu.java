package fr.akiramc.bukkit.player.menu.match.menu;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public abstract class AbstractMatchMenu<T extends Match> extends PaginatedMenu {
    protected final Menu oldMenu;
    protected final Profile profile;
    protected final MatchData<T> matchData;
    protected final MatchFilter matchFilter;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }
}
