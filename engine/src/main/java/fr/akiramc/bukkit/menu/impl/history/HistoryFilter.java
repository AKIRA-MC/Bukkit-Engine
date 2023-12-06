package fr.akiramc.bukkit.menu.impl.history;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.menu.impl.history.button.list.UHCHistoryButton;
import fr.akiramc.shared.history.ClientHistory;
import fr.akiramc.shared.history.data.ClientHistoryData;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.defaults.UHCHistory;
import fr.akiramc.shared.history.impl.ClientUHCHistory;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum HistoryFilter {

    UHC("UHC", UHCHistoryButton.class, historyData -> historyData.getHistory() instanceof ClientUHCHistory),

    ;

    private final String name;
    private final Class<? extends AbstractHistoryButton<?>> buttonClass;
    private final Predicate<HistoryData<? extends ClientHistory>> predicate;

    public HistoryFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @SneakyThrows
    public Button getButton(Profile profile, ClientHistoryData<?> historyData) {
        return buttonClass.getConstructor(profile.getClass(), ClientHistoryData.class).newInstance(profile, historyData);
    }
}
