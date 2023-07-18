package fr.rhodless.bukkit.command.impl;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
import fr.rhodless.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

@RequiredArgsConstructor
public class StopCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "stop", weight = RankWeight.RESP)
    public void stopServer(CommandSender sender) {
        Bukkit.broadcastMessage(CC.prefix("Arrêt du serveur..."));
        Bukkit.getOnlinePlayers().forEach(player -> player.kickPlayer("§cArrêt du serveur..."));
        API.getServerHandler().removeServer(API.getServerHandler().getServer(Bukkit.getPort()));

        sender.getServer().shutdown();
    }
}
