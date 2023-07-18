package fr.rhodless.bukkit.command.executor;

import fr.rhodless.bukkit.command.EngineCommandHandler;
import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import fr.rhodless.bukkit.command.help.HelpCommand;
import fr.rhodless.bukkit.command.parameter.PType;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.rank.Rank;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ForkJoinPool;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class BukkitSubCommand extends org.bukkit.command.Command {
    private final HelpCommand helpCommand;
    private final EngineCommandHandler handler;
    private final MainCommand mainCommand;
    private final Method[] methods;
    private final Object instance;


    public BukkitSubCommand(EngineCommandHandler handler, Object instance, MainCommand command, String usage, List<String> aliases, Method... methods) {
        super(command.names()[0], command.description(), usage, aliases);

        this.handler = handler;
        this.mainCommand = command;
        this.methods = methods;
        this.instance = instance;

        Map<SubCommand, Method> subCommands = new HashMap<>();
        for (Method method : methods) {
            SubCommand subCommand = method.getAnnotation(SubCommand.class);
            if (subCommand == null) continue;

            String description = subCommand.description();

            if (!description.equalsIgnoreCase("")) {
                subCommands.put(subCommand, method);
            }
        }

        this.helpCommand = new HelpCommand(command, subCommands);
    }

    @Override
    @SneakyThrows
    public boolean execute(CommandSender commandSender, String alias, String[] strings) {
        if (strings.length == 0 || strings[0] == null || strings[0].equals("")) {
            strings = new String[]{mainCommand.helpCommand()};
        }

        if (commandSender instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            Rank rank = profile.getRanks().getActiveGrant().getRank();

            if (!rank.isAdministrator()) {
                if (mainCommand.onlyMod() && !rank.isMod()) {
                    player.sendMessage(handler.getPermissionMessage());
                    return false;
                }

                if (mainCommand.onlyAdmin()) {
                    player.sendMessage(handler.getPermissionMessage());
                    return false;
                }

                if (mainCommand.weight() > rank.getWeight()) {
                    player.sendMessage(handler.getPermissionMessage());
                    return false;
                }
            }
        }

        if (strings[0].equals(mainCommand.helpCommand())) {
            if (!(commandSender instanceof Player)) {
                commandSender.sendMessage(CC.error("This command can only be executed as a player."));
                return false;
            }

            int page = 1;
            if (strings.length > 1) {
                try {
                    page = Integer.parseInt(strings[1]);
                } catch (NumberFormatException e) {
                    commandSender.sendMessage(CC.error("La page doit être un nombre."));
                    return false;
                }
            }

            helpCommand.display((Player) commandSender, alias, page);
            return false;
        }

        ArrayList<String> abc = new ArrayList<>(Arrays.asList(strings));
        String commandName = strings[0];
        abc.remove(0);
        String[] args = abc.toArray(new String[0]);
        Method method = null;
        for (Method m : methods) {
            if (Arrays.stream(m.getDeclaredAnnotation(SubCommand.class).names()).anyMatch(commandName::equalsIgnoreCase)) {
                method = m;
                break;
            }
        }
        if (method == null) {
            if (commandSender instanceof Player) {
                commandSender.sendMessage(CC.error("Il semblerait que cette sous-commande n'existe pas."));
            }
            return false;
        }
        SubCommand subCommand = method.getDeclaredAnnotation(SubCommand.class);

        List<Object> parameters = new ArrayList<>();

        if (method.getParameterTypes()[0].equals(ConsoleCommandSender.class)) {
            if (!(commandSender instanceof ConsoleCommandSender)) {
                commandSender.sendMessage(CC.error("This command can only be executed with the console."));
                return false;
            }
        }

        if (method.getParameterTypes()[0].equals(Player.class)) {
            if (!(commandSender instanceof Player)) {
                commandSender.sendMessage(CC.error("This command can only be executed as a player."));
                return false;
            }

            parameters.add(commandSender);
        } else parameters.add(commandSender);

        if (commandSender instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            Rank rank = profile.getRanks().getActiveGrant().getRank();

            if (!rank.isAdministrator()) {
                if (subCommand.onlyMod() && !rank.isMod()) {
                    commandSender.sendMessage(handler.getPermissionMessage());
                    return false;
                }

                if (subCommand.onlyAdmin()) {
                    commandSender.sendMessage(handler.getPermissionMessage());
                    return false;
                }

                if (subCommand.weight() > rank.getWeight()) {
                    commandSender.sendMessage(handler.getPermissionMessage());
                    return false;
                }
            }
        }


        if (method.getParameterTypes().length > 1) {
            for (int index = 1; index < method.getParameterTypes().length; index++) {
                Param param = null;

                for (Annotation annotation : method.getParameterAnnotations()[index]) {
                    if (annotation instanceof Param) {
                        param = (Param) annotation;
                        break;
                    }
                }

                if (param == null) {
                    return false;
                }

                if (args.length == 0) {
                    boolean bool = false;
                    int i = 0;
                    for (Annotation[] annotationArray : method.getParameterAnnotations()) {
                        for (Annotation annotation : annotationArray) {
                            if (annotation instanceof Param) {
                                param = (Param) annotation;
                                if (param.baseValue().equalsIgnoreCase("")) bool = true;
                                else
                                    parameters.add(handler.getTypesMap().get(method.getParameterTypes()[i]).transform(commandSender, param.baseValue()));
                            }
                        }
                        i++;
                    }

                    if (bool) {
                        StringBuilder usage = new StringBuilder();
                        for (Annotation[] annotations : method.getParameterAnnotations()) {
                            for (Annotation annotation : annotations) {
                                if (annotation instanceof Param) {
                                    param = (Param) annotation;
                                    usage.append(!param.baseValue().equals("") ? '[' + param.name() + ']' : '<' + param.name() + '>').append(" ");
                                }
                            }
                        }

                        String name = subCommand.names()[0];
                        if (commandSender instanceof Player) {
                            commandSender.sendMessage(CC.prefix("Merci d'utiliser §6/§e" + alias + " " + name + " §7" + usage));
                        }
                        return false;
                    }
                } else {
                    if (args.length <= index - 1 || args[index - 1] == null || args[index - 1].equals("")) {
                        if (param.baseValue().equalsIgnoreCase("")) {
                            StringBuilder usage = new StringBuilder();
                            for (Annotation[] annotations : method.getParameterAnnotations()) {
                                for (Annotation annotation : annotations) {
                                    if (annotation instanceof Param) {
                                        param = (Param) annotation;
                                        usage.append(!param.baseValue().equals("") ? '[' + param.name() + ']' : '<' + param.name() + '>').append(" ");
                                    }
                                }
                            }

                            String name = subCommand.names()[0];
                            if (commandSender instanceof Player) {
                                commandSender.sendMessage(CC.prefix("Merci d'utiliser §6/§e" + alias + " " + name + " §7" + usage));
                            }
                            return false;
                        }
                        if (param.wildcard()) {
                            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSender, param.baseValue()));
                            break;
                        } else {
                            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSender, param.baseValue()));
                        }
                    } else if (param.wildcard()) {
                        StringBuilder sb = new StringBuilder();

                        for (int arg = index - 1; arg < args.length; arg++) {
                            sb.append(args[arg]).append(" ");
                        }

                        parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSender, sb.toString()));
                        break;
                    } else
                        parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSender, args[index - 1]));
                }
            }
        }

        for (Object parameter : parameters) {
            if (parameter == null) {
                return false;
            }
        }

        if (subCommand.async()) {
            Method finalMethod = method;
            ForkJoinPool.commonPool().execute(() -> {
                try {
                    finalMethod.invoke(instance, parameters.toArray());
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            });
        } else {
            try {
                method.invoke(instance, parameters.toArray());
            } catch (IllegalArgumentException ignored) {
            }
        }

        return false;
    }

    @Override
    @SneakyThrows
    public List<String> tabComplete(CommandSender sender, String s, String[] strings) {
        if (!(sender instanceof Player player)) return null;

        if (strings.length == 0 || strings[0] == null || strings[0].isEmpty()) {
            List<String> toReturn = new ArrayList<>();
            for (Method m : methods) {
                toReturn.add(m.getDeclaredAnnotation(SubCommand.class).names()[0]);
            }

            return toReturn;
        }

        Param param = null;

        ArrayList<String> abc = new ArrayList<>(Arrays.asList(strings));
        String commandName = strings[0];
        abc.remove(0);
        String[] args = abc.toArray(new String[0]);
        Method method = null;
        for (Method m : methods) {
            if (Arrays.stream(m.getDeclaredAnnotation(SubCommand.class).names()).anyMatch(commandName::equalsIgnoreCase)) {
                method = m;
                break;
            }
        }
        if (method == null) {
            List<String> toReturn = new ArrayList<>();
            for (Method m : methods) {
                for (String str : m.getDeclaredAnnotation(SubCommand.class).names()) {
                    if (str.toLowerCase().startsWith(commandName.toLowerCase())) {
                        toReturn.add(str);
                    }
                }
            }

            if (args.length == 1) {
                List<String> onlinePlayers = new ArrayList<>();
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    if (args[0].isEmpty() || onlinePlayer.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                        onlinePlayers.add(onlinePlayer.getName());
                    }
                }

                return onlinePlayers;
            }
            return toReturn;
        }

        int index = args.length - 1;
        if (args.length == 0 || args.length > (method.getParameterCount() - 1)) {
            return new ArrayList<>();
        }
        for (Annotation annotation : method.getParameters()[args.length].getAnnotations()) {
            if (annotation instanceof Param) {
                param = (Param) annotation;
                break;
            }
        }

        if (param == null) {
            return new ArrayList<>();
        }

        if (param.shouldTabCompletePlayers()) {
            List<String> onlinePlayers = new ArrayList<>();
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (args[0].isEmpty() || onlinePlayer.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    onlinePlayers.add(onlinePlayer.getName());
                }
            }

            return onlinePlayers;
        }

        if (!Arrays.equals(param.tabCompleteFlags(), new String[]{""})) {
            return (Arrays.asList(param.tabCompleteFlags()));
        }

        PType<?> pType = handler.getTypesMap().get(method.getParameterTypes()[args.length]);
        if (pType == null) return (new ArrayList<>());

        if (param.wildcard()) {

            StringBuilder sb = new StringBuilder();

            for (int arg = index; arg < args.length - 1; arg++) {
                sb.append(args[arg]).append(" ");
            }

            return (pType.complete(player, sb.toString()));

        } else {
            return (pType.complete(player, args[index]));
        }
    }

    public boolean hasPermission(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Rank rank = profile.getRanks().getActiveGrant().getRank();

        if (!rank.isAdministrator()) {
            if (mainCommand.onlyMod() && !rank.isMod()) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
            }

            if (mainCommand.onlyAdmin()) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
            }

            if (mainCommand.weight() > rank.getWeight()) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
            }
        }

        return true;
    }
}
