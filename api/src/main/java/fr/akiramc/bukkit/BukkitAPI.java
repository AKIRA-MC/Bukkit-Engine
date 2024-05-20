package fr.akiramc.bukkit;

import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import fr.akiramc.bukkit.bossbar.BossBarHandler;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.effect.EffectHandler;
import fr.akiramc.bukkit.menu.MenuHandler;
import fr.akiramc.bukkit.nametag.NametagHandler;
import fr.akiramc.bukkit.overrider.MenuOverrider;
import fr.akiramc.bukkit.overrider.PrivateOverrider;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.player.PlayerHandler;
import fr.akiramc.bukkit.scheduler.SchedulerHandler;
import fr.akiramc.bukkit.scoreboard.ScoreboardHandler;
import fr.akiramc.bukkit.tablist.TabListAddon;
import fr.akiramc.bukkit.util.item.Heads;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ScheduledExecutorService;

public class BukkitAPI {
    private static Implementation implementation;

    public static void setImplementation(Implementation implementation) {
        if (BukkitAPI.implementation != null) {
            throw new UnsupportedOperationException("Implementation already set");
        }

        BukkitAPI.implementation = implementation;
    }

    public static ScheduledExecutorService getExecutorService() {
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

    public static BossBarHandler getBossBarHandler() {
        return implementation.getBossBarHandler();
    }

    public static SchedulerHandler getSchedulerHandler() {
        return implementation.getSchedulerHandler();
    }

    public static void setMenuOverrider(MenuOverrider menuOverrider) {
        implementation.setMenuOverrider(menuOverrider);
    }

    public static void setTabListOverrider(TabListAddon tabListOverrider) {
        implementation.setTabListOverrider(tabListOverrider);
    }

    public static void setPrivateOverrider(PrivateOverrider privateOverrider) {
        implementation.setPrivateOverrider(privateOverrider);
    }

    public static void setServerSelectorOverrider(ServerSelectorOverrider serverSelectorOverrider) {
        implementation.setServerSelectorOverrider(serverSelectorOverrider);
    }

    public static void sendMessage(Player player, ComponentLike message) {
        implementation.sendMessage(player, message);
    }

    public static void sendPacket(Player player, PacketWrapper<?> packet) {
        implementation.sendPacket(player, packet);
    }

    public static ItemStack getSafeHead(Heads heads, Player player) {
        return implementation.getSafeHead(heads, player);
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

        BossBarHandler getBossBarHandler();

        SchedulerHandler getSchedulerHandler();

        void setMenuOverrider(MenuOverrider menuOverrider);

        void setTabListOverrider(TabListAddon tabListOverrider);

        void setPrivateOverrider(PrivateOverrider privateOverrider);

        void setServerSelectorOverrider(ServerSelectorOverrider serverSelectorOverrider);

        void sendMessage(Player player, ComponentLike message);

        void sendPacket(Player player, PacketWrapper<?> packet);

        ItemStack getSafeHead(Heads heads, Player player);
    }
}
