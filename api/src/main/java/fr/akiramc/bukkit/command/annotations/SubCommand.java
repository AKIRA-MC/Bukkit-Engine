package fr.akiramc.bukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SubCommand {
    String[] names();

    int weight() default 0;

    boolean async() default false;

    String description() default "";

    boolean disableHelp() default false;

    int priority() default 0;
}
