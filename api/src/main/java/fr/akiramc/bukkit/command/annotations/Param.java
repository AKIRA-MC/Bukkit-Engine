package fr.akiramc.bukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Represents a parameter annotation for a command.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Param {
    /**
     * Defining the parameter name allows displaying the parameter name in the help command.
     * The parameter name is mandatory.
     * Moreover, the parameter name will be used for tab completion and for usage messages of the command.
     *
     * @return The name of the parameter
     */
    String name();

    /**
     * Defining the parameter as a wildcard allows considering all the remaining arguments.
     * This means it is impossible to add parameters after a wildcard parameter.
     *
     * @return Whether the parameter considers all the remaining arguments
     */
    boolean wildcard() default false;

    /**
     * Defining the default value of the parameter allows setting a default value for the parameter.
     * This means it is impossible to add parameters after a parameter with a default value.
     *
     * @return The default value of the parameter
     */
    String baseValue() default "";

    /**
     * Defining manual tab completion allows adding values to the tab completion of the parameter.
     *
     * @return The manual tab completion of the parameter
     */
    String[] tabCompleteFlags() default "";

    /**
     * Defining the parameter as a player allows completing the online players.
     *
     * @return If the command should complete the online players
     */
    boolean completePlayers() default false;

    Class<?> tabCompleteClass() default Object.class;
}
