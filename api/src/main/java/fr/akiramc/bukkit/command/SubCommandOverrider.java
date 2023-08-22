package fr.akiramc.bukkit.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import org.bukkit.entity.Player;

public interface SubCommandOverrider {
    boolean overrideSubCommand(Player player, MainCommand command, String commandName, String[] args);
}
