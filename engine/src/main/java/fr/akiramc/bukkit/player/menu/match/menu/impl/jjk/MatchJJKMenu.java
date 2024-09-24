package fr.akiramc.bukkit.player.menu.match.menu.impl.jjk;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCMenu;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchJJK;
import fr.akiramc.shared.match.profile.defaults.MatchJJKProfile;
import fr.akiramc.shared.profile.Profile;

import java.util.Map;

public class MatchJJKMenu extends MatchUHCMenu<MatchJJK, MatchJJKProfile> {
    public MatchJJKMenu(Menu oldMenu, Profile profile, MatchData<MatchJJK> matchData, MatchFilter filter) {
        super(oldMenu, profile, matchData, filter);
    }

    /*@Override
    public Map<String, String> getSubValues(MatchJJKProfile uhcProfile) {
        return Map.of(
                "Fléaux Maudits", String.valueOf(uhcProfile.getCursedSpiritsKills()),
                "Extensions reçues", String.valueOf(uhcProfile.getExtensionsReceived()),
                "Extensions données", String.valueOf(uhcProfile.getExtensionsGiven()),
                "Cadavres signalés", String.valueOf(uhcProfile.getCorpsesReported())
        );
    }*/
}
