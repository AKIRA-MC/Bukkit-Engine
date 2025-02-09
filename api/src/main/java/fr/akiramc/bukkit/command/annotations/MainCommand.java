package fr.akiramc.bukkit.command.annotations;

import org.bukkit.ChatColor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Représente une annotation de commande principale.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MainCommand {
    /**
     * The display name of the command, used for the help command.
     *
     * @return The display name of the command
     */
    String displayName();

    /**
     * Returns the names of the command.
     * The first name is the main name of the command, it will be used for
     * global tab completion mainly.
     *
     * @return The names of the command
     */
    String[] names();

    /**
     * Returns the help command of the command.
     * This string will be used to display the help of the command.
     * Using the format /{@link #names()} helpCommand()
     *
     * @return The help command of the command
     */
    String helpCommand();

    /**
     * Returns if the tab completion should be disabled.
     * Disabling the tab completion will prevent the command from being
     * tab completed on the server command list.
     *
     * @return If the tab completion should be disabled
     */
    boolean disableTabCompletion() default false;

    /**
     * Returns the permission of the command.
     *
     * @return The permission of the command
     */
    int weight() default 0;

    /**
     * This string is not used for now.
     *
     * @return The description of the command
     */
    String description() default "";

    /**
     * Returns the usage of the command.
     *
     * @return The usage of the command
     */
    String usage() default "none";

    ChatColor darkColor() default ChatColor.GOLD;

    ChatColor normalColor() default ChatColor.GOLD;

    ChatColor lightColor() default ChatColor.YELLOW;

    boolean keyDescription() default false;

    boolean privateUnlock() default false;
}
