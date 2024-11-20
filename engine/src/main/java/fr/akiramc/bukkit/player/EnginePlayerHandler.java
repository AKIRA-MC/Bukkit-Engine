package fr.akiramc.bukkit.player;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.lunarclient.apollo.event.EventBus;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.player.command.HelpCommand;
import fr.akiramc.bukkit.player.command.ProfileCommand;
import fr.akiramc.bukkit.player.command.SettingsCommand;
import fr.akiramc.bukkit.player.command.report.ReportCommand;
import fr.akiramc.bukkit.player.command.staff.ModerationCommand;
import fr.akiramc.bukkit.player.command.staff.PunishmentCommand;
import fr.akiramc.bukkit.player.listener.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EnginePlayerHandler implements PlayerHandler {
    private final BukkitEngine bukkitEngine;

    private final Map<UUID, EngineBukkitPlayer> players = new HashMap<>();

    public EnginePlayerHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        registerCommands();
        registerListeners();
    }

    private void registerListeners() {
        PluginManager pluginManager = bukkitEngine.getServer().getPluginManager();

        PlayerListener playerListener = new PlayerListener(bukkitEngine);
        pluginManager.registerEvents(new ProfileListener(bukkitEngine), bukkitEngine);
        pluginManager.registerEvents(new ChatListener(bukkitEngine), bukkitEngine);
        pluginManager.registerEvents(playerListener, bukkitEngine);
        pluginManager.registerEvents(new FreezeListener(bukkitEngine), bukkitEngine);
        pluginManager.registerEvents(new FixPlayerListener(bukkitEngine), bukkitEngine);

        EventBus eventBus = EventBus.getBus();
        eventBus.register(new PlayerListener(bukkitEngine));

        EventManager eventManager = PacketEvents.getAPI().getEventManager();
        eventManager.registerListener(playerListener, PacketListenerPriority.NORMAL);
    }

    private void registerCommands() {
        CommandHandler commandHandler = bukkitEngine.getCommandHandler();

        commandHandler.registerCommands(new ProfileCommand(bukkitEngine));
        commandHandler.registerCommands(new SettingsCommand(bukkitEngine));
        commandHandler.registerCommands(new PunishmentCommand(bukkitEngine));
        commandHandler.registerCommands(new HelpCommand(bukkitEngine));
        commandHandler.registerCommands(new ModerationCommand(bukkitEngine));
        commandHandler.registerCommands(new ReportCommand(bukkitEngine));
    }

    @Override
    public EngineBukkitPlayer getPlayer(Player player) {
        if (!players.containsKey(player.getUniqueId())) {
            players.put(player.getUniqueId(), new EngineBukkitPlayer(bukkitEngine, player));
        }

        return players.get(player.getUniqueId());
    }

    @Override
    public EngineBukkitPlayer getPlayer(UUID uniqueId) {
        return players.get(uniqueId);
    }

    @Override
    public void unregisterPlayer(Player player) {
        players.remove(player.getUniqueId());
    }
}
