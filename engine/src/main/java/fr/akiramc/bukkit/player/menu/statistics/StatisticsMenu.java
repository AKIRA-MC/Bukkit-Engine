package fr.akiramc.bukkit.player.menu.statistics;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@Setter
public class StatisticsMenu extends SmallPaginatedMenu {
    private final String playerName;
    private final Menu oldMenu;
    private final UUID playerId;
    private StatisticModel statisticModel = null;

    public StatisticsMenu(Menu oldMenu, UUID playerId, String playerName) {
        this.oldMenu = oldMenu;
        this.playerId = playerId;
        this.playerName = playerName;
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        API.getStatisticsHandler().loadModel(playerId, statisticModel -> {
            this.statisticModel = statisticModel;
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
        });
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Statistiques";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (statisticModel != null) {
            buttons.put(0, new StatisticButton(statisticModel.getRoleJJKData(StatisticModel.SEASON_CURRENT), GameMode.JJK));
            buttons.put(1, new StatisticButton(statisticModel.getRoleWanoData(StatisticModel.SEASON_CURRENT), GameMode.WANO));
            buttons.put(2, new StatisticButton(statisticModel.getRoleAllStarsData(StatisticModel.SEASON_CURRENT), GameMode.ALL_STARS));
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

    @RequiredArgsConstructor
    private class StatisticButton extends Button {
        private final StatisticData statistic;
        private final GameMode gameMode;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(gameMode.getItem(player)).setName("§6§l" + statistic.getName())
                    .setLore(GameMode.getLore(StatisticModel.SEASON_CURRENT, statistic, true)).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, gameMode.getMenu(StatisticModel.SEASON_CURRENT, playerName, StatisticsMenu.this, statisticModel));
        }
    }

    private class ProfileInformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean viewing = !player.getUniqueId().equals(playerId);
            List<String> lore = new ArrayList<>();
            lore.add("§7Vous pouvez voir sur cette");
            if (viewing) {
                lore.add("§7page les statistiques de");
                lore.add("§b" + playerName);
            } else {
                lore.add("§7page vos statistiques");
            }
            lore.add(" ");
            lore.add("§f§l» §eCliquez-ici pour rafraîchir");

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(playerName).setLore(lore)
                    .setName("§6§l" + playerName).toItemStack();
        }
    }
}
