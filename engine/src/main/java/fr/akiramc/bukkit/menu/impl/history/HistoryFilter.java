package fr.akiramc.bukkit.menu.impl.history;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.menu.impl.history.button.list.UHCHistoryButton;
import fr.akiramc.shared.history.ClientHistory;
import fr.akiramc.shared.history.History;
import fr.akiramc.shared.history.defaults.UHCHistory;
import fr.akiramc.shared.history.list.ClientUHCHistory;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum HistoryFilter {

    UHC("UHC", UHCHistoryButton.class, history -> history instanceof UHCHistory),

    ;

    private final String name;
    private final Class<? extends AbstractHistoryButton<?>> buttonClass;
    private final Predicate<History> predicate;

    public HistoryFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @SneakyThrows
    public Button getButton(Profile profile, History history) {
        return buttonClass.getDeclaredConstructor(profile.getClass(), history.getClass()).newInstance(profile, history);
    }
}
