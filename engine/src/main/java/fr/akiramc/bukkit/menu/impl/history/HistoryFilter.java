package fr.akiramc.bukkit.menu.impl.history;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.menu.impl.history.button.list.HistoryJJKButton;
import fr.akiramc.bukkit.menu.impl.history.button.list.HistoryJumpForceButton;
import fr.akiramc.shared.history.ClientHistory;
import fr.akiramc.shared.history.data.ClientHistoryData;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.impl.ClientHistoryJJK;
import fr.akiramc.shared.history.impl.ClientHistoryJumpForce;
import fr.akiramc.shared.profile.Profile;
import lombok.*;

import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public enum HistoryFilter {

    ALL("Toutes les parties", null, historyData -> true),
    JJK("Jujutsu Kaisen UHC", HistoryJJKButton.class, historyData -> historyData.getHistory() instanceof ClientHistoryJJK),
    JUMP_FORCE("Jump Force", HistoryJumpForceButton.class, historyData -> historyData.getHistory() instanceof ClientHistoryJumpForce)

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
