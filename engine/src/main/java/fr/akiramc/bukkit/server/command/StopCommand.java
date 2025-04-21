package fr.akiramc.bukkit.server.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.SpigotLogFetcher;
import fr.akiramc.bukkit.util.StringUtil;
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
import net.md_5.bungee.api.chat.*;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.w3c.dom.Text;

import java.awt.*;
import java.io.File;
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
    public void uploadLogs(Player sender) {
        API.getExecutorService().execute(() -> {
            try {
                File logsFile = new File(Bukkit.getWorldContainer().getAbsolutePath().replace("/./", "/") + "/logs");
                StringBuilder logs = SpigotLogFetcher.fetchLog(logsFile);
                String url = HasteBin.paste("Ces logs ont été demandé par : " + sender.getName() + ".\n" + "\n" + logs);
                String format = TimeUtil.formatDate(System.currentTimeMillis());

                sendFormattedLogsMessage(sender, url, format);

            } catch (Exception e) {
                sender.sendMessage(CC.prefix("§c§lErreur! §fImpossible d'uploader les logs du serveur.", CC.AKIRA_PREFIX));
                e.printStackTrace();
            }
        });
    }


    private void sendFormattedLogsMessage(Player player, String url, String date) {
        player.sendMessage();

        String successMessage = StringUtil.defaultCenter("§fLes logs du serveur ont été §auploadés avec succès§f!");
        player.sendMessage(successMessage);

        String linkPrefix = StringUtil.defaultCenter("§fAccéder aux logs: ");
        int adjustment = (linkPrefix.length() - "§fAccéder aux logs: ".length()) / 2;

        StringBuilder linkText = new StringBuilder();
        for (int i = 0; i < adjustment; i++) {
            linkText.append(" ");
        }
        linkText.append("§fAccéder aux logs: ");

        TextComponent linkComponent = new TextComponent(linkText.toString());
        TextComponent clickable = new TextComponent("§b§l[CLIQUER ICI]");
        clickable.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        clickable.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder("§7Cliquez pour ouvrir le lien").create()));
        player.spigot().sendMessage(linkComponent, clickable);

        player.sendMessage();

        String warningTitle = StringUtil.defaultCenter("§c§l⚠ AVERTISSEMENT ⚠");
        player.sendMessage(warningTitle);

        String warningMessage = StringUtil.defaultCenter("§c§lNe partagez ce lien avec §c§nPERSONNE§c§l!");
        player.sendMessage(warningMessage);

        String warningDetails = StringUtil.defaultCenter("§7Tout partage non autorisé sera sanctionné");
        player.sendMessage(warningDetails);

        String dateInfo = StringUtil.defaultCenter("§7Date: §f" + date);
        player.sendMessage(dateInfo);

        player.sendMessage();
    }


}
