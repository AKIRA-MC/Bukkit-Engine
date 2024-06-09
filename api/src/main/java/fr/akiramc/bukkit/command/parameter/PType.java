package fr.akiramc.bukkit.command.parameter;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Represents a parameter type.
 *
 * @param <T> The type of the parameter
 */
public interface PType<T> {
    /**
     * Transforms the string into the object.
     * The return value may be null if the string is not valid.
     *
     * @param sender The sender of the command
     * @param string The string to transform
     * @return The transformed object
     */
    T transform(CommandSender sender, String string);

    /**
     * Returns the list of completions for the string.
     *
     * @param sender The sender of the command
     * @param string The string to complete
     * @return The list of completions
     */
    List<String> complete(Player sender, String string);
}
