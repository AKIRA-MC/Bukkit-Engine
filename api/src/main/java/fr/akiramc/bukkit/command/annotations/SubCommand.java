package fr.akiramc.bukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Represents a sub command annotation.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SubCommand {
    /**
     * Returns the names of the sub command.
     * The first name will be used for tab completion.
     *
     * @return The names of the sub command
     */
    String[] names();

    /**
     * Returns the permission of the sub command.
     *
     * @return The permission of the sub command
     */
    int weight() default 0;

    /**
     * Returns if the process of the sub command should be done asynchronously.
     *
     * @return If the process of the sub command should be done asynchronously
     */
    boolean async() default false;

    /**
     * Returns the description of the sub command.
     *
     * @return The description of the sub command
     */
    String description() default "";

    /**
     * Returns if the sub command should be hidden from the help command.
     *
     * @return If the sub command should be hidden from the help command
     */
    boolean disableHelp() default false;

    /**
     * Returns the priority of the sub command.
     *
     * @return The priority of the sub command
     */
    int priority() default 0;

    /**
     * Returns if the sub command should be used in private.
     *
     * @return If the sub command should be used in private
     */
    boolean privateUnlock() default false;
}
