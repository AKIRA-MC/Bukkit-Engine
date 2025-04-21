package fr.akiramc.bukkit.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.command.executor.BukkitCommand;
import fr.akiramc.bukkit.command.executor.BukkitSubCommand;
import fr.akiramc.bukkit.command.parameter.PData;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.command.parameter.defaults.WorldType;
import fr.akiramc.bukkit.command.parameter.defaults.*;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;

@Getter
public class EngineCommandHandler implements CommandHandler {
    private final BukkitEngine bukkitEngine;
    private final HashMap<Class<?>, PType<?>> typesMap = new HashMap<>();
    private final List<org.bukkit.command.Command> simpleCommands = new ArrayList<>();

    private final Map<String, String> nonFixedCommands = new HashMap<>();
    private final Map<String, String> nonFixedMainCommand = new HashMap<>();
    private final Map<String, Object> nonFixedObjects = new HashMap<>();

    private EngineCommandMap commandMap;
    private SubCommandOverrider subCommandOverrider;
    private boolean deletedCommands = false;

    public EngineCommandHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;
        this.registerDefaultTypes();

        Bukkit.getScheduler().runTaskLater(bukkitEngine, this::deleteBukkitCommands, 10L);
    }

    /**
     * Scans all the methods in a class and checks if any is a command.
     *
     * @param object The instance of the class to scan
     */
    @Override
    public void registerCommands(Object object) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(Command.class)) {
                continue;
            }
            registerMethod(method, object);
        }

        if (deletedCommands) {
            deleteBukkitCommands();
        }
    }

    @Override
    public void registerCommandWithSubCommands(Object object) {
        if (object.getClass().getAnnotation(MainCommand.class) == null) {
            return;
        }

        MainCommand mainCommandAnnotation = object.getClass().getAnnotation(MainCommand.class);
        List<Method> methodList = new ArrayList<>();
        List<Method> methods = new ArrayList<>(Arrays.asList(object.getClass().getDeclaredMethods()));

        for (Method method : methods) {
            if (!method.isAnnotationPresent(SubCommand.class)) {
                continue;
            }
            for (int parameterIndex = 1; parameterIndex < method.getParameterTypes().length; parameterIndex++) {
                Param paramAnnotation = null;

                for (Annotation annotation : method.getParameterAnnotations()[parameterIndex]) {
                    if (annotation instanceof Param) {
                        paramAnnotation = (Param) annotation;
                        break;
                    }
                }

                if (paramAnnotation != null) {
                    Class<?> paramClass = method.getParameterTypes()[parameterIndex];
                    if (!this.typesMap.containsKey(paramClass)) {
                        bukkitEngine.getLogger().severe("[CommandHandler] Class '" + paramClass.getSimpleName() + ".class' " +
                                "does not have an assigned type adapter (did you register it?)");
                        return;
                    }
                } else {
                    bukkitEngine.getLogger().warning("[CommandHandler] Method '" + method.getName() + "' has a parameter without a " +
                            "@Param annotation.");
                    return;
                }
            }

            methodList.add(method);
        }

        String mainUsage = "/" + mainCommandAnnotation.names()[0] + " " + mainCommandAnnotation.helpCommand();
        if (!mainCommandAnnotation.usage().equalsIgnoreCase("none")) {
            mainUsage = mainCommandAnnotation.usage();
        }

        List<String> aliases = new ArrayList<>();

        for (String alias : mainCommandAnnotation.names()) {
            if (alias.equalsIgnoreCase(mainCommandAnnotation.names()[0])) {
                continue;
            }

            aliases.add(alias);
        }

        String forcedName = null;
        if (nonFixedCommands.containsKey(mainCommandAnnotation.names()[0])) {
            forcedName = nonFixedCommands.get(mainCommandAnnotation.names()[0]);
        }

        BukkitSubCommand subCommand = new BukkitSubCommand(this, object, mainCommandAnnotation, mainUsage, aliases,
                forcedName, methodList.toArray(new Method[0]));
        this.simpleCommands.add(subCommand);

        if (deletedCommands) {
            deleteBukkitCommands();
        }
    }

    @Override
    public void unregisterCommands(Object object) {
        for (org.bukkit.command.Command c : simpleCommands) {
            if (!(c instanceof BukkitCommand command)) {
                continue;
            }

            if (command.getInstance().equals(object)) {
                command.unregister(commandMap);
                commandMap.getKnownCommands().remove(command.getName());
                this.simpleCommands.remove(command);
            }
        }
    }

    @Override
    public void unregisterCommandWithSubCommands(Object object) {
        for (org.bukkit.command.Command c : simpleCommands) {
            if (!(c instanceof BukkitSubCommand command)) {
                continue;
            }

            if (command.getInstance().equals(object)) {
                command.unregister(commandMap);
                commandMap.getKnownCommands().remove(command.getName());
                this.simpleCommands.remove(command);
            }
        }
    }

    /**
     * Register a Type adapter.
     *
     * @param from the PType object to register from. (IE: new WorldType())
     * @param to   the class to return when transformed. (IE: World.class)
     */
    @Override
    public void registerType(PType<?> from, Class<?> to) {
        this.typesMap.put(to, from);
    }

    /**
     * Registers a method as a command.
     *
     * @param method   The method to register
     * @param instance The instance of the class to register the method to
     */
    private void registerMethod(Method method, Object instance) {
        Command commandAnnotation = method.getAnnotation(Command.class);
        List<PData> parameterData = new ArrayList<>();

        for (int parameterIndex = 1; parameterIndex < method.getParameterTypes().length; parameterIndex++) {
            Param paramAnnotation = null;

            for (Annotation annotation : method.getParameterAnnotations()[parameterIndex]) {
                if (annotation instanceof Param) {
                    paramAnnotation = (Param) annotation;
                    break;
                }
            }

            if (paramAnnotation != null) {
                Class<?> paramClass = method.getParameterTypes()[parameterIndex];
                if (!this.typesMap.containsKey(paramClass)) {
                    bukkitEngine.getLogger().severe("[CommandHandler] Class '" + paramClass.getSimpleName() + ".class' " +
                            "does not have an assigned type adapter (did you register it?)");
                    return;
                }
                parameterData.add(new PData(paramAnnotation, paramClass));
            } else {
                bukkitEngine.getLogger().warning("[CommandHandler] Method '" + method.getName() + "' has a parameter " +
                        "without a @Param annotation.");
                return;
            }
        }

        String name = commandAnnotation.names()[0];
        List<String> aliases = new ArrayList<>();
        for (String alias : commandAnnotation.names()) {
            if (alias.equalsIgnoreCase(name)) {
                continue;
            }
            aliases.add(alias);
        }
        StringBuilder usage = new StringBuilder("/").append(name);
        for (PData param : parameterData) {
            usage.append(" ").append(param.isRequired() ? "<" : "[").append(param.getName()).append(param.isRequired() ? ">" : "]");
        }

        BukkitCommand command = new BukkitCommand(this, method, instance, commandAnnotation, "§c" + usage, aliases);
        this.simpleCommands.add(command);
    }

    /**
     * Registers the default parameter types.
     */
    private void registerDefaultTypes() {
        registerType(new DoubleType(), double.class);
        registerType(new FloatType(), float.class);
        registerType(new IntegerType(), int.class);
        registerType(new BooleanType(), boolean.class);
        registerType(new BukkitServerTypeType(), BukkitServerType.class);
        registerType(new GameModeType(), GameMode.class);
        registerType(new MaterialType(), Material.class);
        registerType(new PotionType(), PotionEffectType.class);
        registerType(new EnchantType(), Enchantment.class);
        registerType(new StringType(), String.class);
        registerType(new PlayerType(bukkitEngine), Player.class);
        registerType(new RankType(bukkitEngine), Rank.class);
        registerType(new WorldType(), World.class);
        registerType(new SoundType(), Sound.class);
    }

    @SneakyThrows
    public void deleteBukkitCommands() {
        deletedCommands = true;

        this.changeCommandMap();
        commandMap.getKnownCommands().clear();

        Collections.reverse(this.simpleCommands);
        this.simpleCommands.forEach(command -> commandMap.register("", command));
    }

    @SneakyThrows
    private void changeCommandMap() {
        CraftServer craftServer = (CraftServer) Bukkit.getServer();
        EngineCommandMap commandMap = new EngineCommandMap(this, craftServer);
        this.commandMap = (EngineCommandMap) (craftServer.commandMap = commandMap);
    }

    @Override
    public void registerSubCommandOverrider(SubCommandOverrider overrider) {
        this.subCommandOverrider = overrider;
    }

    public static class SimpleCommand extends org.bukkit.command.Command {
        public SimpleCommand(String name) {
            super(name);
        }

        @Override
        public boolean execute(CommandSender commandSender, String s, String[] strings) {
            return false;
        }
    }
}
