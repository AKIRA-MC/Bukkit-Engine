package fr.akiramc.bukkit.player.command.report;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.util.chat.CC;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class ReportCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"report"})
    public void reportPlayer(Player player, @Param(name = "player") Player target) {
        if (target.equals(player)) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "report_cooldown"));
            return;
        }

        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        if (bukkitPlayer.isReportCooldown()) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "report_cooldown"));
            return;
        }

        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "functionality_not_available"));
    }
}
