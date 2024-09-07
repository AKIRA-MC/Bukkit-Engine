package fr.akiramc.bukkit.player.menu.history;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.player.menu.history.button.impl.HistoryAllStarsButton;
import fr.akiramc.bukkit.player.menu.history.button.impl.HistoryJJKButton;
import fr.akiramc.bukkit.player.menu.history.button.impl.HistoryWanoButton;
import fr.akiramc.bukkit.player.menu.history.menu.AbstractHistoryMenu;
import fr.akiramc.bukkit.player.menu.history.menu.impl.allstars.HistoryAllStarsMenu;
import fr.akiramc.bukkit.player.menu.history.menu.impl.jjk.HistoryJJKMenu;
import fr.akiramc.bukkit.player.menu.history.menu.impl.wano.HistoryWanoMenu;
import fr.akiramc.shared.history.History;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.defaults.HistoryAllStars;
import fr.akiramc.shared.history.defaults.HistoryJJK;
import fr.akiramc.shared.history.defaults.HistoryWano;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum HistoryFilter {
    ALL("Toutes les parties", null, null, historyData -> true),
    JJK("Jujutsu Kaisen UHC", HistoryJJKButton.class, HistoryJJKMenu.class, historyData -> historyData.getHistory() instanceof HistoryJJK),
    WANO("Wano", HistoryWanoButton.class, HistoryWanoMenu.class, historyData -> historyData.getHistory() instanceof HistoryWano),
    ALL_STARS("All Stars UHC", HistoryAllStarsButton.class, HistoryAllStarsMenu.class,
            historyData -> historyData.getHistory() instanceof HistoryAllStars);

    private final String name;
    private final Class<? extends AbstractHistoryButton<?>> buttonClass;
    private final Class<? extends AbstractHistoryMenu<?>> menuClass;
    private final Predicate<HistoryData<? extends History>> predicate;

    public HistoryFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @SneakyThrows
    public Button getButton(Menu oldMenu, Menu menu, Profile profile, HistoryData<?> historyData) {
        return buttonClass.getConstructor(Menu.class, Menu.class, Profile.class, HistoryData.class).newInstance(oldMenu, menu, profile, historyData);
    }

    @SneakyThrows
    public Menu getMenu(Menu oldMenu, Profile profile, HistoryData<?> historyData) {
        return menuClass.getConstructor(Menu.class, Profile.class, HistoryData.class).newInstance(oldMenu, profile, historyData);
    }
}
