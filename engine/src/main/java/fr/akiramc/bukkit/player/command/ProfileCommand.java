package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.player.menu.history.HistoryFilter;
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

    @Command(names = {"profil", "profile"}, async = true)
    public void seeProfile(Player sender, @Param(name = "joueur", completePlayers = true, baseValue = "self") String searchName) {
        Profile profile;
        if (searchName.equalsIgnoreCase("self")) {
            profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        } else {
            profile = API.getProfileHandler().loadProfile(searchName);
        }
        if (profile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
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
    public void matchHistory(Player sender, @Param(name = "joueur", completePlayers = true, baseValue = "self") String searchName) {
        Profile targetProfile = searchName.equals("self") ? API.getProfileHandler().getProfile(sender.getUniqueId()) :
                API.getProfileHandler().loadProfile(searchName);

        if (targetProfile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        Menu historyMenu = bukkitEngine.getMenuOverrider().getMatchHistoryMenu().getConstructor(Menu.class, Profile.class)
                .newInstance(null, targetProfile);
        BukkitAPI.getMenuHandler().openMenu(sender, historyMenu);
    }

    @Command(names = "match", async = true)
    public void match(Player sender, @Param(name = "id") String id) {
        UUID matchId;
        try {
            matchId = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(CC.error("L'identifiant du match est invalide."));
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());
        API.getHistoryHandler().loadHistory(matchId, historyData -> {
            if (historyData == null) {
                sender.sendMessage(CC.error("Ce match n'existe pas."));
                return;
            }

            Arrays.stream(HistoryFilter.values()).filter(historyFilter -> historyFilter != HistoryFilter.ALL)
                    .filter(historyFilter -> historyFilter.getPredicate().test(historyData)).findFirst()
                    .ifPresent(historyFilter -> bukkitEngine.getMenuHandler().openMenu(sender, historyFilter.getMenu(null, profile, historyData)));
        });
    }

    @SneakyThrows
    @Command(names = {"stats"}, async = true)
    public void seeStats(Player sender, @Param(name = "joueur", completePlayers = true, baseValue = "self") String searchName) {
        UUID target;
        String playerName;
        if (!searchName.equalsIgnoreCase("self")) {
            target = API.getProfileHandler().getUniqueId(searchName);

            if (target == null) {
                sender.sendMessage(CC.error("Ce joueur n'existe pas."));
                return;
            }

            playerName = API.getProfileHandler().getUsername(target);
        } else {
            target = sender.getUniqueId();
            playerName = sender.getName();
        }

        if (target == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        Menu statisticsMenu = bukkitEngine.getMenuOverrider().getStatisticsMenu().getConstructor(Menu.class, UUID.class, String.class)
                .newInstance(null, target, playerName);
        BukkitAPI.getMenuHandler().openMenu(sender, statisticsMenu);
    }
}
