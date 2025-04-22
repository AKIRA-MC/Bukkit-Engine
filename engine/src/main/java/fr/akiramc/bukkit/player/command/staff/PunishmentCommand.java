package fr.akiramc.bukkit.player.command.staff;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.player.command.staff.list.BanCommand;
import fr.akiramc.bukkit.player.command.staff.list.KickCommand;
import fr.akiramc.bukkit.player.command.staff.list.MuteCommand;
import fr.akiramc.bukkit.player.command.staff.list.ScreenShareCommand;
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
    public void managerUser(Player sender, @Param(name = "player", completePlayers = true) String playerName) {
        Profile senderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (!senderProfile.getRanks().isModerator()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", playerName));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "player_is_disguise", profile.getName()));
            return;
        }

        API.getGuildHandler().loadGuildFromPlayer(profile.getUniqueId(), guild ->
                bukkitEngine.getMenuHandler().openMenu(sender, new ManagePlayerMenu(bukkitEngine, profile, guild, null)));
    }

    @Command(names = {"casier", "c", "check"}, weight = RankWeight.MOD_TEST, async = true)
    public void checkUser(Player sender, @Param(name = "player", completePlayers = true) String playerName) {
        Profile senderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (!senderProfile.getRanks().isModerator()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", playerName));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "player_is_disguise", profile.getName()));
            return;
        }

        bukkitEngine.getMenuHandler().openMenu(sender, new PunishmentListMenu(null, profile.getName(), profile.getUniqueId(), false));
    }

    @Command(names = "ss", weight = RankWeight.MOD_TEST, async = true)
    public void ssPlayer(Player sender, @Param(name = "player", completePlayers = true) String playerName) {
        Profile senderProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (!senderProfile.getRanks().isModerator()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "no_permission"));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", playerName));
            return;
        }

        if (profile.isDisguiseProfile()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "player_is_disguise", profile.getName()));
            return;
        }

        bukkitEngine.getMenuHandler().openMenu(sender, new PunishmentCategoryListMenu(bukkitEngine, null, profile, PunishmentCategory.values()[0]));
    }

    public static void registerCommands(BukkitEngine bukkitEngine, CommandHandler commandHandler) {
        commandHandler.registerCommands(new BanCommand(bukkitEngine));
        commandHandler.registerCommands(new MuteCommand(bukkitEngine));
        commandHandler.registerCommands(new KickCommand(bukkitEngine));

        commandHandler.registerCommandWithSubCommands(new ScreenShareCommand(bukkitEngine));
    }
}
