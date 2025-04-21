package fr.akiramc.bukkit.server.staff;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.server.staff.commands.punishment.BukkitPunishmentListener;
import fr.akiramc.bukkit.server.staff.commands.punishment.PunishmentCommands;
import fr.akiramc.bukkit.util.StringUtil;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltAddPacket;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltRemovePacket;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.protocol.*;
import fr.akiramc.shared.util.TimeUtil;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.UUID;

public class StaffHandler {
    private final BukkitEngine bukkitEngine;

    public StaffHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        CommandHandler commandHandler = bukkitEngine.getCommandHandler();
        PunishmentCommands.registerCommands(bukkitEngine, commandHandler);

        ProtocolHandler protocolHandler = bukkitEngine.getClientAPI().getProtocolHandler();

        BukkitPunishmentListener punishmentListener = new BukkitPunishmentListener(bukkitEngine, this);
        protocolHandler.registerAdapter(PunishmentAddPacket.class, punishmentListener);
        protocolHandler.registerAdapter(PunishmentRemovePacket.class, punishmentListener);
        protocolHandler.registerAdapter(PunishmentUpdatePacket.class, punishmentListener);

        protocolHandler.registerAdapter(ProfileAltRemovePacket.class, punishmentListener);
        protocolHandler.registerAdapter(ProfileAltAddPacket.class, punishmentListener);
    }

    public String getMuteComponent(UUID playerId, Punishment punishment) {
        String reason = punishment.getReason();
        boolean gridMute = !punishment.getPlayer().equals(playerId);

        List<String> muteMessages;
        if (gridMute) {
            muteMessages = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    StringUtil.defaultCenter("§c§lAKIRA Network"),
                    StringUtil.defaultCenter("§fTu ne peux pas communiquer car tu as partagé ton compte"),
                    StringUtil.defaultCenter("§fou utilisé le compte d'un autre joueur qui a été mute."),
                    "§f",
                    StringUtil.defaultCenter("§e§l» §fRaison: §bMute Evasion §7(§3" + reason + "§7) §e§l«"),
                    " ",
                    StringUtil.defaultCenter("§7[§c?§7] §fIl s'agit d'une erreur ? Faites un ticket:"),
                    StringUtil.defaultCenter("§cdiscord.gg/akiramc"),
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        } else {
            muteMessages = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    StringUtil.defaultCenter("§c§lAKIRA Network"),
                    StringUtil.defaultCenter("§fTu as été mute " + (punishment.getDuration() == -1L ? "définitivement" :
                            "temporairement") + "..."),
                    "§f",
                    StringUtil.defaultCenter("§e§l» §fRaison: §b" + reason + " §e§l«"),
                    StringUtil.defaultCenter(punishment.getDuration() == -1 ? "§e§l» §fDurée: §bDéfinitive §e§l«" :
                            "§e§l» §fExpiration: §b" + TimeUtil.formatDate(punishment.getCreationTime() + punishment.getDuration()) + " §e§l«"),
                    "§f",
                    StringUtil.defaultCenter("§7[§c?§7] §fIl s'agit d'une erreur ? Faites une réclamation:"),
                    StringUtil.defaultCenter("§cdiscord.gg/akiramc"),
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        }
        return String.join("\n", muteMessages);
    }

    public String getBanComponent(UUID playerId, Punishment punishment) {
        String reason = punishment.getReason();
        boolean gridBan = !punishment.getPlayer().equals(playerId);

        List<String> banMessage;
        if (gridBan) {
            banMessage = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    StringUtil.defaultCenter("§c§lAKIRA Network"),
                    StringUtil.defaultCenter("§fTu ne peux pas te connecter car tu as partagé ton compte"),
                    StringUtil.defaultCenter("§fou utilisé le compte d'un autre joueur qui a été banni."),
                    "§f",
                    StringUtil.defaultCenter("§e§l» §fRaison: §bBan Evasion §7(§3" + reason + "§7) §e§l«"),
                    " ",
                    StringUtil.defaultCenter("§7[§c?§7] §fIl s'agit d'une erreur ? Faites un ticket:"),
                    StringUtil.defaultCenter("§cdiscord.gg/akiramc"),
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        } else {
            banMessage = List.of(
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                    "§f",
                    StringUtil.defaultCenter("§c§lAKIRA Network"),
                    StringUtil.defaultCenter("§fTu as été banni " + (punishment.getDuration() == -1L ? "définitivement" :
                            "temporairement") + "..."),
                    "§f",
                    StringUtil.defaultCenter("§e§l» §fRaison: §b" + reason + " §e§l«"),
                    StringUtil.defaultCenter(punishment.getDuration() == -1 ? "§e§l» §fDurée: §bDéfinitive §e§l«" :
                            "§e§l» §fExpiration: §b" + TimeUtil.formatDate(punishment.getCreationTime() + punishment.getDuration()) + " §e§l«"),
                    "§f",
                    StringUtil.defaultCenter("§7[§c?§7] §fIl s'agit d'une erreur ? Faites une réclamation:"),
                    StringUtil.defaultCenter("§cdiscord.gg/akiramc"),
                    "§f",
                    "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
            );
        }
        return String.join("\n", banMessage);
    }
}
