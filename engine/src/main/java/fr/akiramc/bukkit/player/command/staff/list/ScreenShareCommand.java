package fr.akiramc.bukkit.player.command.staff.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.player.menu.screenshare.ScreenShareMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.screenshare.ScreenShare;
import fr.akiramc.shared.screenshare.ScreenShareHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "ScreenShare", names = {"screenshare", "sslist"}, helpCommand = "help", description = "Permet de gérer la liste des screenshares", weight = 27)
public class ScreenShareCommand {
    private final BukkitEngine bukkitEngine;

    @SubCommand(names = "add", description = "Ajouter un joueur de la liste", weight = RankWeight.RESP)
    public void add(Player sender, @Param(name = "joueur", completePlayers = true) String targetName) {
        Profile profile = API.getProfileHandler().loadProfile(targetName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.prefix("§cCe joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)", CC.AKIRA_PREFIX));
            return;
        }
        ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
        ScreenShare screenShare = screenShareHandler.getScreenShare(profile.getUniqueId());

        if (screenShare != null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_already_in", targetName));
            return;
        }

        screenShareHandler.addScreenShare(profile.getUniqueId(), sender.getUniqueId());
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_added", targetName));
    }

    @SubCommand(names = "remove", description = "Supprimer un joueur de la liste", weight = RankWeight.RESP)
    public void remove(Player sender, @Param(name = "joueur", completePlayers = true) String targetName) {
        Profile profile = API.getProfileHandler().loadProfile(targetName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.prefix("§cCe joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)", CC.AKIRA_PREFIX));
            return;
        }

        ScreenShareHandler screenShareHandler = API.getScreenShareHandler();
        ScreenShare screenShare = screenShareHandler.getScreenShare(profile.getUniqueId());

        if (screenShare == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_not_in", targetName));
            return;
        }

        screenShareHandler.removeScreenShare(screenShare);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_removed", targetName));
    }

    @SubCommand(names = "list", description = "Afficher la liste des joueurs", weight = 27, async = true)
    public void list(Player sender) {
        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getRanks().getActiveGrants().stream().noneMatch(profileGrant -> profileGrant.getRank().getWeight() == 27)) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new ScreenShareMenu());
    }
}
