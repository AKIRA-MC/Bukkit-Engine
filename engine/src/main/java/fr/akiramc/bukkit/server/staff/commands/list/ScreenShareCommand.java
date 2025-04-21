package fr.akiramc.bukkit.server.staff.commands.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.player.menu.screenshare.ScreenShareMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "ScreenShare", names = {"screenshare", "sslist"}, helpCommand = "help", description = "Permet de gérer la liste des screenshares")
public class ScreenShareCommand {
    private final BukkitEngine bukkitEngine;

    @SubCommand(names = "add", description = "Ajouter un joueur de la liste", weight = RankWeight.MOD_TEST)
    public void add(Player sender, @Param(name = "joueur") String targetName) {
        UUID targetUniqueId = API.getProfileHandler().getUniqueId(targetName);
        if (targetUniqueId == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        PunishmentHandler punishmentHandler = API.getPunishmentHandler();
        if (punishmentHandler.isScreenShare(targetUniqueId)) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_already_in", targetName));
            return;
        }

        punishmentHandler.addScreenShare(targetUniqueId);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_added", targetName));
    }

    @SubCommand(names = "remove", description = "Supprimer un joueur de la liste", weight = RankWeight.MOD_TEST)
    public void remove(Player sender, @Param(name = "joueur") String targetName) {
        UUID targetUniqueId = API.getProfileHandler().getUniqueId(targetName);
        if (targetUniqueId == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        PunishmentHandler punishmentHandler = API.getPunishmentHandler();
        if (!punishmentHandler.isScreenShare(targetUniqueId)) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_not_in", targetName));
            return;
        }

        punishmentHandler.removeScreenShare(targetUniqueId);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "screenshare_removed", targetName));
    }

    @SubCommand(names = "list", description = "Afficher la liste des joueurs", weight = RankWeight.MOD_TEST, async = true)
    public void list(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new ScreenShareMenu());
    }
}
