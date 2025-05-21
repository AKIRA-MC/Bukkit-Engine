package fr.akiramc.bukkit.player.command.staff;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.player.menu.staff.ViewInventoryMenu;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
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

import java.lang.management.ManagementFactory;

@RequiredArgsConstructor
public class ModerationCommand {
    private final BukkitEngine bukkitEngine;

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
                sb.append(format(tps));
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
            sender.sendMessage(CC.translate(sender, "tps_message", format(tps[0]), format(tps[1]), format(tps[2]),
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

    @Command(names = "unfreeze" , weight = RankWeight.MOD_TEST)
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
        int maxTps = 100;
        return ((tps > (maxTps * 0.9)) ? ChatColor.GREEN : (tps > (maxTps * 0.8)) ? ChatColor.YELLOW : ChatColor.RED)
                + ((tps > maxTps) ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, maxTps);
    }
}
