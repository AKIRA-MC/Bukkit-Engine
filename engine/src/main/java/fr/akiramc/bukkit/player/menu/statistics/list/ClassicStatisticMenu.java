package fr.akiramc.bukkit.player.menu.statistics.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.statistics.AbstractStatisticMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.shared.statistics.defaults.list.UHCStatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import org.bukkit.entity.Player;

import java.util.List;

public class ClassicStatisticMenu extends AbstractStatisticMenu {
    public ClassicStatisticMenu(int season, String playerName, Menu oldMenu, StatisticModel statisticModel, GameMode gameMode) {
        super(season, playerName, oldMenu, statisticModel, gameMode);
    }

    @Override
    public boolean hasSeasonZero() {
        return false;
    }

    @Override
    public List<Button> getOtherButtons(Player player) {
        return List.of();
    }

    @Override
    public UHCStatisticData getStatistic() {
        return statisticModel.getClassicData(season);
    }
}
