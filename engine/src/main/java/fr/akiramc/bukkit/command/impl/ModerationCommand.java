package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.impl.staff.ViewInventoryMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.lang.management.ManagementFactory;

@RequiredArgsConstructor
public class ModerationCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "mod", weight = RankWeight.MOD)
    public void broadcastMod(Player sender, @Param(name = "message", wildcard = true) String message) {
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(CC.prefix("§9§lMOD §9" + sender.getName() + " §8» §b" + message));
        Bukkit.broadcastMessage(" ");
    }

    @Command(names = {"softkick", "sotfkick"}, weight = RankWeight.MOD)
    public void softKick(CommandSender sender, @Param(name = "joueur") Player target, @Param(name = "reason", wildcard = true) String reason) {
        target.kickPlayer("Kick : §c" + reason);
    }

    @Command(names = "invsee", weight = RankWeight.MOD)
    public void invsee(Player player, @Param(name = "joueur") Player target) {
        BukkitAPI.getMenuHandler().openMenu(player, new ViewInventoryMenu(target));
    }

    @Command(names = {"lag", "tps"}, weight = RankWeight.MOD)
    public void execute(Player sender) {
        StringBuilder sb = new StringBuilder(" ");
        for (double tps : MinecraftServer.getServer().recentTps) {
            sb.append(format(tps));
            sb.append(", ");
        }

        long serverTime = ManagementFactory.getRuntimeMXBean().getStartTime();
        String uptime = DurationFormatUtils.formatDurationWords(System.currentTimeMillis() - serverTime, true, true);

        String tps = sb.substring(0, sb.length() - 2);

        sender.sendMessage(" ");
        sender.sendMessage("§6§lServer Info§7:");
        sender.sendMessage(" §7» §eTPS§7: §6" + tps);
        sender.sendMessage(" §7» §eUptime§7: §6" + uptime);
        sender.sendMessage(" §7» §eMemoire Max§7: §6" + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " §eMB");
        sender.sendMessage(" §7» §eMemoire Alloué§7: §6" + Runtime.getRuntime().totalMemory() / 1024 / 1024 + " §eMB");
        sender.sendMessage(" §7» §eMemoire Libre§7: §6" + Runtime.getRuntime().freeMemory() / 1024 / 1024 + " §eMB");
        sender.sendMessage("");
        sender.sendMessage("§e§lMondes§7:");

        for (World world : Bukkit.getWorlds()) {
            sender.sendMessage(" §7» §6" + world.getName() + "§7: §eChunks Load§7: §6" + world.getLoadedChunks().length + "§7, §eEntités§7: §6" + world.getEntities().size());
        }
        sender.sendMessage(" ");
    }

    @Command(names = "killall", weight = RankWeight.ADMIN)
    public void killAll(Player sender) {
//        Bukkit.getWorlds().forEach(world -> world.getEntities().stream().filter(entity -> !(entity instanceof Player)).forEach(Entity::remove));
        int count = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (!(entity instanceof Player)) {
                    entity.remove();
                    count++;
                }
            }
        }
        sender.sendMessage(CC.prefix("§c" + count + "§f entités ont été supprimées."));
    }

    private String format(double tps) {
        return ((tps > 18.0) ? ChatColor.GREEN : (tps > 16.0) ? ChatColor.YELLOW : ChatColor.RED)
                + ((tps > 20.0) ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, 20.0);
    }
}
