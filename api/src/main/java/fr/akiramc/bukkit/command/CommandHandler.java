package fr.akiramc.bukkit.command;

import fr.akiramc.bukkit.command.parameter.PType;

/**
 * Represents a command handler, to register commands, sub commands and types.
 */
public interface CommandHandler {
    /**
     * Registers the commands from the object.
     *
     * @param object The object to register the commands from
     */
    void registerCommands(Object object);

    void unregisterCommands(Object object);
    /**
     * Registers the commands from the object with sub commands.
     *
     * @param object The object to register the commands from
     */
    void registerCommandWithSubCommands(Object object);

    void unregisterCommandWithSubCommands(Object object);
    /**
     * Registers the type to the class.
     *
     * @param from The type to register
     * @param to   The class to register
     */
    void registerType(PType<?> from, Class<?> to);

    /**
     * Registers the sub command overrider.
     *
     * @param overrider The sub command overrider to register
     */
    void registerSubCommandOverrider(SubCommandOverrider overrider);
}
