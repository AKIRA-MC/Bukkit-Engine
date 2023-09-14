package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.packets.discord.Channel;
import fr.akiramc.shared.protocol.packets.discord.DiscordMessagePacket;
import fr.akiramc.shared.protocol.packets.discord.Field;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class StopCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "stop", weight = RankWeight.ADMIN)
    public void stopServer(CommandSender sender) {
        Bukkit.getOnlinePlayers().forEach(player -> player.kickPlayer("§cArrêt du serveur..."));

        this.sendDiscordMessage();

        ServerHandler serverHandler = API.getServerHandler();
        serverHandler.setStopped(true);
        serverHandler.removeServer(Bukkit.getPort());

        sender.getServer().shutdown();
    }

    public static void sendDiscordMessage() {
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getPort());
        if (serverData == null) {
            return;
        }

        List<Field> fields = new ArrayList<>();
        fields.add(new Field("ID", serverData.getId(), true));
        fields.add(new Field("Date", TimeUtil.formatDate(serverData.getLastUpdate()), true));
        fields.add(new Field("Type", serverData.getServerType().getName(), true));
        fields.add(new Field("Nom", serverData.getName(), true));

        DiscordMessagePacket packet = new DiscordMessagePacket(
                Channel.SERVERS,
                "Nouveau Serveur",
                "Un nouveau serveur vient de se fermer. Voici les informations sur le serveur.",
                "",
                fields,
                Color.RED
        );
        API.getProtocolHandler().sendPacket(packet);
    }
}
