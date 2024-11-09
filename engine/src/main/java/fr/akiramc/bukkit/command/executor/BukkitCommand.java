package fr.akiramc.bukkit.command.executor;

import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.overrider.PrivateOverrider;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.discord.Channel;
import fr.akiramc.shared.protocol.discord.DiscordMessagePacket;
import fr.akiramc.shared.protocol.discord.Field;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCServerData;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.awt.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

public class BukkitCommand extends org.bukkit.command.Command {
    private final EngineCommandHandler handler;
    private final Command command;
    private final Method method;
    private final Object instance;

    public BukkitCommand(EngineCommandHandler engineCommandHandler, Method method, Object instance, Command command,
                         String usage, List<String> aliases) {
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
                commandSender.sendMessage("This command can only be executed with the console.");
                return false;
            }
        }

        if (method.getParameterTypes()[0].equals(Player.class)) {
            if (!(commandSender instanceof Player)) {
                commandSender.sendMessage("This command can only be executed as a player.");
                return false;
            }
        }
        parameters.add(commandSender);

        if (commandSender instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            ServerData currentServer = API.getServerHandler().getServer(Bukkit.getPort());
            PrivateOverrider overrider = handler.getBukkitEngine().getPrivateOverrider();
            boolean privateServerPermission = currentServer instanceof UHCServerData uhcServerData && uhcServerData.isPrivateServer()
                    && command.privateUnlock() && overrider != null && overrider.hasPermission(player);
            if (!profile.getRanks().hasPermission(command.weight()) && !privateServerPermission) {
                player.sendMessage(handler.getPermissionMessage());
                return false;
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
                                if (param.baseValue().equalsIgnoreCase("")) {
                                    bool = true;
                                } else {
                                    parameters.add(handler.getTypesMap().get(method.getParameterTypes()[i])
                                            .transform(commandSender, param.baseValue()));
                                }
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
                                    usage.append(!param.baseValue().isEmpty() ? '[' + param.name() + ']' : '<' + param.name() + '>').append(" ");
                                }
                            }
                        }

                        if (commandSender instanceof Player) {
                            commandSender.sendMessage(CC.usage(alias, usage.toString()));
                        }
                        return false;
                    }
                } else {
                    if (args.length <= index - 1 || args[index - 1] == null || args[index - 1].isEmpty()) {
                        if (param.baseValue().equalsIgnoreCase("")) {
                            StringBuilder usage = new StringBuilder();
                            for (Annotation[] annotations : method.getParameterAnnotations()) {
                                for (Annotation annotation : annotations) {
                                    if (annotation instanceof Param) {
                                        param = (Param) annotation;
                                        usage.append(!param.baseValue().isEmpty() ? '[' + param.name() + ']' : '<' +
                                                param.name() + '>').append(" ");
                                    }
                                }
                            }

                            commandSender.sendMessage(CC.usage(alias, usage.toString()));
                            return false;
                        }

                        if (param.wildcard()) {
                            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index])
                                    .transform(commandSender, param.baseValue()));
                            break;
                        } else {
                            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index])
                                    .transform(commandSender, param.baseValue()));
                        }
                    } else {
                        if (handleCommand(commandSender, args, parameters, index, param, handler, method)) {
                            break;
                        }
                    }
                }
            }
        }
        for (Object parameter : parameters) {
            if (parameter == null) {
                return false;
            }
        }

        ClientAPI clientAPI = handler.getBukkitEngine().getClientAPI();
        DiscordMessagePacket packet = new DiscordMessagePacket(
                Channel.LOGS_COMMANDS,
                "Command executed",
                "Une nouvelle commande vient d'être exécutée, voici les informations sur la commande",
                "",
                Arrays.asList(
                        new Field("Exécutée par", (commandSender instanceof Player player ? player.getName() : "Console"), true),
                        new Field("Commande", command.names()[0], true),
                        new Field("Arguments", Arrays.toString(args), true),
                        new Field("Serveur", clientAPI.getServerHandler().getServerId(Bukkit.getPort()), true)
                ),
                Color.GRAY
                );

        if (command.async()) {
            ForkJoinPool.commonPool().execute(() -> {
                try {
                    method.invoke(instance, parameters.toArray());
                    //clientAPI.getProtocolHandler().sendPacket(packet);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            });
        } else {
            method.invoke(instance, parameters.toArray());
            //clientAPI.getProtocolHandler().sendPacket(packet);
        }
        return false;
    }

    static boolean handleCommand(CommandSender commandSender, String[] args, List<Object> parameters, int index, Param param,
                                 EngineCommandHandler handler, Method method) {
        if (param.wildcard()) {
            StringBuilder sb = new StringBuilder();

            for (int arg = index - 1; arg < args.length; arg++) {
                if (!sb.isEmpty()) {
                    sb.append(" ");
                }

                sb.append(args[arg]);
            }

            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSender, sb.toString()));
            return true;
        } else {
            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSender, args[index - 1]));
        }
        return false;
    }

    @Override
    @SneakyThrows
    public List<String> tabComplete(CommandSender commandSender, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) {
            return new ArrayList<>();
        }

        Param param = null;

        int index = args.length - 1;
        if (args.length == 0 || args.length > (method.getParameterCount() - 1)) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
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

        if (!Arrays.equals(param.tabCompleteFlags(), new String[]{""})) {
            return (Arrays.asList(param.tabCompleteFlags()));
        }

        if (param.completePlayers()) {
            List<String> onlinePlayers = new ArrayList<>();
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (args[index].isEmpty() || onlinePlayer.getName().toLowerCase().startsWith(args[index].toLowerCase())) {
                    Profile profile = handler.getBukkitEngine().getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());

                    if (!profile.getStaff().isStaff() || player.getName().equalsIgnoreCase(onlinePlayer.getName())) {
                        onlinePlayers.add(onlinePlayer.getName());
                    }
                }
            }

            return onlinePlayers;
        }

        PType<?> pType = handler.getTypesMap().get(method.getParameterTypes()[args.length]);
        if (pType == null) {
            return new ArrayList<>();
        }

        if (param.wildcard()) {

            StringBuilder sb = new StringBuilder();

            for (int arg = index; arg < args.length - 1; arg++) {
                if (!sb.isEmpty()) {
                    sb.append(" ");
                }

                sb.append(args[arg]);
            }

            return (pType.complete(player, sb.toString()));
        } else {
            return (pType.complete(player, args[index]));
        }
    }

    public boolean hasPermission(Player player) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        return profile.getRanks().hasPermission(command.weight());
    }
}
