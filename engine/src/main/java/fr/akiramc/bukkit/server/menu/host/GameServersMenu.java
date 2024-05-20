package fr.akiramc.bukkit.server.menu.host;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.game.GameServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@RequiredArgsConstructor
public class GameServersMenu extends PaginatedMenu {
    private final BukkitEngine bukkitEngine;
    private final ServerHandler serverHandler;

    private final Menu oldMenu;
    private final Predicate<GameServerData> filter;
    private final String name;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return name;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<GameServerData> list = new ArrayList<>();
        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof GameServerData gameServerData) {
                if (filter.test(gameServerData)) {
                    list.add(gameServerData);
                }
            }
        }

        List<GameServerData> gameServers = HostPriority.getOrderedGameServers(list);
        if (gameServers.isEmpty()) {
            buttons.put(10, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Serveur").setLore(
                            "§7Il n'y a actuellement aucun",
                            "§7serveur lancé."
                    ).toItemStack();
                }
            });
        } else {
            for (GameServerData gameServerData : gameServers) {
                buttons.put(buttons.size(), new GameServerButton(gameServerData));
            }
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @RequiredArgsConstructor
    private class GameServerButton extends Button {
        private final GameServerData gameServerData;

        @Override
        public ItemStack getItem(Player player) {
            HostPriority priority = HostPriority.getPriority(gameServerData);

            List<String> lore = new ArrayList<>();
            lore.add("§8Mode de jeu: §6" + gameServerData.getGameMode().getCustomName());
            lore.add(" ");
            lore.add("§8┃ Informations:");
            String hostName = gameServerData.getHostName();
            if (hostName == null) {
                hostName = "§c§lAucun";
            }
            lore.add(" §8» §7Host: §e§l" + hostName);
            lore.add(" §8» §7État : " + priority.getName());
            lore.add(" §8» §7Joueurs: §a§l" + gameServerData.getOnlinePlayers() + "§a/§l" + gameServerData.getMaxPlayers());
            lore.add(" ");

            lore.add("§f§l» §eCliquez-ici pour rejoindre");

            return new ItemBuilder(priority.getItem(player)).setName("§6§lHOST-" + gameServerData.getServerId().substring(0, 6))
                    .setAmount(gameServerData.getOnlinePlayers()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            serverHandler.attemptGameConnection(gameServerData, player);
        }
    }
}