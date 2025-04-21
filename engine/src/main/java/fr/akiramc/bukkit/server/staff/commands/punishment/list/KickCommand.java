package fr.akiramc.bukkit.server.staff.commands.punishment.list;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class KickCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "kick", weight = RankWeight.MOD_TEST)
    public void kickPlayer(CommandSender sender, @Param(name = "joueur") String targetName, @Param(name = "raison", wildcard = true) String reason) {
        if (sender instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                sender.sendMessage(CC.prefix("§cVous n'avez pas accès à cette commande.", CC.AKIRA_PREFIX));
                return;
            }
        }

        ProfileHandler profileHandler = API.getProfileHandler();
        ServerHandler serverHandler = API.getServerHandler();
        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        UUID targetUniqueId = profileHandler.getUniqueId(targetName);
        Profile profile = targetUniqueId != null ? profileHandler.loadProfile(targetUniqueId) : null;
        if (profile == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + targetName + " §cn'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (!serverHandler.isPlayerOnline(targetUniqueId)) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + targetName + " §cn'est pas connecté.", CC.AKIRA_PREFIX));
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
                sender.sendMessage(CC.prefix("§cVous ne pouvez pas kick ce joueur.", CC.AKIRA_PREFIX));
                return;
            }
        }

        UUID executor = sender instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        Punishment punishment = punishmentHandler.createPunishment(PunishmentType.KICK, BukkitServerType.ALL, profile.getUniqueId(), executor, reason);
        punishmentHandler.addPunishment(punishment);
    }
}
