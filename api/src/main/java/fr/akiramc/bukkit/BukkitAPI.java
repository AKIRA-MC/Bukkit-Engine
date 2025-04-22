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
import fr.akiramc.bukkit.staff.StaffHandler;
import fr.akiramc.bukkit.tablist.TabListAddon;
import fr.akiramc.bukkit.util.item.Heads;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ScheduledExecutorService;

/**
 * The main class of the Bukkit API, this class is used to access all the features of the API
 */
public class BukkitAPI {
    private static Implementation implementation;

    /**
     * Defines the implementation to use for the API, this method can only be called once
     * and must be called before any other method
     *
     * @param implementation The implementation to use
     * @throws UnsupportedOperationException If the implementation is already set
     */
    public static void setImplementation(Implementation implementation) {
        if (BukkitAPI.implementation != null) {
            throw new UnsupportedOperationException("Implementation already set");
        }

        BukkitAPI.implementation = implementation;
    }

    /**
     * Gets the executor service used by the API
     * The executor service is a scheduled executor service that can be used to schedule tasks
     * and run them asynchronously. It uses a combined thread pool to run tasks in parallel
     * <p>
     * The executor service is mainly used for database operations and other tasks that
     * should not be run on the main thread for performance reasons
     *
     * @return The executor service used by the API
     */
    public static ScheduledExecutorService getExecutorService() {
        return implementation.getExecutorService();
    }

    /**
     * Gets the plugin that is using the API
     * The plugin is used to access the plugin's data folder, configuration, and other
     * plugin-specific features
     *
     * @return The plugin that is using the API
     */
    public static JavaPlugin getPlugin() {
        return implementation.getPlugin();
    }

    /**
     * Gets the effect handler for fake entities
     * The effect handler is used to create fake entities that can be seen by specific players
     *
     * @return The effect handler for fake entities
     */
    public static EffectHandler getEffectHandler() {
        return implementation.getEffectHandler();
    }

    /**
     * Gets the player handler for managing players
     *
     * @return The bukkit player handler
     */
    public static PlayerHandler getPlayerHandler() {
        return implementation.getPlayerHandler();
    }

    /**
     * Gets the scoreboard handler for managing scoreboards
     *
     * @return The bukkit scoreboard handler
     */
    public static ScoreboardHandler getScoreboardHandler() {
        return implementation.getScoreboardHandler();
    }

    /**
     * Gets the nametag handler for managing nametags
     * The handler lets each player see a different nametag for a player
     * and can be used to create custom nametags
     *
     * @return The bukkit nametag handler
     */
    public static NametagHandler getNametagHandler() {
        return implementation.getNametagHandler();
    }

    /**
     * Gets the menu handler that handles menus, such as opening them,
     * handling interactions, and closing them
     *
     * @return The menu handler for managing menus
     */
    public static MenuHandler getMenuHandler() {
        return implementation.getMenuHandler();
    }

    /**
     * Gets the command handler that handles commands, such as registering them
     * and handling command execution
     *
     * @return The command handler for managing commands
     */
    public static CommandHandler getCommandHandler() {
        return implementation.getCommandHandler();
    }

    /**
     * Gets the boss bar handler that handles boss bars, such as creating them,
     *
     * @return The boss bar handler for managing boss bars
     */
    public static BossBarHandler getBossBarHandler() {
        return implementation.getBossBarHandler();
    }

    /**
     * Gets the scheduler handler that handles tasks, such as scheduling them
     * and running them synchronously
     * Similar scheduler to the Bukkit scheduler, but with more features
     *
     * @return The scheduler handler for managing tasks
     * @see Bukkit#getScheduler()
     */
    public static SchedulerHandler getSchedulerHandler() {
        return implementation.getSchedulerHandler();
    }

    public static StaffHandler getStaffHandler() {
        return implementation.getStaffHandler();
    }

    /**
     * Sets the menu overrider that overrides the default menu system
     * such as the settings menu, match match menu or stats menu
     *
     * @param menuOverrider The menu overrider to set
     */
    public static void setMenuOverrider(MenuOverrider menuOverrider) {
        implementation.setMenuOverrider(menuOverrider);
    }

    /**
     * Sets the tab list overrider that overrides the default tab list system
     * It is mainly used to add lines to the footer of the tab list
     *
     * @param tabListOverrider The tab list overrider to set
     */
    public static void setTabListOverrider(TabListAddon tabListOverrider) {
        implementation.setTabListOverrider(tabListOverrider);
    }

    /**
     * Sets the private overrider that overrides the default private message system
     * E.g. to add more permission to non staff in the private message system
     *
     * @param privateOverrider The private overrider to set
     */
    public static void setPrivateOverrider(PrivateOverrider privateOverrider) {
        implementation.setPrivateOverrider(privateOverrider);
    }

