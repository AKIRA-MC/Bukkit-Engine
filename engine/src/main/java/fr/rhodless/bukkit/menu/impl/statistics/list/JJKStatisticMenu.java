package fr.rhodless.bukkit.menu.impl.statistics.list;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.impl.statistics.RoleStatisticMenu;
import fr.rhodless.bukkit.statistic.GameMode;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.statistics.StatisticData;
import fr.rhodless.shared.statistics.defaults.list.JJKStatisticData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class JJKStatisticMenu extends RoleStatisticMenu {
    public JJKStatisticMenu(String playerName, Menu oldMenu, StatisticData statistic, GameMode gameMode) {
        super(playerName, oldMenu, statistic, gameMode);
    }

    @Override
    public List<Button> getRolesOtherButtons(Player player) {
        List<Button> toReturn = new ArrayList<>();

        JJKStatisticData jjkData = this.getStatistic();

        toReturn.add(new JJKStatisticButton(jjkData));

        return toReturn;
    }

    @RequiredArgsConstructor
    private static class JJKStatisticButton extends Button {
        private final JJKStatisticData jjkData;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXP_BOTTLE).setName("§e§lStatistiques JJK").setLore(
                    " ",
                    "§8┃ §7Statistiques :",
                    " §8» §7Fléaux Maudits tués : §e" + jjkData.getCursedSpiritsKills(),
                    " §8» §7Extensions reçus : §e" + jjkData.getExtensionsReceived(),
                    " §8» §7Extensions utilisées : §e" + jjkData.getExtensionsGiven(),
                    " §8» §7Corps signalés : §e" + jjkData.getCorpsesReported(),
                    " ",
                    "§8┃ §7Taux par game :",
                    " §8» §7Fléaux Maudits tués : §e" + getRate(jjkData.getCursedSpiritsKills()) + "%",
                    " §8» §7Extensions reçus : §e" + getRate(jjkData.getExtensionsReceived()) + "%",
                    " §8» §7Extensions utilisées : §e" + getRate(jjkData.getExtensionsGiven()) + "%",
                    " §8» §7Corps signalés : §e" + getRate(jjkData.getCorpsesReported()) + "%"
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
