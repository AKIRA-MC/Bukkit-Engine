package fr.akiramc.bukkit.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import org.bukkit.entity.Player;

/**
 * Represents a sub command overrider.
 */
public interface SubCommandOverrider {
    /**
     * Override a sub command of a main command.
     * This overrider adds the ability to process the sub command before the main command.
     *
     * @param player      The player who executed the command
     * @param command     The main command
     * @param commandName The name of the command
     * @param args        The arguments of the command
     * @return true if the sub command has been overridden, false otherwise
     */
    boolean overrideSubCommand(Player player, MainCommand command, String commandName, String[] args);
}
