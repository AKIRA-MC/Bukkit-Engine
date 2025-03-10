package fr.akiramc.bukkit.server.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.hastebin.HasteBin;
import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.discord.Channel;
import fr.akiramc.shared.protocol.discord.DiscordMessagePacket;
import fr.akiramc.shared.protocol.discord.Field;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class StopCommand {
    private final BukkitEngine bukkitEngine;

    public static void sendDiscordMessage(String logsUrl) {
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
        if (serverData == null) {
            return;
        }

        List<Field> fields = new ArrayList<>();
        fields.add(new Field("ID", serverData.getId(), true));
        fields.add(new Field("Date", TimeUtil.formatDate(serverData.getLastUpdate()), true));
        fields.add(new Field("Type", serverData.getServerType().getName(), true));
        fields.add(new Field("Nom", serverData.getName(), true));

        if (logsUrl != null) {
            fields.add(new Field("Logs", logsUrl, true));
        }

        DiscordMessagePacket packet = new DiscordMessagePacket(
                Channel.SERVERS,
                "Serveur Supprimé",
                "Un nouveau serveur vient de se fermer. Voici les informations sur le serveur.",
                "",
                fields,
                Color.RED
        );
        API.getProtocolHandler().sendPacket(packet);
    }

    @Command(names = "stop", weight = RankWeight.ADMIN)
    public void stopServer(CommandSender sender) {
        Bukkit.getOnlinePlayers().forEach(player -> player.kickPlayer("§cArrêt du serveur..."));

        sendDiscordMessage(null);

        ServerHandler serverHandler = API.getServerHandler();
        serverHandler.setStopped(true);
        serverHandler.removeServer(Bukkit.getIp(), Bukkit.getPort());

        sender.getServer().shutdown();
    }

    @Command(names = "uploadlogs", weight = RankWeight.ADMIN)
    public void uploadLogs(CommandSender sender) {
        String logsPath = Bukkit.getWorldContainer().getAbsolutePath().replace("/./", "/") + "/logs/latest.log";

        API.getExecutorService().execute(() -> {
            try {
                List<String> logs = Files.readAllLines(Path.of(logsPath), StandardCharsets.UTF_8);
                String url = HasteBin.paste(String.join("\n", logs));
                sender.sendMessage(CC.prefix("Logs uploadés: §a" + url, CC.AKIRA_PREFIX));
            } catch (Exception e) {
                sender.sendMessage(CC.prefix("§cErreur lors de l'upload des logs", CC.AKIRA_PREFIX));
                e.printStackTrace();
            }
        });
    }

    public static void uploadLogs() {
        String logsPath = Bukkit.getWorldContainer().getAbsolutePath().replace("/./", "/") + "/logs/latest.log";

        API.getExecutorService().execute(() -> {
            try {
                List<String> logs = Files.readAllLines(Path.of(logsPath), StandardCharsets.UTF_8);
                String url = HasteBin.paste(String.join("\n", logs));

                sendDiscordMessage(url);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
