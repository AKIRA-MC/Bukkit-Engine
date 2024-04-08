package fr.akiramc.bukkit.player.menu.statistics;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.statistic.GameMode;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.shared.statistics.model.StatisticModel;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public abstract class RoleStatisticMenu extends AbstractStatisticMenu {
    public RoleStatisticMenu(int season, String playerName, Menu oldMenu, StatisticModel statisticModel, GameMode gameMode) {
        super(season, playerName, oldMenu, statisticModel, gameMode);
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

            RoleStatisticData roleStatisticData = (RoleStatisticData) getStatistic();
            Map<String, Integer> rolesMatches = new HashMap<>();
            for (RoleStatisticData.RoleInfo role : roleStatisticData.getRoles()) {
                String color = role.getCampName().substring(0, 2);
                String name = role.getRoleName();

                rolesMatches.put(color + name, rolesMatches.getOrDefault(color + name, 0) + 1);
            }

            lore.add(" ");
            lore.add("§8┃ Rôles:");

            if (rolesMatches.isEmpty()) {
                lore.add(" §8» §cAucun rôle");
            } else {
                int i = 0;
                for (Map.Entry<String, Integer> entry : rolesMatches.entrySet().stream().sorted(
                        Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                    String roleInfo = entry.getKey();
                    int matches = entry.getValue();

                    if (i++ >= 10) {
                        lore.add(" §8» §7et " + (rolesMatches.size() - i + 1) + " autres rôles");
                        break;
                    }

                    lore.add(" §8» " + roleInfo + "§7: §f" + matches);
                }
            }
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§6§lRôles").setLore(lore).toItemStack();
        }
    }
}
