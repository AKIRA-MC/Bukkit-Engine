package fr.akiramc.bukkit.player.command.staff;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.event.PlayerFreezeEvent;
import fr.akiramc.bukkit.player.menu.staff.ViewInventoryMenu;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.StringUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.hastebin.HasteBin;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ip.ClientIP;
import fr.akiramc.shared.ip.IP;
import fr.akiramc.shared.ip.collection.ClientIPCollection;
import fr.akiramc.shared.ip.profile.AltProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import reactor.core.publisher.Flux;

import java.lang.management.ManagementFactory;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

@RequiredArgsConstructor
public class ModerationCommand {
    private final BukkitEngine bukkitEngine;

    public static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    public static final DecimalFormat SENSITIVITY_FORMAT = new DecimalFormat("#.#");

    @Command(names = "mod", weight = RankWeight.MOD_TEST)
    public void broadcastMod(Player sender, @Param(name = "message", wildcard = true) String message) {
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§7┃ §9§lMOD §9" + sender.getName() + " §8» §b" + message);
        Bukkit.broadcastMessage(" ");
    }

    @Command(names = {"softkick", "sotfkick"}, weight = RankWeight.MOD_TEST)
    public void softKick(CommandSender sender, @Param(name = "player") Player target, @Param(name = "reason", wildcard = true) String reason) {
        target.kickPlayer(reason);
    }

    @Command(names = "invsee", weight = RankWeight.MOD_TEST)
    public void invsee(Player player, @Param(name = "player") Player target) {
        BukkitAPI.getMenuHandler().openMenu(player, new ViewInventoryMenu(target, null));
    }

