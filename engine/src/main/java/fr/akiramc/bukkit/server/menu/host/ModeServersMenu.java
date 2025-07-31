package fr.akiramc.bukkit.server.menu.host;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.game.GameServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@RequiredArgsConstructor
public class ModeServersMenu extends PaginatedMenu {
    private final BukkitEngine bukkitEngine;
    private final ServerHandler serverHandler;

    private final Menu oldMenu;
    private final Predicate<ModeServerData> filter;
    private final String name;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return name;
    }

    @SneakyThrows
    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<ModeServerData> list = new ArrayList<>();
        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof ModeServerData modeServerData) {
                if (modeServerData.getHostUniqueId() == null) {
                    continue;
                }

                if (filter.test(modeServerData)) {
                    list.add(modeServerData);
                }
            }
        }

        List<ModeServerData> modeServerData = HostPriority.getOrderedServers(list);
        if (modeServerData.isEmpty()) {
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
            for (ModeServerData modeServer : modeServerData) {
                if (modeServer instanceof GameServerData gameServer) {
                    buttons.put(buttons.size(), new GameServerButton(gameServer));
                } else if (modeServer instanceof UHCServerData uhcServer) {
                    buttons.put(buttons.size(), new UHCServerButton(uhcServer));
                }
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

    private class GameServerButton extends Button {
        private final GameServerData gameServer;

        public GameServerButton(GameServerData gameServer) {
            this.gameServer = gameServer;
        }

        @Override
        public ItemStack getItem(Player player) {
            HostPriority priority = HostPriority.getPriority(gameServer);

            List<String> lore = new ArrayList<>();
            lore.add("§8Ce serveur est " + (gameServer.isPrivateServer() ? "§cPrivé" : "§aPublic"));
            lore.add("§8Mode de jeu: §6" + gameServer.getGameMode().getName());
            lore.add(" ");
            lore.add("§6┃ §f§lInformations:");
            if (gameServer.getHostUniqueId() != null) {
                lore.add(" §6▪ §fHost: §e§l" + gameServer.getHostName());
            }
            lore.add(" §6▪ §fÉtat: " + CC.translate(player, priority.getName()));
            lore.add(" §a▪ §fJoueurs: §a§l" + gameServer.getOnlinePlayers() + "§a/§l" + gameServer.getMaxPlayers());
            lore.add(" ");
            lore.add("§6§l» §eClique pour rejoindre");

            return new ItemBuilder(priority.getItem(player)).setName("§6§lHOST-" + gameServer.getServerId().substring(0, 6))
                    .setAmount(gameServer.getOnlinePlayers()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            serverHandler.attemptGameConnection(gameServer, player);
        }
    }

    private class UHCServerButton extends Button {
        private final UHCServerData uhcServer;

        public UHCServerButton(UHCServerData uhcServer) {
            this.uhcServer = uhcServer;
        }

        @Override
        public ItemStack getItem(Player player) {
            HostPriority priority = HostPriority.getPriority(uhcServer);

            List<String> lore = new ArrayList<>();
            lore.add("§8Ce serveur est " + (uhcServer.isPrivateServer() ? "§cPrivé" : "§aPublic"));
            lore.add("§8Mode de jeu: §6" + uhcServer.getGameMode().getName());
            lore.add(" ");
            lore.add("§6┃ §f§lInformations:");
            lore.add(" §e▪ §fHost: §e§l" + uhcServer.getHostName());
            lore.add(" §6▪ §fNom: §6" + uhcServer.getCustomName());
            lore.add(" §6▪ §fÉtat: " + CC.translate(player, priority.getName()));
            lore.add(" §a▪ §fJoueurs: §a§l" + uhcServer.getOnlinePlayers() + "§a/§l" + uhcServer.getMaxPlayers());
            lore.add(" ");
            lore.add("§6┃ §f§lGame:");
            if (uhcServer.getGameDuration() > 0) {
                lore.add(" §e▪ §fDurée: §e" + TimeUtil.niceTime(uhcServer.getGameDuration()));
            }
            lore.add(" §e▪ §fPvP: §e" + TimeUtil.niceTime(uhcServer.getTimeUntilPvP()));
            lore.add(" §e▪ §fBordure: §e" + TimeUtil.niceTime(uhcServer.getTimeUntilBorder()));
            lore.add(" §a▪ §fTaille: §a±" + uhcServer.getBorderSize());
            lore.add(" ");
            lore.add("§6┃ §f§lScénarios:");
            if (uhcServer.getScenarios().isEmpty()) {
                lore.add(" §8▪ §f§oAucun scénario activé");
            } else {
                uhcServer.getScenarios().stream()
                        .limit(4)
                        .forEach(scenario -> lore.add(" §8▪ §f" + scenario));
                if (uhcServer.getScenarios().size() > 4) {
                    lore.add(" §8▪ §f§oet " + (uhcServer.getScenarios().size() - 4) + " autres");
                }
            }
            lore.add(" ");

            lore.add("§6§l» §eClique pour rejoindre");

            return new ItemBuilder(priority.getItem(player)).setName("§6§lHOST-" + uhcServer.getServerId().substring(0, 6))
                    .setAmount(uhcServer.getOnlinePlayers()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            serverHandler.attemptGameConnection(uhcServer, player);
        }
    }
}