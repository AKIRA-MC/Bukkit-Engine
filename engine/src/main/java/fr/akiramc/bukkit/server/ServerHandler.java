package fr.akiramc.bukkit.server;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.bukkit.player.protocol.MessageSendListener;
import fr.akiramc.bukkit.player.protocol.ProfileLinkListener;
import fr.akiramc.bukkit.player.protocol.menu.FriendListMenuListener;
import fr.akiramc.bukkit.player.protocol.menu.GrantListMenuListener;
import fr.akiramc.bukkit.player.protocol.menu.GuildMenuListener;
import fr.akiramc.bukkit.player.protocol.menu.IgnoreListMenuListener;
import fr.akiramc.bukkit.player.protocol.queue.QueueProtocolListener;
import fr.akiramc.bukkit.protocol.HostAnnouncePacket;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
import fr.akiramc.bukkit.server.command.*;
import fr.akiramc.bukkit.server.listener.*;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.FriendListMenuPacket;
import fr.akiramc.shared.protocol.impl.GrantListMenuPacket;
import fr.akiramc.shared.protocol.impl.GuildMenuPacket;
import fr.akiramc.shared.protocol.impl.IgnoreListMenuPacket;
import fr.akiramc.shared.protocol.impl.disguise.BukkitDisguisePacket;
import fr.akiramc.shared.protocol.packets.link.ProfileLinkPacket;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

public class ServerHandler {
    private final BukkitEngine bukkitEngine;
    private int ticks = 1;
    private boolean caughtLateTick;
    private int ticksExcessTime;
    private long lastTickTime;

    public ServerHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        this.registerPackets();
        this.registerCommands();
        this.registerListeners();
        this.startTask();
    }

    private void registerListeners() {
        PluginManager pluginManager = bukkitEngine.getServer().getPluginManager();

        EventManager eventManager = PacketEvents.getAPI().getEventManager();
        eventManager.registerListener(new FixListener(bukkitEngine));
        eventManager.registerListener(new AntiCheatListener(bukkitEngine));
        eventManager.registerListener(new DisguiseListener(bukkitEngine));

        pluginManager.registerEvents(new AccessListener(bukkitEngine.getClientAPI()), bukkitEngine);
        pluginManager.registerEvents(new DisguiseListener(bukkitEngine), bukkitEngine);
    }

    private void registerCommands() {
        CommandHandler commandHandler = bukkitEngine.getCommandHandler();

        commandHandler.registerCommands(new DebugCommands(bukkitEngine));
        commandHandler.registerCommands(new StopCommand(bukkitEngine));
        commandHandler.registerCommandWithSubCommands(new TwoFactorCommand(bukkitEngine));
        commandHandler.registerCommands(new UtilitiesCommand(bukkitEngine));
    }

    private void registerPackets() {
        ProtocolHandler protocolHandler = bukkitEngine.getClientAPI().getProtocolHandler();

        protocolHandler.registerAdapter(ProfileLinkPacket.class, new ProfileLinkListener(bukkitEngine));
        protocolHandler.registerAdapter(FriendListMenuPacket.class, new FriendListMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(GrantListMenuPacket.class, new GrantListMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(IgnoreListMenuPacket.class, new IgnoreListMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(MessageSendPacket.class, new MessageSendListener(bukkitEngine));
        protocolHandler.registerAdapter(GuildMenuPacket.class, new GuildMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(QueueUpdatePacket.class, new QueueProtocolListener(bukkitEngine.getClientAPI().getQueueHandler()));
        protocolHandler.registerAdapter(HostAnnouncePacket.class, null);
        protocolHandler.registerAdapter(BukkitDisguisePacket.class, new BukkitDisguiseListener(bukkitEngine));
    }

    private void startTask() {
        Bukkit.getScheduler().runTaskTimer(bukkitEngine, () -> {
            long time = System.currentTimeMillis();
            long lastTickDiff = (ticks == 1) ? 0L : (time - lastTickTime);

            lastTickTime = time;

            if (lastTickDiff > 50L) {
                ticksExcessTime += lastTickDiff - 50L;
                if (ticksExcessTime > 1000) {
                    ticksExcessTime = 1000;
                }
            }

            while (true) {
                bukkitEngine.getServer().getPluginManager().callEvent(new ServerTickEvent(ticks, caughtLateTick));

                ++ticks;

                if (ticksExcessTime < 50) {
                    break;
                }

                caughtLateTick = true;
                ticksExcessTime -= 50;

                // Catch players no damage ticks
                for (Player player : Bukkit.getOnlinePlayers()) {
                    NMS.getPlayerAccess().decreaseNoDamageTicks(player);
                }
            }

            caughtLateTick = false;

            // Scoreboard ticking (async)
            BukkitAPI.getExecutorService().execute(() -> bukkitEngine.getScoreboardHandler().tick(ticks));
        }, 1L, 1L);
    }
}
