package fr.rhodless.bukkit.menu.impl.statistics;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.rhodless.bukkit.statistic.GameMode;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.statistics.StatisticData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public abstract class AbstractStatisticMenu extends SmallPaginatedMenu {
    protected final String playerName;
    protected final Menu oldMenu;
    protected final StatisticData statistic;
    protected final GameMode gameMode;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return statistic.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new DisplayButton(new ItemBuilder(gameMode.getItem()).setName("§6§l" + statistic.getName())
                .setLore(GameMode.getLore(statistic, false)).toItemStack()));
        buttons.put(1, new PlayerKilledButton());
        buttons.put(2, new PlayerDeathsButton());

        for (Button otherButton : getOtherButtons(player)) {
            buttons.put(buttons.size(), otherButton);
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new ProfileInformationButton());
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    public <T extends StatisticData> T getStatistic() {
        return (T) this.statistic;
    }

    public abstract List<Button> getOtherButtons(Player player);

    private class PlayerKilledButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            Map<String, Integer> nameMatches = new HashMap<>();
            for (String playerName : statistic.getPlayerKills()) {
                nameMatches.put(playerName, nameMatches.getOrDefault(playerName, 0) + 1);
            }

            lore.add(" ");
            lore.add("§8┃ §7Joueurs :");

            if (nameMatches.isEmpty()) {
                lore.add(" §8» §cAucun joueur tué");
            } else {
                int i = 0;
                for (Map.Entry<String, Integer> entry : nameMatches.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                    String playerName = entry.getKey();
                    int matches = entry.getValue();

                    if (i++ >= 10) {
                        lore.add(" §8» §7et " + (nameMatches.size() - i + 1) + " autres joueurs");
                        break;
                    }

                    lore.add(" §8» " + playerName + " §7: §f" + matches);
                }
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez pour voir les joueurs");

            return new ItemBuilder(Material.DIAMOND_AXE).setName("§e§lJoueurs tués").hideItemFlags().setLore(lore).toItemStack();
        }
    }

    private class PlayerDeathsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            Map<String, Integer> nameMatches = new HashMap<>();
            for (String playerName : statistic.getPlayerDeaths()) {
                nameMatches.put(playerName, nameMatches.getOrDefault(playerName, 0) + 1);
            }

            lore.add(" ");
            lore.add("§8┃ §7Joueurs :");

            if (nameMatches.isEmpty()) {
                lore.add(" §8» §cAucun joueurs ne vous a tué");
            } else {
                int i = 0;
                for (Map.Entry<String, Integer> entry : nameMatches.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                    String playerName = entry.getKey();
                    int matches = entry.getValue();

                    if (i++ >= 10) {
                        lore.add(" §8» §7et " + (nameMatches.size() - i + 1) + " autres joueurs");
                        break;
                    }

                    lore.add(" §8» " + playerName + " §7: §f" + matches);
                }
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez pour voir les joueurs");

            return new ItemBuilder(Material.GOLD_CHESTPLATE).setName("§e§lMorts").setLore(lore).toItemStack();
        }
    }

    private class ProfileInformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(playerName).setName("§e§l" + playerName).setLore(
                    "§fVous pouvez voir sur cette §apage§f",
                    "§ftoutes les §astatistiques de",
                    "§fce joueur.",
                    " ",
                    "§6§l» §eCliquez-ici pour rafrachir"
            ).toItemStack();
        }
    }
}
