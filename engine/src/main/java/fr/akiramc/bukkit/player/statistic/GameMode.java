package fr.akiramc.bukkit.player.statistic;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.statistics.AbstractStatisticMenu;
import fr.akiramc.bukkit.player.menu.statistics.list.AllStarsStatisticMenu;
import fr.akiramc.bukkit.player.menu.statistics.list.JJKStatisticMenu;
import fr.akiramc.bukkit.player.menu.statistics.list.WanoStatisticMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.*;

@Getter
@RequiredArgsConstructor
public enum GameMode {
    JJK(Heads.GOJO, JJKStatisticMenu.class),
    WANO(Heads.LUFFY, WanoStatisticMenu.class),
    ONE_SHOT(Heads.TARGET, null),
    ALL_STARS(Heads.TANJIRO, AllStarsStatisticMenu.class);

    private final Heads head;
    private final Class<? extends AbstractStatisticMenu> menuClass;

    public static List<String> getLore(int season, StatisticData statistic, boolean clickMeButton) {
        long playTime = statistic.getPlayTime();

        List<String> lore = new ArrayList<>(List.of(
                " ",
                "§8┃ Games:",
                " §8» §7Kills: §b" + statistic.getKills(),
                " §8» §7Ratio: §b" + (statistic.getDeaths() == 0 ? "0.00" : String.format("%.2f",
                        (double) statistic.getKills() / (double) statistic.getDeaths())),
                " §8» §7Matches: §b" + statistic.getMatches(),
                " §8» §7Victoires: §b" + statistic.getWins(),
                " §8» §7Win Ratio: §b" + (statistic.getLosses() == 0 ? "0.00" : String.format("%.2f",
                        (double) statistic.getWins() / (double) statistic.getLosses())),
                " "
        ));
        lore.addAll(List.of(
                "§8┃ Statistiques:",
                " §8» §7Killstreak: §b" + statistic.getKillStreak(),
                " §8» §7Temps de jeu: §b" + (playTime == -0L ? "§c0s" : TimeUtil.compactedDuration(playTime))
        ));
        if (season > 0) {
            lore.add(" §8» §7Dégâts: §c" + getFormat(statistic.getDamageDealt()) + "§4❤ §8┃ §c" + getFormat(statistic.getDamageTaken()) + "§4❤");
        }
        lore.add(" ");
        lore.add("§8┃ Kills:");
        int i = 3;
        if (!statistic.getPlayerKills().isEmpty()) {
            Map<String, Integer> nameMatches = new HashMap<>();
            for (String playerName : statistic.getPlayerKills()) {
                nameMatches.put(playerName, nameMatches.getOrDefault(playerName, 0) + 1);
            }

            for (Map.Entry<String, Integer> entry : nameMatches.entrySet().stream().sorted(
                    Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                String playerName = entry.getKey();
                int matches = entry.getValue();

                if (i == 0) {
                    lore.add(" §8» §7§oet " + (nameMatches.size() - 3) + " autres...");
                    break;
                }

                lore.add(" §8» §7" + playerName + " §8[§c" + matches + "§8]");
                i--;
            }
        } else {
            lore.add(" §8» §cAucun kill");
        }
        lore.add(" ");

        if (clickMeButton) {
            lore.add(CC.CLICK_ME);
        }

        return lore;
    }

    private static String getFormat(double value) {
        DecimalFormat format = new DecimalFormat("##.#");
        return format.format(value);
    }

    public ItemStack getItem(Player player) {
        return head.createItemStack(player);
    }

    @SneakyThrows
    public AbstractStatisticMenu getMenu(int season, String playerName, Menu oldMenu, StatisticModel statisticModel) {
        return menuClass.getConstructor(int.class, String.class, Menu.class, StatisticModel.class, GameMode.class)
                .newInstance(season, playerName, oldMenu, statisticModel, this);
    }
}
