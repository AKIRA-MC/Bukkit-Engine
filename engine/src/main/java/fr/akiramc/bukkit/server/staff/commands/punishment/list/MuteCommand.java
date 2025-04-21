package fr.akiramc.bukkit.server.staff.commands.punishment.list;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class MuteCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"mute", "tempmute"}, description = "Muter un joueur", weight = RankWeight.MOD_TEST)
    public void mutePlayer(CommandSender sender,
                           @Param(name = "joueur", completePlayers = true) String playerName,
                           @Param(name = "server") BukkitServerType serverType,
                           @Param(name = "duration") String durationString,
                           @Param(name = "raison", wildcard = true) String reason) {
        if (sender instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                sender.sendMessage(CC.prefix("§cVous n'avez pas accès à cette commande.", CC.AKIRA_PREFIX));
                return;
            }
        }

        long duration = TimeUtil.getDuration(durationString);
        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        if (duration <= 0) {
            sender.sendMessage(CC.prefix("§cVeuillez rentrer une durée valide.", CC.AKIRA_PREFIX));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + playerName + " §cn'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.prefix("§cCe joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)", CC.AKIRA_PREFIX));
            return;
        }

        if (sender instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            int targetWeight = profile.getRanks().getActiveGrant().getRank().getWeight();

            if (!playerProfile.getRanks().hasPermission(targetWeight + 1)) {
                sender.sendMessage(CC.prefix("§cVous ne pouvez pas mute ce joueur.", CC.AKIRA_PREFIX));
                return;
            }
        }

        boolean valid = punishmentHandler.getActivePunishments(profile.getUniqueId(), PunishmentType.MUTE)
                .stream().noneMatch(punishment -> punishment.getServerType() == serverType);
        if (!valid) {
            sender.sendMessage(CC.prefix("§cCe joueur a déjà un mute en cours.", CC.AKIRA_PREFIX));
            return;
        }

        UUID executor = sender instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        Punishment punishment = punishmentHandler.createPunishment(PunishmentType.MUTE, serverType, profile.getUniqueId(), executor, reason, duration);
        punishmentHandler.addPunishment(punishment);
    }
}
