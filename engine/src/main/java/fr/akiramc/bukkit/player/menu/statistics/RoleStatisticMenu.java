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
                String name = role.getRoleName();

                rolesMatches.put(name, rolesMatches.getOrDefault(name, 0) + 1);
            }

            lore.add(" ");
            lore.add("§6┃ §f§lRôles:");

            if (rolesMatches.isEmpty()) {
                lore.add(" §4▪ §cAucun rôle");
            } else {
                int i = 0;
                for (Map.Entry<String, Integer> entry : rolesMatches.entrySet().stream().sorted(
                        Map.Entry.comparingByValue(Comparator.reverseOrder())).toList()) {
                    String roleInfo = entry.getKey();
                    int matches = entry.getValue();

                    if (i++ >= 10) {
                        lore.add(" §6▪ §7§oet " + (rolesMatches.size() - i + 1) + " autres rôles");
                        break;
                    }

                    lore.add(" §6▪ §f" + roleInfo + ": §6" + matches);
                }
            }
            lore.add(" ");
            lore.add("§4§l» §c§mClique pour y accéder");

            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§6§lRôles").setLore(lore).toItemStack();
        }
    }
}
