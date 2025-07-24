package fr.akiramc.bukkit.player.menu.statistics.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.statistics.RoleStatisticMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.statistics.defaults.list.AllStarsStatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AllStarsStatisticMenu extends RoleStatisticMenu {
    public AllStarsStatisticMenu(int season, String playerName, Menu oldMenu, StatisticModel statisticModel, GameMode gameMode) {
        super(season, playerName, oldMenu, statisticModel, gameMode);
    }

    @Override
    public boolean hasSeasonZero() {
        return false;
    }

    @Override
    public List<Button> getRolesOtherButtons(Player player) {
        List<Button> toReturn = new ArrayList<>();

        AllStarsStatisticData allStarsStats = this.getStatistic();

        toReturn.add(new AllStarsStatisticButton(allStarsStats));

        return toReturn;
    }

    @Override
    public AllStarsStatisticData getStatistic() {
        return statisticModel.getRoleAllStarsData(season);
    }

    @RequiredArgsConstructor
    private static class AllStarsStatisticButton extends Button {
        private final AllStarsStatisticData allStarsData;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXP_BOTTLE).setName("§6§lStatistiques All Stars").setLore(
                    " ",
                    "§6┃ §f§lStatistiques:",
                    " §4▪ §cAucune statistique",
                    " "
            ).toItemStack();
        }
    }
}
