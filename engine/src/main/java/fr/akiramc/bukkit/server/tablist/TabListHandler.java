package fr.akiramc.bukkit.server.tablist;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.tablist.TabListAddon;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.lobby.LobbyServerData;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import lombok.Setter;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerListHeaderFooter;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import fr.akiramc.bukkit.util.chat.CC;

import java.lang.reflect.Field;
import java.text.DecimalFormat;

@Setter
public class TabListHandler {
    private final static DecimalFormat TPS_FORMAT = new DecimalFormat("##.#");

    private final BukkitEngine bukkitEngine;

    private TabListAddon tabListOverrider = null;

    public TabListHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        Bukkit.getScheduler().runTaskTimerAsynchronously(bukkitEngine, () -> Bukkit.getOnlinePlayers().forEach(this::send), 0, 30);
    }

    public void send(Player player) {
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
        boolean practiceServer = serverData instanceof PracticeServerData;
        String footer, header;
        if (practiceServer) {
            header = """
               §8» §6§lAKIRA §8«""";
            footer = CC.translateOrDefault(player, "tablist_practice_footer", "§8» §7Boutique: §3akiramc.net/store §8«");
        } else {
            int ping = ((CraftPlayer) player).getHandle().ping;
            int players = API.getServerHandler().getNetworkPlayers().size();

            double tpsValue = MinecraftServer.getServer().recentTps[0];
            ChatColor tpsColor = tpsValue > 18.0 ? ChatColor.GREEN : tpsValue > 16.0 ? ChatColor.YELLOW : ChatColor.RED;
            String tpsFormat = tpsValue > 20 ? "*20" : TPS_FORMAT.format(tpsValue);

            String server = getServerDataString(player, serverData);
            header = " " + "\n" +
                    "§8» §6§lAKIRA §8«" + "\n" +
                    "     " + "\n" +
                    server + "\n" +
                    CC.translateOrDefault(player, "tablist_stats_line", "§f     §7Ping: §a{0}ms §8| §7Joueurs: §b{1} §8| §7TPS: §a{2}{3}§f     ", String.valueOf(ping), String.valueOf(players), tpsColor.toString(), tpsFormat) + "\n";

            String endFooter = "\n§e\n" +
                CC.translateOrDefault(player, "tablist_discord_line", "§8» §7Discord: §9discord.gg/akiramc §8«") + "\n" +
                CC.translateOrDefault(player, "tablist_store_line", "§8» §7Boutique: §6akiramc.net/store §8«") + "\n";
            String playerFooter = tabListOverrider == null ? null : tabListOverrider.getFooter(player);
            if (playerFooter != null) {
                footer = tabListOverrider.getFooter(player);
                footer += endFooter;
            } else {
                footer = endFooter;
            }
        }


        sendTabListPacket(player, header, footer);
    }

    @NotNull
    private String getServerDataString(Player player, ServerData serverData) {
        if (serverData == null) {
            return CC.translateOrDefault(player, "tablist_server_unknown", "§7Serveur §8» §fInconnu");
        }

        String serverDataId = serverData.getId();
        if (serverDataId.contains("-Dev")) {
            serverDataId = serverDataId.replace("-Dev", "");
        }
        int id = Integer.parseInt(serverDataId.split("-")[1]);
        String serverIdString = "§8(§7" + id + "§8)";
        String serverName = serverData instanceof ModeServerData tempServerData ? tempServerData.getGameMode().getServiceName() :
                        serverData instanceof PracticeServerData ? "Practice" : null;

        return serverData instanceof LobbyServerData ? CC.translateOrDefault(player, "tablist_server_lobby", "§7Serveur §8» §fLobby {0}", serverIdString) :
                CC.translateOrDefault(player, "tablist_game_mode", "§7Mode de Jeu §8» §f{0} {1}", serverName, serverIdString);
    }

    public void sendTabListPacket(Player player, String header, String footer) {
        CraftPlayer craftplayer = (CraftPlayer) player;
        PlayerConnection connection = craftplayer.getHandle().playerConnection;
        IChatBaseComponent headerJSON = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + header + "\"}");
        IChatBaseComponent footerJSON = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + footer + "\"}");
        PacketPlayOutPlayerListHeaderFooter packet = new PacketPlayOutPlayerListHeaderFooter();

        try {
            Field headerField = packet.getClass().getDeclaredField("a");
            headerField.setAccessible(true);
            headerField.set(packet, headerJSON);
            headerField.setAccessible(!headerField.isAccessible());

            Field footerField = packet.getClass().getDeclaredField("b");
            footerField.setAccessible(true);
            footerField.set(packet, footerJSON);
            footerField.setAccessible(!footerField.isAccessible());
        } catch (Exception e) {
            e.printStackTrace();
        }

        connection.sendPacket(packet);
    }
}