    @Command(names = {"ping", "ms"})
    public void ping(Player sender, @Param(name = "player", baseValue = "self") Player target) {
        int ping = target.spigot().getPing();
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "ping_message", target.getName(), String.valueOf(ping)));
    }

    @Command(names = {"info", "lag", "tps"})
    public void execute(Player sender, @Param(name = "custom", baseValue = "default") String custom) {
        long serverTime = ManagementFactory.getRuntimeMXBean().getStartTime();
        String uptime = DurationFormatUtils.formatDurationWords(System.currentTimeMillis() - serverTime, true, true);
        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());

        if (custom.equals("admin") && profile.getRanks().hasPermission(RankWeight.RESP)) {
            StringBuilder sb = new StringBuilder(" ");
            for (double tps : MinecraftServer.getServer().recentTps) {
                sb.append(format(tps / 5));
                sb.append("§8, §a");
            }

            String tps = sb.substring(0, sb.length() - 2);

            sender.sendMessage(" ");
            sender.sendMessage("§6§lServer Info§7:");
            sender.sendMessage(" §7» §eTPS§7: §6" + tps);
            sender.sendMessage(" §7» §eUptime§7: §6" + uptime);
            sender.sendMessage(" §7» §eMax Memory§7: §6" + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " §eMB");
            sender.sendMessage(" §7» §eAllocated Memory§7: §6" + Runtime.getRuntime().totalMemory() / 1024 / 1024 + " §eMB");
            sender.sendMessage(" §7» §eFree Memory§7: §6" + Runtime.getRuntime().freeMemory() / 1024 / 1024 + " §eMB");
            sender.sendMessage("");
            sender.sendMessage("§e§lWorlds§7:");

            for (World world : Bukkit.getWorlds()) {
                sender.sendMessage(" §7» §6" + world.getName() + "§7: §eLoaded Chunks§7: §6" + world.getLoadedChunks().length +
                        "§7, §eEntities§7: §6" + world.getEntities().size());
            }
            sender.sendMessage(" ");
        } else {
            double[] tps = MinecraftServer.getServer().recentTps;
            int ping = sender.spigot().getPing();
            sender.sendMessage(CC.translate(sender, "tps_message", format(tps[0] / 5.0), format(tps[1] / 5.0), format(tps[2] / 5.0),
                    String.valueOf(ping), TimeUtil.formatDate(System.currentTimeMillis()),
                    String.valueOf(Bukkit.getOnlinePlayers().size()), String.valueOf(API.getServerHandler().getNetworkPlayers().size()),
                    uptime, API.getServerHandler().getServerId(Bukkit.getIp(), Bukkit.getPort())));
        }
    }

    @Command(names = "freeze", weight = RankWeight.MOD_TEST)
    public void freezePlayer(Player sender, @Param(name = "player") Player target) {
        boolean frozen = target.hasMetadata("frozen");

        Profile playerProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());

        if (!playerProfile.getRanks().hasPermission(targetProfile.getRanks().getActiveGrant().getRank().getWeight())) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        if (playerProfile.getRanks().getActiveGrants().stream().noneMatch(profileGrant -> profileGrant.getRank().getWeight() == 27)) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        if (frozen) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "freeze_player_already_frozen", target.getName()));
            return;
        }

        PlayerFreezeEvent freezeEvent = new PlayerFreezeEvent(target, sender);
        Bukkit.getPluginManager().callEvent(freezeEvent);
        if (freezeEvent.isCancelled()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "freeze_player_cancelled", target.getName()));
            return;
        }

        target.setMetadata("frozen", new FixedMetadataValue(bukkitEngine, true));
        target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, Integer.MAX_VALUE, 100, false, false));

        SitUtil.sit(target, true);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.sendMessage(CC.translate(CC.AKIRA_PREFIX, onlinePlayer, "freeze_broadcast", target.getName()));
        }

        target.closeInventory();

        new Scheduler.Builder()
                .addSupplierCanceller(() -> !target.isOnline())
                .addSupplierCanceller(() -> !target.hasMetadata("frozen"))
                .asTimerTask(10 * 20)
                .asTask(() -> target.sendMessage(CC.translate(target, "freeze_alert"))).run();
    }

    @Command(names = "unfreeze", weight = RankWeight.MOD_TEST)
    public void unfreezePlayer(Player sender, @Param(name = "player") Player target) {
        if (!target.hasMetadata("frozen")) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unfreeze_player_not_frozen", target.getName()));
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getRanks().getActiveGrants().stream().noneMatch(profileGrant -> profileGrant.getRank().getWeight() == 27)) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        target.removeMetadata("frozen", bukkitEngine);
        target.removePotionEffect(PotionEffectType.BLINDNESS);
        SitUtil.sit(target, false);

        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unfreeze_player", target.getName()));
        target.sendMessage(CC.translate(CC.AKIRA_PREFIX, target, "unfreeze_player_target", sender.getName()));
    }

    @Command(names = "killall", weight = RankWeight.ADMIN)
    public void killAll(Player sender) {
        int count = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!(entity instanceof Player)) {
                    entity.remove();
                    count++;
                }
            }
        }
        sender.sendMessage(CC.prefix("§c" + count + "§f killed entities.", CC.AKIRA_PREFIX));
    }

    private String format(double tps) {
        int maxTps = 20;
        return ((tps > (maxTps * 0.9)) ? ChatColor.GREEN : (tps > (maxTps * 0.8)) ? ChatColor.YELLOW : ChatColor.RED)
                + ((tps > maxTps) ? "*" : "") + Math.min(Math.round(tps * 20) / 20, maxTps);
    }

    @Command(names = "iplog", weight = RankWeight.SENIOR_MOD, async = true)
    public void ipLog(Player sender, @Param(name = "player", completePlayers = true) String playerName,
                      @Param(name = "time") String durationString,
                      @Param(name = "partial", baseValue = "none", tabCompleteFlags = {"partial"}) String partialStr) {
        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", playerName));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "player_is_disguise", profile.getName()));
            return;
        }

        AltProfile clientAltProfile = bukkitEngine.getClientAPI().getIpHandler().loadAltProfile(profile.getUniqueId());
        if (clientAltProfile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_ip_log_found", profile.getName()));
            return;
        }

        boolean partial = partialStr.equalsIgnoreCase("partial");

        long duration = TimeUtil.getDuration(durationString);
        if (duration == 0 || duration == -1) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_duration", durationString));
            return;
        }

        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "iplog_start_message_time", profile.getName(), TimeUtil.getDuration(duration)));

        Flux<ClientIP> flux;
        ClientIPCollection clientIPCollection = bukkitEngine.getClientAPI().getIpHandler().getClientIPCollection();
        long minTime = System.currentTimeMillis() - duration;
        if (partial) {
            flux = clientIPCollection.loadClientIpsByIPs(minTime, clientAltProfile.getIps().stream().map(IP::getIp).toArray(String[]::new));
        } else {
            flux = clientIPCollection.loadClientIPsByOwner(minTime, clientAltProfile.getUniqueId());
        }

        List<ClientIP> clientIps = flux.collectList().block();
        StringBuilder fullText = new StringBuilder();
        if (clientIps == null || clientIps.isEmpty()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_ip_log_found", profile.getName()));
            return;
        }

        for (ClientIP clientIP : clientIps) {
            String dateFormat = FORMAT.format(clientIP.getDate());
            fullText.append("[").append(dateFormat).append("]").append(" ").append(API.getProfileHandler().getUsername(clientIP.getOwner())).append(" -> ")
                    .append(clientIP.getIp()).append(" - [ISP: ").append(clientIP.getIsp()).append(", Country: ").append(clientIP.getCountry())
                    .append(", Region: ").append(clientIP.getRegion()).append(", City: ").append(clientIP.getCity()).append("]");
            List<Punishment> activePunishments = bukkitEngine.getClientAPI().getPunishmentHandler().getActivePunishments(clientIP.getOwner(), PunishmentType.BAN);
            if (!activePunishments.isEmpty()) {
                fullText.append(" - ");
                for (Punishment punishment : activePunishments) {
                    String format = punishment.getServerType() == BukkitServerType.PRACTICE ? "Practice" : "UHC";
                    fullText.append("[").append(format).append(": ").append(punishment.getReason()).append("] ");
                }
            }
            fullText.append("\n");
        }

        try {
            String url = HasteBin.paste("Logs asked by: " + sender.getName() + ".\n" + "\n" + fullText);
            String format = TimeUtil.formatDate(System.currentTimeMillis());

            sendFormattedLogsMessage(sender, url, format, profile.getName());

        } catch (Exception e) {
            sender.sendMessage(CC.prefix("§c§lError while trying to generate ip-logs.", CC.AKIRA_PREFIX));
            e.printStackTrace();
        }
    }

    private void sendFormattedLogsMessage(Player player, String url, String date, String targetName) {
        player.sendMessage();

        String successMessage = StringUtil.defaultCenter(CC.translate(player, "ip_log_finished", targetName));
        player.sendMessage(successMessage);

        String linkPrefix = StringUtil.defaultCenter(CC.translate(player, "ip_log_link"));
        int adjustment = (linkPrefix.length() - CC.translate(player, "ip_log_link").length()) / 2;

        String linkText = " ".repeat(Math.max(0, adjustment)) + CC.translate(player, "ip_log_link");

        TextComponent linkComponent = new TextComponent(linkText);
        TextComponent clickable = new TextComponent("§b§l[IP LOG]");
        clickable.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        clickable.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(CC.translate(player, "ip_log_click")).create()));
        player.spigot().sendMessage(linkComponent, clickable);

        player.sendMessage();

        String warningTitle = StringUtil.defaultCenter(CC.translate(player, "ip_log_warning"));
        player.sendMessage(warningTitle);

        String warningMessage = StringUtil.defaultCenter(CC.translate(player, "ip_log_warning_2"));
        player.sendMessage(warningMessage);

        String dateInfo = StringUtil.defaultCenter("§7Date: §f" + date);
        player.sendMessage(dateInfo);

        player.sendMessage();
    }

    @Command(names = {"sens", "sensitivity"}, weight = RankWeight.MOD, async = true)
    public void sensitivity(Player player, @Param(name = "target", baseValue = "self") Player target) {
        if (target == null || !target.isOnline()) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_not_online"));
            return;
        }

        double sensitivity = bukkitEngine.getPlayerHandler().getPlayer(target).getSensitivity();
        if (sensitivity < 0) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "sensitivity_not_set", target.getName()));
        } else {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "sensitivity_value", target.getName(), SENSITIVITY_FORMAT.format(sensitivity)));
        }
    }
}