    /**
     * Sets the server selector overrider that overrides the default server selector system
     * to change specific buttons such as the return to center button
     *
     * @param serverSelectorOverrider The server selector overrider to set
     */
    public static void setServerSelectorOverrider(ServerSelectorOverrider serverSelectorOverrider) {
        implementation.setServerSelectorOverrider(serverSelectorOverrider);
    }

    /**
     * Sends a message to a player using the adventure component API
     *
     * @param player  The player to send the message to
     * @param message The message to send
     */
    @Deprecated
    public static void sendMessage(Player player, ComponentLike message) {
        implementation.sendMessage(player, message);
    }

    /**
     * Sends a packet to a player using the packet events API
     * The packet events API is used to send packets to players to modify their client
     *
     * @param player The player to send the packet to
     * @param packet The packet to send
     */
    public static void sendPacket(Player player, PacketWrapper<?> packet) {
        implementation.sendPacket(player, packet);
    }

    /**
     * Gets a safe head item stack for a player
     * This typically returns a fallback item if the player's version does not support player heads
     *
     * @param heads  The heads instance
     * @param player The player to get the head for
     * @return A safe head item stack for the player
     */
    public static ItemStack getSafeHead(Heads heads, Player player) {
        return implementation.getSafeHead(heads, player);
    }

    public static boolean isLegacyVersion(Player player) {
        return implementation.isLegacyVersion(player);
    }

    /**
     * The implementation of the Bukkit API
     */
    public interface Implementation {
        /**
         * @return The executor service used by the API
         * @see BukkitAPI#getExecutorService()
         */
        ScheduledExecutorService getExecutorService();

        /**
         * @return The plugin that is using the API
         * @see BukkitAPI#getPlugin()
         */
        JavaPlugin getPlugin();

        /**
         * @return The effect handler for fake entities
         * @see BukkitAPI#getEffectHandler()
         */
        EffectHandler getEffectHandler();

        /**
         * @return The scoreboard handler for managing scoreboards
         * @see BukkitAPI#getScoreboardHandler()
         */
        ScoreboardHandler getScoreboardHandler();

        /**
         * @return The player handler for managing players
         * @see BukkitAPI#getPlayerHandler()
         */
        PlayerHandler getPlayerHandler();

        /**
         * @return The nametag handler for managing nametags
         * @see BukkitAPI#getNametagHandler()
         */
        NametagHandler getNametagHandler();

        /**
         * @return The menu handler for managing menus
         * @see BukkitAPI#getMenuHandler()
         */
        MenuHandler getMenuHandler();

        /**
         * @return The command handler for managing commands
         * @see BukkitAPI#getCommandHandler()
         */
        CommandHandler getCommandHandler();

        /**
         * @return The boss bar handler for managing boss bars
         * @see BukkitAPI#getBossBarHandler()
         */
        BossBarHandler getBossBarHandler();

        /**
         * @return The scheduler handler for managing tasks
         * @see BukkitAPI#getSchedulerHandler()
         */
        SchedulerHandler getSchedulerHandler();

        StaffHandler getStaffHandler();

        /**
         * @param menuOverrider The menu overrider to set
         * @see BukkitAPI#setMenuOverrider(MenuOverrider)
         */
        void setMenuOverrider(MenuOverrider menuOverrider);

        /**
         * @param tabListOverrider The tab list overrider to set
         * @see BukkitAPI#setTabListOverrider(TabListAddon)
         */
        void setTabListOverrider(TabListAddon tabListOverrider);

        /**
         * @param privateOverrider The private overrider to set
         * @see BukkitAPI#setPrivateOverrider(PrivateOverrider)
         */
        void setPrivateOverrider(PrivateOverrider privateOverrider);

        /**
         * @param serverSelectorOverrider The server selector overrider to set
         * @see BukkitAPI#setServerSelectorOverrider(ServerSelectorOverrider)
         */
        void setServerSelectorOverrider(ServerSelectorOverrider serverSelectorOverrider);

        /**
         * @param player  The player to send the message to
         * @param message The message to send
         * @see BukkitAPI#sendMessage(Player, ComponentLike)
         */
        @Deprecated
        void sendMessage(Player player, ComponentLike message);

        /**
         * @param player The player to send the packet to
         * @param packet The packet to send
         * @see BukkitAPI#sendPacket(Player, PacketWrapper)
         */
        void sendPacket(Player player, PacketWrapper<?> packet);

        boolean isLegacyVersion(Player player);

        /**
         * @param heads  The heads instance
         * @param player The player to get the head for
         * @return A safe head item stack for the player
         * @see BukkitAPI#getSafeHead(Heads, Player)
         */
        ItemStack getSafeHead(Heads heads, Player player);
    }
}
