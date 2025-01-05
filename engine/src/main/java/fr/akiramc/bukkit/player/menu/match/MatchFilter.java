package fr.akiramc.bukkit.player.menu.match;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.button.AbstractMatchButton;
import fr.akiramc.bukkit.player.menu.match.button.uhc.impl.MatchASButton;
import fr.akiramc.bukkit.player.menu.match.button.uhc.impl.MatchClassicButton;
import fr.akiramc.bukkit.player.menu.match.button.uhc.impl.MatchJJKButton;
import fr.akiramc.bukkit.player.menu.match.menu.AbstractMatchMenu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.allstars.MatchASMenu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.classic.MatchClassicMenu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.jjk.MatchJJKMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchAS;
import fr.akiramc.shared.match.defaults.MatchClassic;
import fr.akiramc.shared.match.defaults.MatchJJK;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum MatchFilter {
    ALL("matchhistory_filter_all", true, null, null, null, null, MatchData -> true),
    CLASSIC("UHC", false, "UHC", GameMode.UHC, MatchClassicButton.class, MatchClassicMenu.class, MatchData -> MatchData.getMatch() instanceof MatchClassic),
    JJK("Jujutsu Kaisen UHC", false, "JJK UHC", GameMode.JJK, MatchJJKButton.class, MatchJJKMenu.class, MatchData -> MatchData.getMatch() instanceof MatchJJK),
    ALL_STARS("All Stars UHC", false, "AS UHC", GameMode.ALL_STARS, MatchASButton.class, MatchASMenu.class, MatchData -> MatchData.getMatch() instanceof MatchAS);

    private final String name;
    private final boolean key;
    private final String smallName;
    private final GameMode gameMode;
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
}
