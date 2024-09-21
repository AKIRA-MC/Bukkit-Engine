package fr.akiramc.bukkit.player.menu.match.menu.impl.jjk;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchJJK;
import fr.akiramc.shared.profile.Profile;

public class MatchJJKMenu extends MatchUHCMenu<MatchJJK> {
    public MatchJJKMenu(Menu oldMenu, Profile profile, MatchData<MatchJJK> matchData, MatchFilter filter) {
        super(oldMenu, profile, matchData, filter);
    }
}
