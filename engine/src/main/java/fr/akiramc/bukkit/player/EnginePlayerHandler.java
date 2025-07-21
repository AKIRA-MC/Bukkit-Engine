package fr.akiramc.bukkit.player;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.lunarclient.apollo.event.EventBus;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.player.command.BanListCommand;
import fr.akiramc.bukkit.player.command.HelpCommand;
import fr.akiramc.bukkit.player.command.ProfileCommand;
import fr.akiramc.bukkit.player.command.SettingsCommand;
import fr.akiramc.bukkit.player.command.report.ReportCommand;
import fr.akiramc.bukkit.player.command.staff.ModerationCommand;
import fr.akiramc.bukkit.player.command.staff.PunishmentCommand;
import fr.akiramc.bukkit.player.listener.*;
import fr.akiramc.bukkit.player.sensitivity.SensitivityAnalyzer;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
import fr.akiramc.shared.API;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EnginePlayerHandler implements PlayerHandler {
    private final BukkitEngine bukkitEngine;

    @Getter
    private final Map<UUID, EngineBukkitPlayer> players = new ConcurrentHashMap<>();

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
        eventManager.registerListener(new SensitivityAnalyzer(bukkitEngine), PacketListenerPriority.NORMAL);
    }

    private void registerCommands() {
        CommandHandler commandHandler = bukkitEngine.getCommandHandler();

        commandHandler.registerCommands(new ProfileCommand(bukkitEngine));
        commandHandler.registerCommands(new BanListCommand(bukkitEngine));
        commandHandler.registerCommands(new SettingsCommand(bukkitEngine));
        commandHandler.registerCommands(new PunishmentCommand(bukkitEngine));
        commandHandler.registerCommands(new HelpCommand(bukkitEngine));
        commandHandler.registerCommands(new ModerationCommand(bukkitEngine));
        commandHandler.registerCommands(new ReportCommand(bukkitEngine));
    }

    @Override
    public EngineBukkitPlayer getPlayer(Player player) {
        return players.computeIfAbsent(player.getUniqueId(), _ -> new EngineBukkitPlayer(bukkitEngine, player));
    }

    @Override
    public EngineBukkitPlayer getPlayer(UUID uniqueId) {
        return players.get(uniqueId);
    }

    @Override
    public void unregisterPlayer(Player player) {
        players.remove(player.getUniqueId());
    }

    @Override
    public void addExperience(UUID uniqueId, int amount, String... keyReasons) {
        API.getProfileHandler().loadProfile(uniqueId, profile -> {
            StringBuilder reasons = new StringBuilder();
            for (String keyReason : keyReasons) {
                if (!reasons.isEmpty()) {
                    reasons.append(" §8& §a");
                }
                reasons.append(API.getTranslationHandler().getTranslation(profile, keyReason));
            }

            String message = API.getTranslationHandler().getTranslation(profile, "player_added_experience", String.valueOf(amount), reasons.toString());
            MessageSendPacket messageSendPacket = new MessageSendPacket(uniqueId, message);
            API.getProtocolHandler().sendPacket(messageSendPacket);

            profile.getLevel().addExperience(amount);
            API.getProfileHandler().saveProfile(profile);
        });
    }
}
