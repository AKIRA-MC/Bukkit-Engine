package fr.akiramc.bukkit.player.menu.match.button.uhc.impl;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.button.uhc.MatchUHCButton;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.match.defaults.MatchClassic;
import fr.akiramc.shared.profile.Profile;

public class MatchClassicButton extends MatchUHCButton<MatchClassic> {
    public MatchClassicButton(Menu oldMenu, Menu menu, Profile profile, MatchData<MatchClassic> matchData, MatchFilter filter) {
        super(oldMenu, menu, profile, matchData, filter);
    }
}
