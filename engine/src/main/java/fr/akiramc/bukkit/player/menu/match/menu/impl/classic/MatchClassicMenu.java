package fr.akiramc.bukkit.player.menu.match.menu.impl.classic;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.match.defaults.MatchClassic;
import fr.akiramc.shared.match.profile.defaults.MatchASProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;

public class MatchClassicMenu extends MatchUHCMenu<MatchClassic, MatchUHCProfile> {
    public MatchClassicMenu(Menu oldMenu, Profile profile, MatchData<MatchClassic> matchData, MatchFilter matchFilter) {
        super(oldMenu, profile, matchData, matchFilter);
    }
}
