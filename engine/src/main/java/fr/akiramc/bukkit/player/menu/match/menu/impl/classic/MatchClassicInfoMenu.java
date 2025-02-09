package fr.akiramc.bukkit.player.menu.match.menu.impl.classic;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCInfoMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchClassic;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;

import java.util.Map;
import java.util.UUID;

public class MatchClassicInfoMenu extends MatchUHCInfoMenu {
    public MatchClassicInfoMenu(Menu oldMenu, Map<UUID, String> usernames, MatchData<MatchClassic> matchData, MatchUHCProfile matchUHCProfile) {
        super(oldMenu, usernames, matchData, matchUHCProfile);
    }
}
