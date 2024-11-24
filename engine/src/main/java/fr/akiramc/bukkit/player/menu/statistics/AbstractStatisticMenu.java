package fr.akiramc.bukkit.player.menu.statistics;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@AllArgsConstructor
public abstract class AbstractStatisticMenu extends SmallPaginatedMenu {
    protected int season;

    protected final String playerName;
    protected final Menu oldMenu;
    protected final StatisticModel statisticModel;
    protected final GameMode gameMode;

    public abstract StatisticData getStatistic();

    public abstract boolean hasSeasonZero();

    @Override
    public String getPrePaginatedTitle(Player player) {
        return getStatistic().getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new DisplayButton(new ItemBuilder(gameMode.getItem(player)).setName("§6§l" + getStatistic().getName())
                .setLore(GameMode.getLore(season, getStatistic(), false)).toItemStack()));
        buttons.put(1, new PlayerKilledButton());
        buttons.put(2, new PlayerDeathsButton());

        for (Button otherButton : getOtherButtons(player)) {
            buttons.put(buttons.size(), otherButton);
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new SeasonInformationButton());

        if (season >= 1) {
            if (hasSeasonZero() || season != 1) {
                buttons.put(21, new PreviousSeasonButton());
            }
        }

        if (season < StatisticModel.SEASON_CURRENT) {
            buttons.put(23, new NextSeasonButton());
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    public abstract List<Button> getOtherButtons(Player player);

    private class PlayerKilledButton extends Button {
        private static void sortNameMatch(List<String> lore, Map<UUID, Integer> nameMatches) {
            int i = 0;
            for (Map.Entry<UUID, Integer> entry : nameMatches.entrySet().stream().sorted(
                    Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                String playerName = API.getProfileHandler().getUsername(entry.getKey());
                int matches = entry.getValue();

                if (i++ >= 10) {
                    lore.add(" §8» §7et " + (nameMatches.size() - i + 1) + " autres joueurs");
                    break;
                }

                lore.add(" §8» §7" + playerName + "§7: §f" + matches);
            }
        }

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            Map<UUID, Integer> nameMatches = new HashMap<>();
            for (UUID playerId : getStatistic().getPlayerKills()) {
                nameMatches.put(playerId, getStatistic().getPlayerKills(playerId));
            }

            lore.add(" ");
            lore.add("§8┃ Joueurs:");

            if (nameMatches.isEmpty()) {
                lore.add(" §8» §cAucun joueur");
            } else {
                sortNameMatch(lore, nameMatches);
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.DIAMOND_AXE).setName("§6§lJoueurs Tués").hideItemFlags().setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new KillStatisticMenu(playerName, getStatistic(), oldMenu));
        }
    }

    private class PlayerDeathsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            Map<UUID, Integer> nameMatches = new HashMap<>();
            for (UUID playerId : getStatistic().getPlayerDeaths()) {
                nameMatches.put(playerId, getStatistic().getPlayerDeaths(playerId));
            }

            lore.add(" ");
            lore.add("§8┃ Joueurs:");

            if (nameMatches.isEmpty()) {
                lore.add(" §8» §cAucun joueur");
            } else {
                PlayerKilledButton.sortNameMatch(lore, nameMatches);
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.GOLD_CHESTPLATE).setName("§6§lMorts").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new DeathStatisticMenu(playerName, getStatistic(), oldMenu));
        }
    }

    private class SeasonInformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.COMPASS).setName("§f§l» §6Saison §l" + season).toItemStack();
        }
    }

    private class NextSeasonButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.RED_ARROW_RIGHT.createItemStack(player)).setName("§f§l» §cSaison §c§l" + (season + 1)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            season++;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class PreviousSeasonButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_ARROW_LEFT.createItemStack(player)).setName("§f§l« §aSaison §a§l" + (season - 1)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            season--;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
