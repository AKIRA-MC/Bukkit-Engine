package fr.akiramc.bukkit.player.menu.statistics.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.statistics.RoleStatisticMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.statistics.defaults.list.WanoStatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class WanoStatisticMenu extends RoleStatisticMenu {
    public WanoStatisticMenu(int season, String playerName, Menu oldMenu, StatisticModel statisticModel, GameMode gameMode) {
        super(season, playerName, oldMenu, statisticModel, gameMode);
    }

    @Override
    public boolean hasSeasonZero() {
        return false;
    }

    @Override
    public List<Button> getRolesOtherButtons(Player player) {
        List<Button> toReturn = new ArrayList<>();

        WanoStatisticData wanoData = this.getStatistic();

        toReturn.add(new WanoStatisticButton(wanoData));

        return toReturn;
    }

    @Override
    public WanoStatisticData getStatistic() {
        return statisticModel.getRoleWanoData(season);
    }

    @RequiredArgsConstructor
    private static class WanoStatisticButton extends Button {
        private final WanoStatisticData wanoStats;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXP_BOTTLE).setName("§6§lStatistiques Wano").setLore(
                    " ",
                    "§8┃ Statistiques:",
                    " §8» §cAucune statistique",
                    " "
            ).toItemStack();
        }
    }
}
