package fr.akiramc.bukkit.tablist;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.shared.API;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerListHeaderFooter;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.text.DecimalFormat;

public class TabListHandler {
    private final static DecimalFormat TPS_FORMAT = new DecimalFormat("##.##");

    private final BukkitEngine bukkitEngine;

    public TabListHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        Bukkit.getScheduler().runTaskTimer(bukkitEngine, () -> Bukkit.getOnlinePlayers().forEach(this::send), 0, 60);
    }

    public void send(Player player) {
        int ping = ((CraftPlayer) player).getHandle().ping;
        int players = API.getServerHandler().getNetworkPlayers().size();

        double tpsValue = MinecraftServer.getServer().recentTps[0];
        ChatColor tpsColor = tpsValue > 18.0 ? ChatColor.GREEN : tpsValue > 16.0 ? ChatColor.YELLOW : ChatColor.RED;
        String tpsFormat = tpsValue > 20 ? "*20" : TPS_FORMAT.format(tpsValue);

        String header = " " + "\n" +
                "§6§l» §e§lAKIRA §6§l«" + "\n" +
                " " + "\n" +
                "§7Ping : §a" + ping + "ms §8┃ §7TPS : §a" + tpsColor + tpsFormat + " §8┃ §7Joueurs : §a" + players + "\n" +
                "§7Serveur §8» §f" + API.getServerHandler().getServer(Bukkit.getPort()).getId().toLowerCase() + "\n";

        String footer = """
                §e
                §9Discord §8» §fdiscord.gg/akiramc
                §bTwitter §8» §f@AkiraServ
                """;
        sendTabListPacket(player, header, footer);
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
