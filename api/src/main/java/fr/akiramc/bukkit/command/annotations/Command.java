package fr.akiramc.bukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Represents a command annotation.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Command {
    /**
     * Returns the names of the command.
     * The first name is the main name of the command, it will be used for
     * global tab completion mainly.
     *
     * @return The names of the command
     */
    String[] names();

    /**
     * Returns the permission of the command.
     *
     * @return The permission of the command
     * @see fr.akiramc.shared.rank.RankWeight
     */
    int weight() default 0;

    /**
     * Returns if the process of the command should be done asynchronously.
     *
     * @return If the process of the command should be done asynchronously
     */
    boolean async() default false;

    /**
     * Returns the description of the command.
     * This string will most likely used in the help command.
     *
     * @return the description of the command
     */
    String description() default "";

    boolean privateUnlock() default false;
}