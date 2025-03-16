package fr.akiramc.bukkit.player.menu.match;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.button.AbstractMatchButton;
import fr.akiramc.bukkit.player.menu.match.button.uhc.impl.MatchClassicButton;
import fr.akiramc.bukkit.player.menu.match.button.uhc.impl.MatchRoleButton;
import fr.akiramc.bukkit.player.menu.match.menu.AbstractMatchMenu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.role.MatchRoleMenu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.classic.MatchClassicMenu;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchClassic;
import fr.akiramc.shared.match.defaults.MatchRole;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum MatchFilter {
    CLASSIC( MatchClassicButton.class, MatchClassicMenu.class, matchData -> matchData.getMatch() instanceof MatchClassic),
    ROLE(MatchRoleButton.class, MatchRoleMenu.class, matchData -> matchData.getMatch() instanceof MatchRole);

    private final Class<? extends AbstractMatchButton<?>> buttonClass;
    private final Class<? extends AbstractMatchMenu<?>> menuClass;
    private final Predicate<MatchData<? extends Match>> predicate;

    public MatchFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @SneakyThrows
    public AbstractMatchButton getButton(Menu oldMenu, Menu menu, Profile profile, MatchData<?> MatchData) {
        return buttonClass.getConstructor(Menu.class, Menu.class, Profile.class, MatchData.class, this.getClass())
                .newInstance(oldMenu, menu, profile, MatchData, this);
    }

    @SneakyThrows
    public AbstractMatchMenu getMenu(Menu oldMenu, Profile profile, MatchData<?> MatchData) {
        return menuClass.getConstructor(Menu.class, Profile.class, MatchData.class, this.getClass())
                .newInstance(oldMenu, profile, MatchData, this);
    }

    public static MatchFilter getByPredicate(MatchData<? extends Match> matchData) {
        for (MatchFilter filter : values()) {
            if (filter.getPredicate().test(matchData)) {
                return filter;
            }
        }
        return null;
    }
}
