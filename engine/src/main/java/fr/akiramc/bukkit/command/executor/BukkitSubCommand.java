package fr.akiramc.bukkit.command.executor;

import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.command.SubCommandOverrider;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.command.help.HelpCommand;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.overrider.PrivateOverrider;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.discord.Channel;
import fr.akiramc.shared.protocol.discord.DiscordMessagePacket;
import fr.akiramc.shared.protocol.discord.Field;
import fr.akiramc.shared.protocol.impl.staff.StaffBroadcastPacket;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeStatus;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.awt.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.*;
import java.util.concurrent.ForkJoinPool;

@Getter
public class BukkitSubCommand extends org.bukkit.command.Command {
    private final HelpCommand helpCommand;
    private final EngineCommandHandler handler;
    private final MainCommand mainCommand;
    private final Method[] methods;
    private final Object instance;

    public BukkitSubCommand(EngineCommandHandler handler, Object instance, MainCommand command, String usage, List<String> aliases,
                            String forcedName, Method... methods) {
        super(forcedName == null ? command.names()[0] : forcedName, command.description(), usage, aliases);

        List<Method> methodList = new ArrayList<>(Arrays.asList(methods));
        String name = command.names()[0];
        if (handler.getNonFixedObjects().containsKey(name)) {
            for (Method method : handler.getNonFixedObjects().get(name).getClass().getMethods()) {
                if (method.isAnnotationPresent(SubCommand.class)) {
                    methodList.add(method);
                }
            }
        }

        this.handler = handler;
        this.mainCommand = command;
        this.methods = methodList.toArray(new Method[0]);
        this.instance = instance;

        Map<SubCommand, Method> subCommands = new HashMap<>();
        for (Method method : methodList) {
            SubCommand subCommand = method.getAnnotation(SubCommand.class);
            if (subCommand == null) {
                continue;
            }

            if (subCommand.description().isEmpty()) {
                continue;
            }

            subCommands.put(subCommand, method);
        }

        this.helpCommand = new HelpCommand(command, subCommands);
    }

    @Override
    @SneakyThrows
    public boolean execute(CommandSender commandSender, String alias, String[] strings) {
        if (strings.length == 0 || strings[0] == null || strings[0].isEmpty()) {
            strings = new String[]{mainCommand.helpCommand()};
        }

        if (commandSender instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            ServerData currentServer = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
            PrivateOverrider overrider = handler.getBukkitEngine().getPrivateOverrider();
            boolean privateServerPermission = currentServer instanceof UHCServerData uhcServerData && uhcServerData.isPrivateServer()
                    && mainCommand.privateUnlock() && overrider != null && overrider.hasPermission(player);
            if (!profile.getRanks().hasPermission(mainCommand.weight()) && !privateServerPermission) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
                return false;
            }
        }

        if (strings[0].equals(mainCommand.helpCommand())) {
            if (!(commandSender instanceof Player)) {
                commandSender.sendMessage("This command can only be executed as a player.");
                return false;
            }
            int page = 1;
            if (strings.length > 1) {
                try {
                    page = Integer.parseInt(strings[1]);
                } catch (NumberFormatException ignored) {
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
            if (commandSender instanceof Player player) {
                SubCommandOverrider overrider = handler.getSubCommandOverrider();

                if (overrider == null || !overrider.overrideSubCommand(player, mainCommand, commandName, args)) {
                    commandSender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "command_not_found", commandName));
                }
            }
            return false;
        }
        SubCommand subCommand = method.getDeclaredAnnotation(SubCommand.class);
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

