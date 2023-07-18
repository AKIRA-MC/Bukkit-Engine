package fr.rhodless.bukkit.command.executor;

import fr.rhodless.bukkit.command.EngineCommandHandler;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.parameter.PType;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.rank.Rank;
import lombok.SneakyThrows;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class BukkitCommand extends org.bukkit.command.Command {
    private final EngineCommandHandler handler;
    private final Command command;
    private final Method method;
    private final Object instance;

    public BukkitCommand(EngineCommandHandler engineCommandHandler, Method method, Object instance, Command command, String usage, List<String> aliases) {
        super(command.names()[0], command.description(), usage, aliases);

        this.handler = engineCommandHandler;
        this.command = command;
        this.method = method;
        this.instance = instance;
    }

    @Override
    @SneakyThrows
    public boolean execute(CommandSender commandSender, String alias, String[] args) {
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
                if (command.onlyMod() && !rank.isMod()) {
                    commandSender.sendMessage(handler.getPermissionMessage());
                    return false;
                }

                if (command.onlyAdmin()) {
                    commandSender.sendMessage(handler.getPermissionMessage());
                    return false;
                }

                if (command.weight() > rank.getWeight()) {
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

                        if (commandSender instanceof Player) {
                            commandSender.sendMessage(CC.prefix("Merci d'utiliser §6/§e" + alias + " §7" + usage));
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

                            if (commandSender instanceof Player)
                                commandSender.sendMessage(CC.prefix("Merci d'utiliser §6/§e" + alias + " §7" + usage));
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

        if (command.async()) {
            ForkJoinPool.commonPool().execute(() -> {
                try {
                    method.invoke(instance, parameters.toArray());
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            });
        } else {
            method.invoke(instance, parameters.toArray());
        }
        return false;
    }

    @Override
    @SneakyThrows
    public List<String> tabComplete(CommandSender commandSender, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return (new ArrayList<>());

        Param param = null;

        int index = args.length - 1;
        if (args.length == 0 || args.length > (method.getParameterCount() - 1)) {
            return (new ArrayList<>());
        }
        for (Annotation annotation : method.getParameters()[args.length].getAnnotations()) {
            if (annotation instanceof Param) {
                param = (Param) annotation;
                break;
            }
        }

        if (param == null) return (new ArrayList<>());
        if (!Arrays.equals(param.tabCompleteFlags(), new String[]{""}))
            return (Arrays.asList(param.tabCompleteFlags()));
        PType<?> pType = handler.getTypesMap().get(method.getParameterTypes()[args.length]);
        if (pType == null) return (new ArrayList<>());

        if (param.wildcard()) {

            StringBuilder sb = new StringBuilder();

            for (int arg = index; arg < args.length - 1; arg++) {
                sb.append(args[arg]).append(" ");
            }

            return (pType.complete(player, sb.toString()));

        } else return (pType.complete(player, args[index]));
    }

    public boolean hasPermission(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        Rank rank = profile.getRanks().getActiveGrant().getRank();

        if (!rank.isAdministrator()) {
            if (command.onlyMod() && !rank.isMod()) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
            }

            if (command.onlyAdmin()) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
            }

            if (command.weight() > rank.getWeight()) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
            }
        }

        return true;
    }
}
