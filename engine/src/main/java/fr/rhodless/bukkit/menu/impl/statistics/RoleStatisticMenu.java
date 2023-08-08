package fr.rhodless.bukkit.menu.impl.statistics;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.statistic.GameMode;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.statistics.StatisticData;
import fr.rhodless.shared.statistics.defaults.RoleStatisticData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public abstract class RoleStatisticMenu extends AbstractStatisticMenu {
    public RoleStatisticMenu(String playerName, Menu oldMenu, StatisticData statistic, GameMode gameMode) {
        super(playerName, oldMenu, statistic, gameMode);
    }

    @Override
    public List<Button> getOtherButtons(Player player) {
        List<Button> toReturn = new ArrayList<>(Collections.singletonList(new RolesButton()));

        toReturn.addAll(this.getRolesOtherButtons(player));

        return toReturn;
    }

    public abstract List<Button> getRolesOtherButtons(Player player);

    private class RolesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            RoleStatisticData roleStatisticData = (RoleStatisticData) statistic;
            Map<String, Integer> rolesMatches = new HashMap<>();
            for (String role : roleStatisticData.getRoles()) {
                rolesMatches.put(role, rolesMatches.getOrDefault(role, 0) + 1);
            }

            lore.add(" ");
            lore.add("§8┃ §7Rôles :");

            if (rolesMatches.isEmpty()) {
                lore.add(" §8» §cAucun rôle");
            } else {
                int i = 0;
                for (Map.Entry<String, Integer> entry : rolesMatches.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                    String roleName = entry.getKey();
                    int matches = entry.getValue();

                    if (i++ >= 10) {
                        lore.add(" §8» §7et " + (rolesMatches.size() - i + 1) + " autres rôles");
                        break;
                    }

                    lore.add(" §8» " + roleName + " §7: §f" + matches);
                }
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez pour voir les rôles");

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§e§lRôles").setLore(lore).toItemStack();
        }
    }
}
