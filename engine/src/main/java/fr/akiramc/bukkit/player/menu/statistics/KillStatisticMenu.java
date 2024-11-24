package fr.akiramc.bukkit.player.menu.statistics;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.statistics.StatisticData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class KillStatisticMenu extends PaginatedMenu {
    private final String playerName;
    private final StatisticData statistic;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return playerName + " - Kill";
    }

    @Override
    public void onOpen(Player player) {
        super.onOpen(player);
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        Map<UUID, Integer> sortedDeaths = new HashMap<>();
        for (UUID playerId : statistic.getPlayerKills()) {
            sortedDeaths.put(playerId, statistic.getPlayerKills(playerId));
        }
        sortedDeaths = sortedDeaths.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(LinkedHashMap::new, (map, entry) -> map.put(entry.getKey(), entry.getValue()), Map::putAll);

        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(sortedDeaths.keySet());

        for (Map.Entry<UUID, Integer> entry : sortedDeaths.entrySet()) {
            UUID playerId = entry.getKey();
            int deaths = entry.getValue();

            String username = usernames.get(playerId);
            String texture = API.getProfileHandler().getProfileTexture(username);
            buttons.put(buttons.size(), new KillButton(texture, username, deaths));
        }

        return buttons;
    }

    @Getter
    @RequiredArgsConstructor
    private static class KillButton extends Button {
        private final String texture;
        private final String username;
        private final int number;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setName("§6" + username + " §o(x" + number + ")");
            builder.setTexture(texture);

            return builder.toItemStack();
        }
    }
}
