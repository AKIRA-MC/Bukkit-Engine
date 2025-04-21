package fr.akiramc.bukkit.server.staff.commands.punishment;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.server.staff.commands.punishment.list.*;

public class PunishmentCommands {
    public static void registerCommands(BukkitEngine bukkitEngine, CommandHandler commandHandler) {
        commandHandler.registerCommands(new BanCommand(bukkitEngine));
        commandHandler.registerCommands(new MuteCommand(bukkitEngine));
        commandHandler.registerCommands(new KickCommand(bukkitEngine));
    }
}
