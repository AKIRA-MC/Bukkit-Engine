package fr.akiramc.bukkit.statistic;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.impl.statistics.AbstractStatisticMenu;
import fr.akiramc.bukkit.menu.impl.statistics.list.JJKStatisticMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public enum GameMode {
    JJK(Heads.GOJO.toItemStack(), JJKStatisticMenu.class),
    CTF(new ItemStack(Material.BANNER), null);

    private final ItemStack item;
    private final Class<? extends AbstractStatisticMenu> menuClass;

    public static List<String> getLore(StatisticData statistic, boolean clickMeButton) {
        long fastestMatch = statistic.getFastestMatch();
        long longestMatch = statistic.getLongestMatch();
        long playTime = statistic.getPlayTime();

        List<String> lore = new ArrayList<>(List.of(
                " ",
                "§8┃ §7Games :",
                " §8» §7Kills : §e" + statistic.getKills(),
                " §8» §7Morts : §e" + statistic.getDeaths(),
                " §8» §7KDR : §e" + (statistic.getDeaths() == 0 ? "0.00" : String.format("%.2f",
                        (double) statistic.getKills() / (double) statistic.getDeaths())),
                " §8» §7Matchs : §e" + statistic.getMatches(),
                " §8» §7Victoires : §e" + statistic.getWins(),
                " §8» §7Défaites : §e" + statistic.getLosses(),
                " §8» §7WLR : §e" + (statistic.getLosses() == 0 ? "0.00" : String.format("%.2f",
                        (double) statistic.getWins() / (double) statistic.getLosses())),
                " ",
                "§8┃ §7Statistiques :",
                " §8» §7Killstreak : §e" + statistic.getKillStreak(),
                " §8» §7Meilleur killstreak : §e" + statistic.getHighestKills(),
                " §8» §7Match le plus rapide : §e" + (fastestMatch == -1L ? "§cAucun" : TimeUtil.compactedDuration(fastestMatch)),
                " §8» §7Match le plus long : §e" + (longestMatch == -1L ? "§cAucun" : TimeUtil.compactedDuration(longestMatch)),
                " §8» §7Temps de jeu : §e" + (playTime == -0L ? "§e0s" : TimeUtil.compactedDuration(playTime))
        ));
        if (clickMeButton) {
            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour plus de détails");
        }

        return lore;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    @SneakyThrows
    public AbstractStatisticMenu getMenu(String playerName, Menu oldMenu, StatisticData statisticData) {
        return menuClass.getConstructor(String.class, Menu.class, StatisticData.class, GameMode.class)
                .newInstance(playerName, oldMenu, statisticData, this);
    }
}
