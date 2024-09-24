package fr.akiramc.bukkit.player.menu.match.menu.impl.allstars;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.match.profile.defaults.MatchASProfile;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;

public class MatchASMenu extends MatchUHCMenu<MatchAS, MatchASProfile> {
    public MatchASMenu(Menu oldMenu, Profile profile, MatchData<MatchAS> matchData, MatchFilter matchFilter) {
        super(oldMenu, profile, matchData, matchFilter);
    }

    @Override
    public boolean hideKills(Player player, MatchASProfile uhcProfile) {
        return uhcProfile.getRoleName().contains("Eren") && !player.getUniqueId().equals(uhcProfile.getUniqueId());
    }
}
