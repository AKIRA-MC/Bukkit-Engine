package fr.akiramc.bukkit.player.menu.match.button.uhc.impl;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.button.uhc.MatchUHCButton;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchRole;
import fr.akiramc.shared.profile.Profile;

public class MatchRoleButton extends MatchUHCButton<MatchRole> {
    public MatchRoleButton(Menu oldMenu, Menu menu, Profile profile, MatchData<MatchRole> matchData, MatchFilter filter) {
        super(oldMenu, menu, profile, matchData, filter);
    }
}
