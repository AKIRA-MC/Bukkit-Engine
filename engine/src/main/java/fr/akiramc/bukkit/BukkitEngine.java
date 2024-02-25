package fr.akiramc.bukkit;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import fr.akiramc.bukkit.bossbar.EngineBossBarHandler;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.command.impl.*;
import fr.akiramc.bukkit.command.impl.report.ReportCommand;
import fr.akiramc.bukkit.effect.EngineEffectHandler;
import fr.akiramc.bukkit.listener.*;
import fr.akiramc.bukkit.menu.EngineMenuHandler;
import fr.akiramc.bukkit.nametag.EngineNametagHandler;
import fr.akiramc.bukkit.player.EnginePlayerHandler;
import fr.akiramc.bukkit.protocol.HostAnnouncePacket;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
import fr.akiramc.bukkit.protocol.link.ProfileLinkListener;
import fr.akiramc.bukkit.protocol.menu.FriendListMenuListener;
import fr.akiramc.bukkit.protocol.menu.GrantListMenuListener;
import fr.akiramc.bukkit.protocol.menu.GuildMenuListener;
import fr.akiramc.bukkit.protocol.menu.IgnoreListMenuListener;
import fr.akiramc.bukkit.protocol.message.MessageSendListener;
import fr.akiramc.bukkit.protocol.queue.QueueProtocolListener;
import fr.akiramc.bukkit.punishments.BukkitPunishmentHandler;
import fr.akiramc.bukkit.scheduler.EngineSchedulerHandler;
import fr.akiramc.bukkit.scoreboard.EngineScoreboardHandler;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.tablist.TabListHandler;
import fr.akiramc.bukkit.tablist.TablistOverrider;
import fr.akiramc.bukkit.twofactor.AccessListener;
import fr.akiramc.bukkit.util.concurrent.CombinedExecutor;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.FriendListMenuPacket;
import fr.akiramc.shared.protocol.impl.GrantListMenuPacket;
import fr.akiramc.shared.protocol.impl.GuildMenuPacket;
import fr.akiramc.shared.protocol.impl.IgnoreListMenuPacket;
import fr.akiramc.shared.protocol.packets.link.ProfileLinkPacket;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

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

    private BukkitPunishmentHandler punishmentHandler;
    private BukkitAudiences adventure;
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

        this.punishmentHandler = new BukkitPunishmentHandler(this);
        this.adventure = BukkitAudiences.create(this);
        this.serverHandler = new ServerHandler(this);
        this.tabListHandler = new TabListHandler(this);

        PacketEvents.getAPI().init();

        this.registerListeners();
        this.registerPackets();
        this.registerCommands();
    }

    @Override
    public void setTabListOverrider(TablistOverrider tabListOverrider) {
        this.tabListHandler.setTabListOverrider(tabListOverrider);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }

    @Override
    public void sendMessage(Player player, ComponentLike message) {
        this.adventure.player(player).sendMessage(message);
    }

    @Override
    public void sendPacket(Player player, PacketWrapper<?> packet) {
        NMS.getPlayerAccess().sendPacket(player, packet);
    }

    private void registerCommands() {
        commandHandler.registerCommands(new GameModeCommand(this));
        commandHandler.registerCommands(new StopCommand(this));
        commandHandler.registerCommands(new ProfileCommand(this));
        commandHandler.registerCommands(new SettingsCommand(this));
        commandHandler.registerCommands(new UtilitiesCommand(this));
        commandHandler.registerCommands(new PunishmentCommand(this));
        commandHandler.registerCommands(new HelpCommand(this));
        commandHandler.registerCommands(new ModerationCommand(this));
        commandHandler.registerCommands(new ReportCommand(this));
        commandHandler.registerCommands(new ForwardStatsCommand());
        commandHandler.registerCommandWithSubCommands(new TwoFactorCommand(this));
    }

    private void registerListeners() {
        PluginManager pluginManager = this.getServer().getPluginManager();

        pluginManager.registerEvents(new ProfileListener(this), this);
        pluginManager.registerEvents(new ChatListener(this), this);
        pluginManager.registerEvents(new PlayerListener(this), this);
        pluginManager.registerEvents(new FreezeListener(this), this);
        pluginManager.registerEvents(new AccessListener(clientAPI), this);
        pluginManager.registerEvents(new FixListener(this), this);
    }

    private void registerPackets() {
        ProtocolHandler protocolHandler = clientAPI.getProtocolHandler();

        protocolHandler.registerAdapter(ProfileLinkPacket.class, new ProfileLinkListener(this));
        protocolHandler.registerAdapter(FriendListMenuPacket.class, new FriendListMenuListener(this));
        protocolHandler.registerAdapter(GrantListMenuPacket.class, new GrantListMenuListener(this));
        protocolHandler.registerAdapter(IgnoreListMenuPacket.class, new IgnoreListMenuListener(this));
        protocolHandler.registerAdapter(MessageSendPacket.class, new MessageSendListener(this));
        protocolHandler.registerAdapter(GuildMenuPacket.class, new GuildMenuListener(this));
        protocolHandler.registerAdapter(QueueUpdatePacket.class, new QueueProtocolListener(clientAPI.getQueueHandler()));
        protocolHandler.registerAdapter(HostAnnouncePacket.class, null);
    }
}
