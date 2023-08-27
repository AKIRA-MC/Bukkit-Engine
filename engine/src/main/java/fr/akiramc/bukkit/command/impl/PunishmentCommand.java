package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.impl.punishments.PunishmentCategoryMenu;
import fr.akiramc.bukkit.menu.impl.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.meu.PunishPlayerMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.rank.RankWeight;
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

    @Command(names = "ss", weight = RankWeight.MOD, async = true)
    public void ssPlayer(Player sender, @Param(name = "joueur", shouldTabCompletePlayers = true) String playerName) {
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

        bukkitEngine.getMenuHandler().openMenu(sender, new PunishmentCategoryMenu(profile));
    }
}
