package fr.akiramc.bukkit.player.menu.match.menu.impl.allstars;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.profile.Profile;

public class MatchASMenu extends MatchUHCMenu<MatchAS> {
    public MatchASMenu(Menu oldMenu, Profile profile, MatchData<MatchAS> matchData, MatchFilter matchFilter) {
        super(oldMenu, profile, matchData, matchFilter);
    }
}
