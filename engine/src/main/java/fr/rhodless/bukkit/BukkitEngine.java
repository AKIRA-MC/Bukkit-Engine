package fr.rhodless.bukkit;

import com.github.retrooper.packetevents.PacketEvents;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import fr.rhodless.bukkit.bossbar.EngineBossBarHandler;
import fr.rhodless.bukkit.command.EngineCommandHandler;
import fr.rhodless.bukkit.command.impl.*;
import fr.rhodless.bukkit.effect.EngineEffectHandler;
import fr.rhodless.bukkit.listener.ChatListener;
import fr.rhodless.bukkit.listener.PlayerListener;
import fr.rhodless.bukkit.listener.ProfileListener;
import fr.rhodless.bukkit.menu.EngineMenuHandler;
import fr.rhodless.bukkit.nametag.EngineNametagHandler;
import fr.rhodless.bukkit.player.EnginePlayerHandler;
import fr.rhodless.bukkit.protocol.MessageSendPacket;
import fr.rhodless.bukkit.protocol.menu.FriendListMenuListener;
import fr.rhodless.bukkit.protocol.menu.GuildMenuListener;
import fr.rhodless.bukkit.protocol.menu.IgnoreListMenuListener;
import fr.rhodless.bukkit.protocol.message.MessageSendListener;
import fr.rhodless.bukkit.protocol.queue.QueueProtocolListener;
import fr.rhodless.bukkit.scheduler.EngineSchedulerHandler;
import fr.rhodless.bukkit.scoreboard.EngineScoreboardHandler;
import fr.rhodless.bukkit.server.ServerHandler;
import fr.rhodless.bukkit.tablist.TabListHandler;
import fr.rhodless.bukkit.util.concurrent.CombinedExecutor;
import fr.rhodless.bukkit.util.nms.access.NMS;
import fr.rhodless.shared.API;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.protocol.ProtocolHandler;
import fr.rhodless.shared.protocol.discord.Channel;
import fr.rhodless.shared.protocol.discord.DiscordMessagePacket;
import fr.rhodless.shared.protocol.discord.Field;
import fr.rhodless.shared.protocol.impl.FriendListMenuPacket;
import fr.rhodless.shared.protocol.impl.GuildMenuPacket;
import fr.rhodless.shared.protocol.impl.IgnoreListMenuPacket;
import fr.rhodless.shared.server.ServerData;
import fr.rhodless.shared.server.protocol.queue.QueueUpdatePacket;
import fr.rhodless.shared.util.TimeUtil;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
public class BukkitEngine extends JavaPlugin implements BukkitAPI.Implementation {
    @Getter
    private static BukkitEngine instance;

    private ClientAPI clientAPI;
    private ListeningScheduledExecutorService executorService;
    private EngineEffectHandler effectHandler;
    private EngineScoreboardHandler scoreboardHandler;
    private EnginePlayerHandler playerHandler;
    private EngineNametagHandler nametagHandler;
    private EngineMenuHandler menuHandler;
    private EngineCommandHandler commandHandler;
    private EngineBossBarHandler bossBarHandler;
    private EngineSchedulerHandler schedulerHandler;

    private ServerHandler serverHandler;
    private TabListHandler tabListHandler;

    @Override
    public void onLoad() {
        getLogger().info("Initializing PacketEvents...");
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().getSettings().bStats(false).checkForUpdates(false).debug(false);
        PacketEvents.getAPI().load();

        getLogger().info("Initializing NMS...");
        NMS.init(getLogger());
    }

    @Override
    public void onEnable() {
        instance = this;

        API.setImplementation(clientAPI = new ClientAPI(this.getServer().getLogger()));
        BukkitAPI.setImplementation(this);

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor("Bukkit-Engine"));

        this.effectHandler = new EngineEffectHandler(this);
        this.playerHandler = new EnginePlayerHandler(this);
        this.scoreboardHandler = new EngineScoreboardHandler(this);
        this.nametagHandler = new EngineNametagHandler(this);
        this.menuHandler = new EngineMenuHandler(this);
        this.commandHandler = new EngineCommandHandler(this);
        this.bossBarHandler = new EngineBossBarHandler(this);
        this.schedulerHandler = new EngineSchedulerHandler(this);

        this.serverHandler = new ServerHandler(this);
        this.tabListHandler = new TabListHandler(this);

        PacketEvents.getAPI().init();

        this.registerListeners();
        this.registerPackets();
        this.registerCommands();
    }

    @Override
    public void onDisable() {
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getPort());
        if (serverData == null) {
            return;
        }

        List<Field> fields = new ArrayList<>();
        fields.add(new Field("ID", serverData.getId(), true));
        fields.add(new Field("Date", TimeUtil.formatDate(serverData.getLastUpdate()), true));
        fields.add(new Field("Type", serverData.getServerType().getName(), true));
        fields.add(new Field("Nom", serverData.getName(), true));

        DiscordMessagePacket packet = new DiscordMessagePacket(
                Channel.SERVERS,
                "Nouveau Serveur",
                "Un nouveau serveur vient de se fermer. Voici les informations sur le serveur.",
                "",
                fields,
                Color.RED
        );
        API.getProtocolHandler().sendPacket(packet);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }

    private void registerCommands() {
        commandHandler.registerCommands(new GameModeCommand(this));
        commandHandler.registerCommands(new StopCommand(this));
        commandHandler.registerCommands(new ProfileCommand(this));
        commandHandler.registerCommands(new SettingsCommand(this));
        commandHandler.registerCommands(new TeleportCommand(this));
        commandHandler.registerCommands(new PunishmentCommand(this));
        commandHandler.registerCommands(new HelpCommand(this));
        commandHandler.registerCommands(new SetBlockCommand(this));
    }

    private void registerListeners() {
        PluginManager pluginManager = this.getServer().getPluginManager();

        pluginManager.registerEvents(new ProfileListener(this), this);
        pluginManager.registerEvents(new ChatListener(this), this);
        pluginManager.registerEvents(new PlayerListener(this), this);
    }

    private void registerPackets() {
        ProtocolHandler protocolHandler = clientAPI.getProtocolHandler();

        protocolHandler.registerAdapter(FriendListMenuPacket.class, new FriendListMenuListener(this));
        protocolHandler.registerAdapter(IgnoreListMenuPacket.class, new IgnoreListMenuListener(this));
        protocolHandler.registerAdapter(MessageSendPacket.class, new MessageSendListener(this));
        protocolHandler.registerAdapter(GuildMenuPacket.class, new GuildMenuListener(this));
        protocolHandler.registerAdapter(QueueUpdatePacket.class, new QueueProtocolListener(clientAPI.getQueueHandler()));
    }
}