            parameters.add(commandSender);
        } else {
            parameters.add(commandSender);
        }

        if (commandSender instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

            ServerData currentServer = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
            PrivateOverrider overrider = handler.getBukkitEngine().getPrivateOverrider();
            boolean privateServerPermission = currentServer instanceof UHCServerData uhcServerData && uhcServerData.isPrivateServer()
                    && subCommand.privateUnlock() && overrider != null && overrider.hasPermission(player);
            if (!profile.getRanks().hasPermission(subCommand.weight()) && !privateServerPermission) {
                commandSender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "command_not_found", commandName));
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
                                    Class<?> paramClass = method.getParameterTypes()[i];
                                    parameters.add(handler.getTypesMap().get(paramClass).transform(commandSender, param.baseValue()));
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

                        String name = subCommand.names()[0];
                        if (commandSender instanceof Player) {
                            commandSender.sendMessage(CC.usage(alias + " " + name, usage.toString()));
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
                            String name = subCommand.names()[0];
                            if (commandSender instanceof Player) {
                                commandSender.sendMessage(CC.usage(alias + " " + name, usage.toString()));
                            }
                            return false;
                        }
                        if (param.wildcard()) {
                            Class<?> paramClass = method.getParameterTypes()[index];
                            parameters.add(handler.getTypesMap().get(paramClass).transform(commandSender, param.baseValue()));
                            break;
                        } else {
                            Class<?> paramClass = method.getParameterTypes()[index];
                            parameters.add(handler.getTypesMap().get(paramClass).transform(commandSender, param.baseValue()));
                        }
                    } else if (BukkitCommand.handleCommand(commandSender, args, parameters, index, param, handler, method)) {
                        break;
                    }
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

                    if (commandSender instanceof Player player) {
                        ServerData currentServer = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
                        PrivateOverrider overrider = handler.getBukkitEngine().getPrivateOverrider();
                        boolean privateServerPermission = currentServer instanceof UHCServerData uhcServerData && uhcServerData.isPrivateServer()
                                && subCommand.privateUnlock() && uhcServerData.getPlayers().contains(player.getUniqueId()) && uhcServerData.getStatus() == ModeStatus.PLAYING && overrider != null && overrider.hasPermission(player);

                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                        if (!profile.getRanks().hasPermission(RankWeight.MOD_TEST) && privateServerPermission) {
                            handleAlert(player, profile, subCommand, (args.length == 1 ? "" : String.join(" ", Arrays.copyOfRange(args, 1, args.length))), currentServer);
                        }
                    }
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            });
        } else {
            try {
                if (!instance.getClass().isAssignableFrom(method.getDeclaringClass())) {
                    String originalCommand = handler.getNonFixedCommands().entrySet().stream()
                            .filter(stringStringEntry -> stringStringEntry.getValue().equals(this.getName()))
                            .map(Map.Entry::getKey)
                            .findFirst().orElse(null);
                    if (originalCommand != null) {
                        Object nonFixedObject = handler.getNonFixedObjects().get(originalCommand);

                        if (nonFixedObject != null) {
                            method.invoke(nonFixedObject, parameters.toArray());

                            if (commandSender instanceof Player player) {
                                ServerData currentServer = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
                                PrivateOverrider overrider = handler.getBukkitEngine().getPrivateOverrider();
                                boolean privateServerPermission = currentServer instanceof UHCServerData uhcServerData && uhcServerData.isPrivateServer()
                                        && subCommand.privateUnlock() && uhcServerData.getPlayers().contains(player.getUniqueId()) && uhcServerData.getStatus() == ModeStatus.PLAYING && overrider != null && overrider.hasPermission(player);

                                Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                                if (!profile.getRanks().hasPermission(RankWeight.MOD_TEST) && privateServerPermission) {
                                    handleAlert(player, profile, subCommand, (args.length == 1 ? "" : String.join(" ", Arrays.copyOfRange(args, 1, args.length))), currentServer);
                                }
                            }
                        }
                    }
                } else {
                    method.invoke(instance, parameters.toArray());

                    if (commandSender instanceof Player player) {
                        ServerData currentServer = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
                        PrivateOverrider overrider = handler.getBukkitEngine().getPrivateOverrider();
                        boolean privateServerPermission = currentServer instanceof UHCServerData uhcServerData && uhcServerData.isPrivateServer()
                                && subCommand.privateUnlock() && uhcServerData.getPlayers().contains(player.getUniqueId()) && uhcServerData.getStatus() == ModeStatus.PLAYING && overrider != null && overrider.hasPermission(player);

                        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                        if (!profile.getRanks().hasPermission(RankWeight.MOD_TEST) && privateServerPermission) {
                            handleAlert(player, profile, subCommand, (args.length == 1 ? "" : String.join(" ", Arrays.copyOfRange(args, 1, args.length))), currentServer);
                        }
                    }
                }
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }

        return false;
    }

    private void handleAlert(Player player, Profile profile, SubCommand subCommand, String arg, ServerData currentServer) {
        boolean announce = currentServer instanceof UHCServerData uhcServerData && !(uhcServerData.getGameMode().isUnlimitedHost(uhcServerData.getHostUniqueId()) || uhcServerData.getGameMode().isUnlimitedHost(player.getUniqueId()));

        if (announce) {
            arg = "/" + mainCommand.names()[0] + " " + subCommand.names()[0] + " " + arg;
            String colored = ChatColor.GRAY + "" + ChatColor.ITALIC + "[" + player.getName() + ": A utilisé " + arg + ChatColor.GRAY + ChatColor.ITALIC + "]";
            Bukkit.broadcastMessage(colored);

            long discordCurrentTime = System.currentTimeMillis();
            DiscordMessagePacket packet = new DiscordMessagePacket(Channel.PERMISSIONS_ABUSE,
                    " <t:" + (discordCurrentTime / 1000) + ":F> `" + player.getName() + "` (<@" + profile.getDiscordId() + ">) a utilisé la commande (`" + arg + "`) " + " sur le serveur " + currentServer.getId() + (currentServer instanceof UHCServerData uhcServerData ? " à `" + TimeUtil.niceTime(uhcServerData.getGameDuration()) + "`" : "") + ".");

            ProtocolHandler protocolHandler = handler.getBukkitEngine().getClientAPI().getProtocolHandler();
            protocolHandler.sendPacket(packet);
            protocolHandler.sendPacket(new StaffBroadcastPacket(RankWeight.MOD_TEST, CC.prefix("§c" + player.getName() + "§f a utilisé la commande §8(§c" + arg + "§8)" + " sur le serveur §c" + currentServer.getId() + (currentServer instanceof UHCServerData uhcServerData ? " §8(§c" + TimeUtil.niceTime(uhcServerData.getGameDuration()) + "§8)" : "") + "§f.", CC.STAFF_PREFIX)));
        // todo remove this shit
        }
    }

    @Override
    @SneakyThrows
    public List<String> tabComplete(CommandSender sender, String s, String[] strings) {
        if (!(sender instanceof Player player)) {
            return null;
        }

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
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
                SubCommand subCommand = m.getDeclaredAnnotation(SubCommand.class);
                if (!profile.getRanks().hasPermission(subCommand.weight())) {
                    continue;
                }

                for (String str : subCommand.names()) {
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

        for (Annotation annotation : method.getParameters()[method.getParameterCount() - 1].getAnnotations()) {
            if (annotation instanceof Param tmpParam && tmpParam.wildcard()) {
                param = tmpParam;
                break;
            }
        }

        int index = args.length - 1;
        if (param == null && (args.length == 0 || args.length > (method.getParameterCount() - 1))) {
            return new ArrayList<>();
        }

        if (param == null) {
            for (Annotation annotation : method.getParameters()[args.length].getAnnotations()) {
                if (annotation instanceof Param) {
                    param = (Param) annotation;
                    break;
                }
            }
        }

        if (param == null) {
            return new ArrayList<>();
        }

        if (param.completePlayers()) {
            List<String> onlinePlayers = new ArrayList<>();
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                String arg = strings[strings.length - 1];
                if (arg.isEmpty() || onlinePlayer.getName().toLowerCase().startsWith(arg.toLowerCase())) {
                    Profile onlineProfile = handler.getBukkitEngine().getClientAPI().getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                    if (!onlineProfile.getStaff().isStaff() || player.getName().equalsIgnoreCase(onlinePlayer.getName())) {
                        onlinePlayers.add(onlinePlayer.getName());
                    }
                }
            }

            return onlinePlayers;
        }

        if (!Arrays.equals(param.tabCompleteFlags(), new String[]{""})) {
            return Arrays.asList(param.tabCompleteFlags());
        }

        Class<?> paramClass = method.getParameterTypes()[args.length];
        if (param.tabCompleteClass() != Object.class) {
            paramClass = param.tabCompleteClass();
        }
        PType<?> pType = handler.getTypesMap().get(paramClass);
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
        return hasPermission(player, true);
    }

    public boolean hasPermission(Player player, boolean sendMessage) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        if (sendMessage && !profile.getRanks().hasPermission(mainCommand.weight())) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "no_permission"));
            return false;
        }

        return profile.getRanks().hasPermission(mainCommand.weight());
    }
}
