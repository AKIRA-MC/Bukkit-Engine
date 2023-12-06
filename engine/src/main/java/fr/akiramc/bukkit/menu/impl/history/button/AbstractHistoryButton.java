package fr.akiramc.bukkit.menu.impl.history.button;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.shared.history.History;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.profile.Profile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public abstract class AbstractHistoryButton<T extends HistoryData> extends Button {

    private final Profile profile;
    private final T historyData;

}