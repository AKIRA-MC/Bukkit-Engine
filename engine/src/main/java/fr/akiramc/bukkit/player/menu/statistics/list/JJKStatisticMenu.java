package fr.akiramc.bukkit.player.menu.statistics.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.statistics.RoleStatisticMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.statistics.defaults.list.JJKStatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class JJKStatisticMenu extends RoleStatisticMenu {
    public JJKStatisticMenu(int season, String playerName, Menu oldMenu, StatisticModel statisticModel, GameMode gameMode) {
        super(season, playerName, oldMenu, statisticModel, gameMode);
    }

    @Override
    public boolean hasSeasonZero() {
        return true;
    }

    @Override
    public List<Button> getRolesOtherButtons(Player player) {
        List<Button> toReturn = new ArrayList<>();

        JJKStatisticData jjkData = this.getStatistic();

        toReturn.add(new JJKStatisticButton(jjkData));

        return toReturn;
    }

    @Override
    public JJKStatisticData getStatistic() {
        return statisticModel.getRoleJJKData(season);
    }

    @RequiredArgsConstructor
    private static class JJKStatisticButton extends Button {
        private final JJKStatisticData jjkData;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXP_BOTTLE).setName("§6§lStatistiques JJK").setLore(
                    " ",
                    "§6┃ §f§lStatistiques:",
                    " §6▪ §fFléaux Maudits tués: §6" + jjkData.getCursedSpiritsKills(),
                    " §6▪ §fExtensions reçus: §6" + jjkData.getExtensionsReceived(),
                    " §6▪ §fExtensions utilisées: §6" + jjkData.getExtensionsGiven(),
                    " §6▪ §fCorps signalés: §6" + jjkData.getCorpsesReported(),
                    " ",
                    "§6┃ §f§lTaux par game:",
                    " §6▪ §fFléaux Maudits tués: §6" + getRate(jjkData.getCursedSpiritsKills()) + "%",
                    " §6▪ §fExtensions reçus: §6" + getRate(jjkData.getExtensionsReceived()) + "%",
                    " §6▪ §fExtensions utilisées: §6" + getRate(jjkData.getExtensionsGiven()) + "%",
                    " §6▪ §fCorps signalés: §6" + getRate(jjkData.getCorpsesReported()) + "%",
                    " "
            ).toItemStack();
        }

        private int getRate(int value) {
            int matches = jjkData.getMatches();
            if (matches == 0) {
                return 0;
            }

            return (int) Math.round((double) value / matches * 100.0D);
        }
    }
}
