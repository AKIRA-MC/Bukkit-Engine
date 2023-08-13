package fr.rhodless.bukkit.command;

import fr.rhodless.bukkit.command.parameter.PType;

public interface CommandHandler {
    void registerCommands(Object object);

    void registerCommandWithSubCommands(Object object);

    void registerType(PType<?> from, Class<?> to);

    void registerSubCommandOverrider(SubCommandOverrider overrider);
}
