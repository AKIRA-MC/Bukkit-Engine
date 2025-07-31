package fr.akiramc.bukkit.staff;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.player.command.staff.PunishmentCommand;
import fr.akiramc.bukkit.util.StringUtil;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.bukkit.util.chat.CC;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class EngineStaffHandler implements StaffHandler {
    private final BukkitEngine bukkitEngine;

    public EngineStaffHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        CommandHandler commandHandler = bukkitEngine.getCommandHandler();
        PunishmentCommand.registerCommands(bukkitEngine, commandHandler);

        PunishmentListener punishmentListener = new PunishmentListener(bukkitEngine, this);
        API.getEventHandler().registerEvents(punishmentListener);
    }

    @Override
    public String getMuteComponent(UUID playerId, Punishment punishment) {
        String reason = punishment.getReason();
        boolean gridMute = !punishment.getPlayer().equals(playerId);
        
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            player = Bukkit.getOnlinePlayers().stream().findFirst().orElse(null);
        }
        
        String border = CC.translateOrDefault(player, "punishment_border", "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+");
        String network = StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_network_name", "§c§lAKIRA Network"));
        String discordLine = StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_discord_link", "§cdiscord.gg/akiramc"));

        List<String> muteMessages;
        if (gridMute) {
            muteMessages = List.of(
                    border,
                    "§f",
                    network,
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "mute_grid_line1", "§fTu ne peux pas communiquer car tu as partagé ton compte")),
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "mute_grid_line2", "§fou utilisé le compte d'un autre joueur qui a été mute.")),
                    "§f",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "mute_grid_reason", "§e§l» §fRaison: §bMute Evasion §7(§3{0}§7) §e§l«", reason)),
                    " ",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_error_question", "§7[§c?§7] §fIl s'agit d'une erreur ? Faites un ticket:")),
                    discordLine,
                    "§f",
                    border
            );
        } else {
            String durationText = punishment.getDuration() == -1L ? 
                CC.translateOrDefault(player, "punishment_permanently", "définitivement") : 
                CC.translateOrDefault(player, "punishment_temporarily", "temporairement");
            
            muteMessages = List.of(
                    border,
                    "§f",
                    network,
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "mute_message", "§fTu as été mute {0}...", durationText)),
                    "§f",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_reason", "§e§l» §fRaison: §b{0} §e§l«", reason)),
                    StringUtil.defaultCenter(punishment.getDuration() == -1 ? 
                        CC.translateOrDefault(player, "punishment_duration_permanent", "§e§l» §fDurée: §bDéfinitive §e§l«") :
                        CC.translateOrDefault(player, "punishment_expiration", "§e§l» §fExpiration: §b{0} §e§l«", TimeUtil.formatDate(punishment.getCreationTime() + punishment.getDuration()))),
                    "§f",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_error_appeal", "§7[§c?§7] §fIl s'agit d'une erreur ? Faites une réclamation:")),
                    discordLine,
                    "§f",
                    border
            );
        }
        return String.join("\n", muteMessages);
    }

    @Override
    public String getBanComponent(UUID playerId, Punishment punishment) {
        String reason = punishment.getReason();
        boolean gridBan = !punishment.getPlayer().equals(playerId);
        
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            player = Bukkit.getOnlinePlayers().stream().findFirst().orElse(null);
        }
        
        String border = CC.translateOrDefault(player, "punishment_border", "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+");
        String network = StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_network_name", "§c§lAKIRA Network"));
        String discordLine = StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_discord_link", "§cdiscord.gg/akiramc"));

        List<String> banMessage;
        if (gridBan) {
            banMessage = List.of(
                    border,
                    "§f",
                    network,
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "ban_grid_line1", "§fTu ne peux pas te connecter car tu as partagé ton compte")),
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "ban_grid_line2", "§fou utilisé le compte d'un autre joueur qui a été banni.")),
                    "§f",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "ban_grid_reason", "§e§l» §fRaison: §bBan Evasion §7(§3{0}§7) §e§l«", reason)),
                    " ",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_error_question", "§7[§c?§7] §fIl s'agit d'une erreur ? Faites un ticket:")),
                    discordLine,
                    "§f",
                    border
            );
        } else {
            String durationText = punishment.getDuration() == -1L ? 
                CC.translateOrDefault(player, "punishment_permanently", "définitivement") : 
                CC.translateOrDefault(player, "punishment_temporarily", "temporairement");
            
            banMessage = List.of(
                    border,
                    "§f",
                    network,
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "ban_message", "§fTu as été banni {0}...", durationText)),
                    "§f",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_reason", "§e§l» §fRaison: §b{0} §e§l«", reason)),
                    StringUtil.defaultCenter(punishment.getDuration() == -1 ? 
                        CC.translateOrDefault(player, "punishment_duration_permanent", "§e§l» §fDurée: §bDéfinitive §e§l«") :
                        CC.translateOrDefault(player, "punishment_expiration", "§e§l» §fExpiration: §b{0} §e§l«", TimeUtil.formatDate(punishment.getCreationTime() + punishment.getDuration()))),
                    "§f",
                    StringUtil.defaultCenter(CC.translateOrDefault(player, "punishment_error_appeal", "§7[§c?§7] §fIl s'agit d'une erreur ? Faites une réclamation:")),
                    discordLine,
                    "§f",
                    border
            );
        }
        return String.join("\n", banMessage);
    }
}
