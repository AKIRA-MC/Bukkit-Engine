package fr.rhodless.bukkit.command.impl;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
import fr.rhodless.shared.rank.RankWeight;
import fr.rhodless.shared.server.ServerHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

@RequiredArgsConstructor
public class StopCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "stop", weight = RankWeight.RESP)
    public void stopServer(CommandSender sender) {
        Bukkit.getOnlinePlayers().forEach(player -> player.kickPlayer("§cArrêt du serveur..."));

        ServerHandler serverHandler = API.getServerHandler();
        serverHandler.setStopped(true);
        serverHandler.removeServer(Bukkit.getPort());

        sender.getServer().shutdown();
    }
}
