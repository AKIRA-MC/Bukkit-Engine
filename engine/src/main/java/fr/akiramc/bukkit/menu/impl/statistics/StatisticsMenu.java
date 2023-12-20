package fr.akiramc.bukkit.menu.impl.statistics;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.statistic.GameMode;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Setter
public class StatisticsMenu extends SmallPaginatedMenu {
    private final String playerName;
    private final Menu oldMenu;
    private final UUID playerId;
    private StatisticModel statisticModel = null;

    public StatisticsMenu(UUID playerId, String playerName, Menu oldMenu) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.oldMenu = oldMenu;
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        API.getStatisticsHandler().loadModel(playerId, statisticModel -> {
            this.statisticModel = statisticModel;
            Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.autoUpdate(player));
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
            buttons.put(0, new StatisticButton(statisticModel.getRoleJJKData(), GameMode.JJK));
        } else {
            buttons.put(0, new DisplayButton(new ItemStack(Material.AIR)));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new ProfileInformationButton());
    }

    @Override
    public int getGlassColor() {
        return 2;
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
            return new ItemBuilder(gameMode.getItem()).setName("§6§l" + statistic.getName())
                    .setLore(GameMode.getLore(statistic, true)).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, gameMode.getMenu(playerName, StatisticsMenu.this, statistic));
        }
    }

    private class ProfileInformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(playerName).setLore(
                    "§fVous pouvez voir sur cette §apage§f",
                    "§ftoutes les §astatistiques de",
                    "§fce joueur.",
                    " ",
                    "§6§l» §eCliquez-ici pour rafrachir"
            ).setName("§e§l" + playerName).toItemStack();
        }
    }
}
