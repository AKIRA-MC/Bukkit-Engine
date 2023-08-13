package fr.rhodless.bukkit.command;

import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import org.bukkit.entity.Player;

public interface SubCommandOverrider {
    boolean overrideSubCommand(Player player, MainCommand command, String commandName, String[] args);
}
