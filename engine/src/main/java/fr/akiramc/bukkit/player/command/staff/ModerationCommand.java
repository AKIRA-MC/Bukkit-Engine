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
    public void softKick(CommandSender sender, @Param(name = "joueur") Player target, @Param(name = "reason", wildcard = true) String reason) {
        target.kickPlayer("Kick: §c" + reason);
    }

    @Command(names = "invsee", weight = RankWeight.MOD_TEST)
    public void invsee(Player player, @Param(name = "joueur") Player target) {
        BukkitAPI.getMenuHandler().openMenu(player, new ViewInventoryMenu(target, null));
    }

    @Command(names = {"lag", "tps"}, weight = RankWeight.MOD_TEST)
    public void execute(Player sender) {
        StringBuilder sb = new StringBuilder(" ");
        for (double tps : MinecraftServer.getServer().recentTps) {
            sb.append(format(tps));
            sb.append(", ");
        }

        long serverTime = ManagementFactory.getRuntimeMXBean().getStartTime();
        String uptime = DurationFormatUtils.formatDurationWords(System.currentTimeMillis() - serverTime, true, true);

        String tps = sb.substring(0, sb.length() - 2);

        // todo redo and remove permission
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
            sender.sendMessage(" §7» §6" + world.getName() + "§7: §eChunks Load§7: §6" + world.getLoadedChunks().length +
                    "§7, §eEntités§7: §6" + world.getEntities().size());
        }
        sender.sendMessage(" ");
    }

    @Command(names = "freeze", weight = RankWeight.MOD_TEST)
    public void freezePlayer(Player sender, @Param(name = "player") Player target) {
        boolean frozen = target.hasMetadata("frozen");

        Profile playerProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());

        if (!playerProfile.getRanks().hasPermission(targetProfile.getRanks().getActiveGrant().getRank().getWeight())) {
            sender.sendMessage(CC.prefix("§cTu n'as pas la permission de freeze ce joueur.", CC.STAFF_PREFIX));
            return;
        }

        if (frozen) {
            target.removeMetadata("frozen", bukkitEngine);

            sender.sendMessage(CC.prefix("§aTu as unfreeze le joueur §2" + target.getName() + "§a.", CC.STAFF_PREFIX));
            target.sendMessage(CC.prefix("§aTu as été unfreeze par §2" + sender.getName() + "§a.", CC.STAFF_PREFIX));
            target.removePotionEffect(PotionEffectType.BLINDNESS);
            SitUtil.sit(target, false);
        } else {
            target.setMetadata("frozen", new FixedMetadataValue(bukkitEngine, true));

            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, Integer.MAX_VALUE, 100, false, false));

            SitUtil.sit(target, true);

            Bukkit.broadcastMessage(CC.prefix("§cLe joueur §4" + target.getName() + "§c s'est fait freeze par un modérateur.", CC.STAFF_PREFIX));

            target.closeInventory();

            new Scheduler.Builder()
                    .addSupplierCanceller(() -> !target.isOnline())
                    .addSupplierCanceller(() -> !target.hasMetadata("frozen"))
                    .asTimerTask(10 * 20)
                    .asTask(() -> {
                        target.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                        target.sendMessage();
                        target.sendMessage(" §8» §c§lTu as été freeze par un modérateur");
                        target.sendMessage();
                        target.sendMessage("  §7■ §eInfo: §7Tu as §43m §cpour rejoindre un vocal sur §4Discord§c.");
                        target.sendMessage("  §7■ §6Discord: §fdiscord.gg/akiramc");
                        target.sendMessage(" §f[§4⚠§f] §cNe pas venir sur Discord peut entraîner un ban.");
                        target.sendMessage();
                        target.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                    }).run();
        }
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
        sender.sendMessage(CC.prefix("§c" + count + "§f entités ont été supprimées.", CC.AKIRA_PREFIX));
    }

    private String format(double tps) {
        return ((tps > 18.0) ? ChatColor.GREEN : (tps > 16.0) ? ChatColor.YELLOW : ChatColor.RED)
                + ((tps > 20.0) ? "*" : "") + Math.min(Math.round(tps * 100.0) / 100.0, 20.0);
    }
}
