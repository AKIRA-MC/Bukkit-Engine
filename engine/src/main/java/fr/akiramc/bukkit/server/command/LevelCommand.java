package fr.akiramc.bukkit.server.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.level.PrestigeType;
import fr.akiramc.shared.profile.modules.level.ProfileLevel;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@MainCommand(names = "level", displayName = "Niveau", weight = RankWeight.RESP, helpCommand = "help")
@RequiredArgsConstructor
public class LevelCommand {

    private final BukkitEngine bukkitEngine;

    /*@SubCommand(names = "setlevel", description = "Définir le niveau d'un joueur", weight = RankWeight.RESP, async = true)
    public void set(Player sender, @Param(name = "joueur", completePlayers = true) String targetName, @Param(name = "niveau") int level) {

        ProfileHandler profileHandler = API.getProfileHandler();

        Profile profile = profileHandler.loadProfile(targetName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        if (level < 0) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_level", String.valueOf(level)));
            return;
        }

        ProfileLevel profileLevel = profile.getLevel();

        if (level > profileLevel.getMaxLevel()) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "max_level", String.valueOf(profileLevel.getMaxLevel())));
            return;
        }

        profileLevel.setLevel(level);
        profileLevel.setExperience(0);
        profileLevel.setExperienceNeeded(profileLevel.updateExperienceNeeded(Math.min(level + 1, profileLevel.getMaxLevel())));
        profileHandler.saveProfile(profile);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "level_set", targetName, String.valueOf(level)));
    }*/

    @SubCommand(names = "setexperience", description = "Définir l'expérience d'un joueur", weight = RankWeight.RESP, async = true)
    public void setExperience(Player sender, @Param(name = "joueur", completePlayers = true) String targetName, @Param(name = "expérience") int experience) {

        ProfileHandler profileHandler = API.getProfileHandler();

        Profile profile = profileHandler.loadProfile(targetName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        if (experience < 0) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_experience", String.valueOf(experience)));
            return;
        }

        ProfileLevel profileLevel = profile.getLevel();
        profileLevel.setExperience(experience);
        profileHandler.saveProfile(profile);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "experience_set", targetName, String.valueOf(experience)));
    }

    @SubCommand(names = "setexperienceNeeded", description = "Définir l'expérience nécessaire pour le prochain niveau d'un joueur", weight = RankWeight.RESP, async = true)
    public void setExperienceNeeded(Player sender, @Param(name = "joueur", completePlayers = true) String targetName, @Param(name = "expérience") int experienceNeeded) {

        ProfileHandler profileHandler = API.getProfileHandler();

        Profile profile = profileHandler.loadProfile(targetName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        if (experienceNeeded < 0) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_experience_needed", String.valueOf(experienceNeeded)));
            return;
        }

        ProfileLevel profileLevel = profile.getLevel();
        profileLevel.setExperienceNeeded(experienceNeeded);
        profileHandler.saveProfile(profile);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "experience_needed_set", targetName, String.valueOf(experienceNeeded)));
    }

    @SubCommand(names = "setprestigeLevel", description = "Définir le niveau de prestige d'un joueur", weight = RankWeight.RESP, async = true)
    public void setPrestigeLevel(Player sender, @Param(name = "joueur", completePlayers = true) String targetName, @Param(name = "niveau de prestige") int prestigeLevel) {

        ProfileHandler profileHandler = API.getProfileHandler();

        Profile profile = profileHandler.loadProfile(targetName);
        if (profile == null) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "unexistant_player", targetName));
            return;
        }

        if (prestigeLevel < 0) {
            sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "invalid_prestige_level", String.valueOf(prestigeLevel)));
            return;
        }

        PrestigeType prestigeType = PrestigeType.findByLevel(prestigeLevel);
        prestigeLevel = prestigeType.getLevel();

        ProfileLevel profileLevel = profile.getLevel();
        profileLevel.setPrestigeLevel(prestigeLevel);
        profileLevel.setPrestigeType(prestigeType);
        profileHandler.saveProfile(profile);
        sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, sender, "prestige_level_set", targetName, String.valueOf(prestigeLevel)));
    }

}
