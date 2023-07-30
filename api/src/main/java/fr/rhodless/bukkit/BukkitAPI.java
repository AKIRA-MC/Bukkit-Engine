package fr.rhodless.bukkit;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import fr.rhodless.bukkit.command.CommandHandler;
import fr.rhodless.bukkit.effect.EffectHandler;
import fr.rhodless.bukkit.menu.MenuHandler;
import fr.rhodless.bukkit.nametag.NametagHandler;
import fr.rhodless.bukkit.player.PlayerHandler;
import fr.rhodless.bukkit.scoreboard.ScoreboardHandler;
import org.bukkit.plugin.java.JavaPlugin;

public class BukkitAPI {
    private static Implementation implementation;

    public static void setImplementation(Implementation implementation) {
        if (BukkitAPI.implementation != null) {
            throw new UnsupportedOperationException("Implementation already set");
        }

        BukkitAPI.implementation = implementation;
    }

    public static ListeningScheduledExecutorService getExecutorService() {
        return implementation.getExecutorService();
    }

    public static JavaPlugin getPlugin() {
        return implementation.getPlugin();
    }

    public static EffectHandler getEffectHandler() {
        return implementation.getEffectHandler();
    }

    public static PlayerHandler getPlayerHandler() {
        return implementation.getPlayerHandler();
    }

    public static ScoreboardHandler getScoreboardHandler() {
        return implementation.getScoreboardHandler();
    }

    public static NametagHandler getNametagHandler() {
        return implementation.getNametagHandler();
    }

    public static MenuHandler getMenuHandler() {
        return implementation.getMenuHandler();
    }

    public static CommandHandler getCommandHandler() {
        return implementation.getCommandHandler();
    }

    public interface Implementation {
        ListeningScheduledExecutorService getExecutorService();

        JavaPlugin getPlugin();

        EffectHandler getEffectHandler();

        ScoreboardHandler getScoreboardHandler();

        PlayerHandler getPlayerHandler();

        NametagHandler getNametagHandler();

        MenuHandler getMenuHandler();

        CommandHandler getCommandHandler();
    }
}
