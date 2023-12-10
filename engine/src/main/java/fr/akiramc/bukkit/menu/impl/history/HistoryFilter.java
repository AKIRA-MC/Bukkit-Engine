package fr.akiramc.bukkit.menu.impl.history;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.menu.impl.history.button.impl.HistoryJJKButton;
import fr.akiramc.bukkit.menu.impl.history.button.impl.HistoryJumpForceButton;
import fr.akiramc.bukkit.menu.impl.history.menu.AbstractHistoryMenu;
import fr.akiramc.bukkit.menu.impl.history.menu.impl.jjk.HistoryJJKMenu;
import fr.akiramc.shared.history.History;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.defaults.HistoryJJK;
import fr.akiramc.shared.history.defaults.HistoryJumpForce;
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
    //JUMP_FORCE("Jump Force", HistoryJumpForceButton.class, null, historyData -> historyData.getHistory() instanceof HistoryJumpForce);

    ;

    private final String name;
    private final Class<? extends AbstractHistoryButton<?>> buttonClass;
    private final Class<? extends AbstractHistoryMenu<?>> menuClass;
    private final Predicate<HistoryData<? extends History>> predicate;

    public HistoryFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @SneakyThrows
    public Button getButton(Menu oldMenu, Profile profile, HistoryData<?> historyData) {
        return buttonClass.getConstructor(Menu.class, Profile.class, HistoryData.class).newInstance(oldMenu, profile, historyData);
    }

    @SneakyThrows
    public Menu getMenu(Menu oldMenu, Profile profile, HistoryData<?> historyData) {
        return menuClass.getConstructor(Menu.class, Profile.class, HistoryData.class).newInstance(oldMenu, profile, historyData);
    }
}
