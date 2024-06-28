package fr.akiramc.bukkit.command;

import fr.akiramc.bukkit.command.executor.BukkitCommand;
import fr.akiramc.bukkit.command.executor.BukkitSubCommand;
import org.apache.commons.lang.Validate;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class EngineCommandMap extends SimpleCommandMap {
    public static final List<String> ADDITIONAL_COMMANDS = List.of("friend", "ignore", "msg", "reply", "msgoff", "msgon", "msgfriends",
            "guild");
    private static final Pattern PATTERN_ON_SPACE = Pattern.compile(" ", Pattern.LITERAL);
    private final EngineCommandHandler commandHandler;

    public EngineCommandMap(EngineCommandHandler commandHandler, Server server) {
        super(server);

        this.commandHandler = commandHandler;
    }

    public Map<String, Command> getKnownCommands() {
        return this.knownCommands;
    }

    public void registerCommand(Command command) {
        this.register(command.getName(), command);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String cmdLine) {
        return this.tabComplete(sender, cmdLine, null);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String cmdLine, Location location) {
        Validate.notNull(sender, "Sender cannot be null");
        Validate.notNull(cmdLine, "Command line cannot null");
        int spaceIndex = cmdLine.indexOf(32);

        if (spaceIndex == -1) {
            ArrayList<String> completions = new ArrayList<>();
            String prefix = sender instanceof Player ? "/" : "";

            List<String> possibleCommands = new ArrayList<>();
            possibleCommands.addAll(commandHandler.getSimpleCommands().stream()
                    .filter(command -> {
                        if (!(sender instanceof Player player)) {
                            return true;
                        }

                        if (command instanceof BukkitSubCommand subCommand) {
                            return subCommand.hasPermission(player, false) && !subCommand.getMainCommand().disableTabCompletion();
                        } else if (command instanceof BukkitCommand bukkitCommand) {
                            return bukkitCommand.hasPermission(player);
                        }

                        if (commandHandler.getNonFixedCommands().containsKey(command.getName())) {
                            possibleCommands.add(commandHandler.getNonFixedCommands().get(command.getName()));
                            return false;
                        }

                        return true;
                    }).map(Command::getName)
                    .toList()
            );
            possibleCommands.addAll(ADDITIONAL_COMMANDS);

            for (String name : possibleCommands) {
                if (StringUtil.startsWithIgnoreCase(name, cmdLine)) {
                    completions.add(prefix + name);
                }
            }

            completions.sort(String.CASE_INSENSITIVE_ORDER);

            return completions;
        } else {
            String commandName = cmdLine.substring(0, spaceIndex);
            Command target = this.getCommand(commandName);

            if (target == null) {
                return null;
            } else if (!target.testPermissionSilent(sender)) {
                return null;
            } else {
                String prefix = cmdLine.substring(spaceIndex + 1);
                String[] args = PATTERN_ON_SPACE.split(prefix, -1);

                try {
                    return target.tabComplete(sender, commandName, args);
                } catch (CommandException var11) {
                    throw var11;
                } catch (Throwable var12) {
                    throw new CommandException("Unhandled exception executing tab-completer for '" + cmdLine + "' in " + target, var12);
                }
            }
        }
    }
}
