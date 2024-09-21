package fr.akiramc.bukkit.player.menu.match.button.uhc.impl;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.button.uhc.MatchUHCButton;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.profile.Profile;

public class MatchASButton extends MatchUHCButton<MatchAS> {
    public MatchASButton(Menu oldMenu, Menu menu, Profile profile, MatchData<MatchAS> matchData, MatchFilter filter) {
        super(oldMenu, menu, profile, matchData, filter);
    }
}
