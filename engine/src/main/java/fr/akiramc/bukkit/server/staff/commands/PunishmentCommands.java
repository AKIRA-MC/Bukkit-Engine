package fr.akiramc.bukkit.server.staff.commands;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.server.staff.commands.list.BanCommand;
import fr.akiramc.bukkit.server.staff.commands.list.KickCommand;
import fr.akiramc.bukkit.server.staff.commands.list.MuteCommand;
import fr.akiramc.bukkit.server.staff.commands.list.ScreenShareCommand;

public class PunishmentCommands {
    public static void registerCommands(BukkitEngine bukkitEngine, CommandHandler commandHandler) {
        commandHandler.registerCommands(new BanCommand(bukkitEngine));
        commandHandler.registerCommands(new MuteCommand(bukkitEngine));
        commandHandler.registerCommands(new KickCommand(bukkitEngine));

        commandHandler.registerCommandWithSubCommands(new ScreenShareCommand(bukkitEngine));
    }
}
