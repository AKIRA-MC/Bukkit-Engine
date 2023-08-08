package fr.rhodless.bukkit.command.impl;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.menu.impl.punishments.PunishmentListMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.punishment.Punishment;
import fr.rhodless.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;

@RequiredArgsConstructor
public class PunishmentCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"casier", "c", "check"}, weight = RankWeight.MOD, async = true)
    public void checkUser(Player sender, @Param(name = "joueur", shouldTabCompletePlayers = true) String playerName) {
        Profile senderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (!senderProfile.getRanks().isModerator()) {
            sender.sendMessage(CC.error("Vous n'avez pas la permission d'éxécuter cette commande."));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        Collection<Punishment> punishments = API.getPunishmentHandler().getPunishments(profile.getUniqueId());

        bukkitEngine.getMenuHandler().openMenu(sender, new PunishmentListMenu(profile.getName(), new ArrayList<>(punishments)));
    }
}
