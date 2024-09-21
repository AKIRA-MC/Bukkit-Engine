package fr.akiramc.bukkit.player.command.staff;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.player.menu.manage.ManagePlayerMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentCategoryListMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.punishments.PunishmentCategory;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class PunishmentCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"manage", "info"}, weight = RankWeight.MOD_TEST, async = true)
    public void managerUser(Player sender, @Param(name = "joueur", completePlayers = true) String playerName) {
        Profile senderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (!senderProfile.getRanks().isModerator()) {
            sender.sendMessage(CC.prefix("§cVous n'avez pas la permission d'éxécuter cette commande.", CC.STAFF_PREFIX));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.prefix("§cCe joueur n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.error("Ce joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)"));
            return;
        }

        API.getGuildHandler().loadGuildFromPlayer(profile.getUniqueId(), guild -> {
            bukkitEngine.getMenuHandler().openMenu(sender, new ManagePlayerMenu(bukkitEngine, profile, guild));
        });
    }

    @Command(names = {"casier", "c", "check"}, weight = RankWeight.MOD_TEST, async = true)
    public void checkUser(Player sender, @Param(name = "joueur", completePlayers = true) String playerName) {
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

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.error("Ce joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)"));
            return;
        }

        bukkitEngine.getMenuHandler().openMenu(sender, new PunishmentListMenu(null, profile.getName(), profile.getUniqueId(), false));
    }

    @Command(names = "ss", weight = RankWeight.MOD_TEST, async = true)
    public void ssPlayer(Player sender, @Param(name = "joueur", completePlayers = true) String playerName) {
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

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.error("Ce joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)"));
            return;
        }

        bukkitEngine.getMenuHandler().openMenu(sender, new PunishmentCategoryListMenu(bukkitEngine, null, profile, PunishmentCategory.values()[0]));
    }
}
