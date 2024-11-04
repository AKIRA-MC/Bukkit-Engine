package fr.akiramc.bukkit.server.menu.host;

import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.shared.server.bukkit.impl.game.GameServerData;
import fr.akiramc.shared.server.bukkit.impl.game.MiniGameGameState;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCServerData;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public enum HostPriority {
    STARTING(0, "§eEn Démarrage...", Heads.LIME_DYE),
    OPENED(1, "§aServeur Ouvert", Heads.LIME_DYE),
    WHITELISTED(2, "§cServeur Fermé", Heads.ORANGE_DYE),
    FULL(3, "§dServeur Plein", Heads.PINK_DYE),
    PLAYING(4, "§cServeur en Jeu", Heads.RED_DYE),
    FINISHED(5, "§8En Suppression...", Heads.GRAY_DYE);

    private final int priority;
    private final String name;
    private final Heads head;

    public static HostPriority getPriority(UHCServerData serverData) {
        if (serverData.getStatus() == UHCStatus.WAITING) {
            boolean full = serverData.getOnlinePlayers() >= serverData.getMaxPlayers();

            if (serverData.isWhitelisted()) {
                return WHITELISTED;
            } else if (full) {
                return FULL;
            } else {
                return OPENED;
            }
        }

        if (serverData.getStatus() == UHCStatus.STARTING) {
            return STARTING;
        }

        if (serverData.getStatus() == UHCStatus.PLAYING) {
            return PLAYING;
        }

        return FINISHED;
    }

    public static HostPriority getPriority(GameServerData serverData) {
        if (serverData.getGameState() == MiniGameGameState.WAITING) {
            boolean full = serverData.getOnlinePlayers() >= serverData.getMaxPlayers();

            if (full) {
                return FULL;
            } else {
                return OPENED;
            }

            /*if (serverData.getHostUniqueId() != null) {
                return WHITELISTED;
            } else if (full) {
                return FULL;
            } else {
                return OPENED;
            }*/
        }

        if (serverData.getGameState() == MiniGameGameState.STARTING) {
            return STARTING;
        }

        if (serverData.getGameState() == MiniGameGameState.PLAYING) {
            return PLAYING;
        }

        return FINISHED;
    }

    public static List<UHCServerData> getOrderedServers(List<UHCServerData> servers) {
        servers = new ArrayList<>(servers);

        Map<HostPriority, List<UHCServerData>> semiOrderedServers = new HashMap<>();
        for (HostPriority priority : values()) {
            semiOrderedServers.put(priority, new ArrayList<>());
        }

        for (UHCServerData serverData : servers) {
            HostPriority priority = getPriority(serverData);
            semiOrderedServers.get(priority).add(serverData);
        }

        for (HostPriority priority : values()) {
            semiOrderedServers.get(priority).sort((serverData1, serverData2) -> {
                // order online players, if online players is the same order by server name
                int onlinePlayers1 = serverData1.getOnlinePlayers();
                int onlinePlayers2 = serverData2.getOnlinePlayers();

                if (onlinePlayers1 == onlinePlayers2) {
                    return serverData1.getName().compareTo(serverData2.getName());
                }

                return onlinePlayers2 - onlinePlayers1;
            });
        }

        List<UHCServerData> orderedServers = new ArrayList<>();
        for (HostPriority priority : values()) {
            orderedServers.addAll(semiOrderedServers.get(priority));
        }

        return orderedServers;
    }

    public static List<GameServerData> getOrderedGameServers(List<GameServerData> servers) {
        servers = new ArrayList<>(servers);

        Map<HostPriority, List<GameServerData>> semiOrderedServers = new HashMap<>();
        for (HostPriority priority : values()) {
            semiOrderedServers.put(priority, new ArrayList<>());
        }

        for (GameServerData serverData : servers) {
            HostPriority priority = getPriority(serverData);
            semiOrderedServers.get(priority).add(serverData);
        }

        for (HostPriority priority : values()) {
            semiOrderedServers.get(priority).sort((serverData1, serverData2) -> {
                int onlinePlayers1 = serverData1.getOnlinePlayers();
                int onlinePlayers2 = serverData2.getOnlinePlayers();

                if (onlinePlayers1 == onlinePlayers2) {
                    return serverData1.getName().compareTo(serverData2.getName());
                }

                return onlinePlayers2 - onlinePlayers1;
            });
        }

        List<GameServerData> orderedServers = new ArrayList<>();
        for (HostPriority priority : values()) {
            orderedServers.addAll(semiOrderedServers.get(priority));
        }

        return orderedServers;
    }

    public ItemStack getItem(Player player) {
        return head.createItemStack(player);
    }
}
