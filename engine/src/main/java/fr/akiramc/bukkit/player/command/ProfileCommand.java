package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.settings.LanguageMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.UUID;

@RequiredArgsConstructor
public class ProfileCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"language", "lang"}, async = true)
    public void changeLanguage(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new LanguageMenu(bukkitEngine, null));
    }

    @Command(names = {"profil", "profile"}, async = true)
    public void seeProfile(Player sender, @Param(name = "player", completePlayers = true, baseValue = "self") String searchName) {
        Profile profile;
        if (searchName.equalsIgnoreCase("self")) {
            profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        } else {
            profile = API.getProfileHandler().loadProfile(searchName);
        }
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", searchName));
            return;
        }

        Guild guild = profile.getGuild();
        if (guild == null && profile.getGuildId() != null) {
            guild = API.getGuildHandler().loadGuildSync(profile.getGuildId());
        }

        bukkitEngine.getMenuHandler().openMenu(sender, new ProfileMenu(bukkitEngine, profile, guild, null));
    }

    @SneakyThrows
    @Command(names = {"matchhistory", "mh"}, async = true)
    public void matchMatch(Player sender, @Param(name = "player", completePlayers = true, baseValue = "self") String searchName) {
        Profile targetProfile = searchName.equals("self") ? API.getProfileHandler().getProfile(sender.getUniqueId()) :
                API.getProfileHandler().loadProfile(searchName);

        if (targetProfile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", searchName));
            return;
        }

        Menu MatchMenu = bukkitEngine.getMenuOverrider().getMatchMatchMenu().getConstructor(Menu.class, Profile.class)
                .newInstance(null, targetProfile);
        BukkitAPI.getMenuHandler().openMenu(sender, MatchMenu);
    }

    @Command(names = "match", async = true)
    public void match(Player sender, @Param(name = "id") String id) {
        UUID matchId;
        try {
            matchId = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_match_id"));
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        API.getMatchHandler().loadMatch(matchId, matchData -> {
            if (matchData == null) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_match_id"));
                return;
            }

            MatchFilter matchFilter = MatchFilter.getByPredicate(matchData);
            if (matchFilter == null) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_match_id"));
                return;
            }

            bukkitEngine.getMenuHandler().openMenu(sender, matchFilter.getMenu(null, profile, matchData));
        });
    }

    @SneakyThrows
    @Command(names = {"stats"}, async = true)
    public void seeStats(Player sender, @Param(name = "player", completePlayers = true, baseValue = "self") String searchName) {
        UUID target;
        String playerName;
        if (!searchName.equalsIgnoreCase("self")) {
            target = API.getProfileHandler().getUniqueId(searchName);

            if (target == null) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", searchName));
                return;
            }

            playerName = API.getProfileHandler().getUsername(target);
        } else {
            target = sender.getUniqueId();
            playerName = sender.getName();
        }

        if (target == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", searchName));
            return;
        }

        Menu statisticsMenu = bukkitEngine.getMenuOverrider().getStatisticsMenu().getConstructor(Menu.class, UUID.class, String.class)
                .newInstance(null, target, playerName);
        BukkitAPI.getMenuHandler().openMenu(sender, statisticsMenu);
    }
}
