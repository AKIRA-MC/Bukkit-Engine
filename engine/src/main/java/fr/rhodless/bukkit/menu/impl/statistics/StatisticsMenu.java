package fr.rhodless.bukkit.menu.impl.statistics;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.rhodless.bukkit.statistic.GameMode;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.statistics.StatisticData;
import fr.rhodless.shared.statistics.model.StatisticModel;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class StatisticsMenu extends SmallPaginatedMenu {
    private final String playerName;
    private final Menu oldMenu;
    private final StatisticModel statisticModel;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Statistiques";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new StatisticButton(statisticModel.getRoleJJKData(), GameMode.JJK));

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
            return new ItemBuilder(gameMode.getItem()).setName("§6§l" + statistic.getName()).setLore(GameMode.getLore(statistic, true)).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, gameMode.getMenu(playerName, StatisticsMenu.this, statistic));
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
