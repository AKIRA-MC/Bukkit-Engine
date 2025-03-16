package fr.akiramc.bukkit.player.menu.match.menu.impl.role;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchRole;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;

public class MatchRoleMenu extends MatchUHCMenu<MatchRole, MatchRoleProfile> {
    public MatchRoleMenu(Menu oldMenu, Profile profile, MatchData<MatchRole> matchData, MatchFilter matchFilter) {
        super(oldMenu, profile, matchData, matchFilter);
    }

    @Override
    public boolean hideKills(Player player, MatchRoleProfile uhcProfile) {
        return uhcProfile.getRoleName().contains("Eren") && !player.getUniqueId().equals(uhcProfile.getUniqueId());
    }
}
