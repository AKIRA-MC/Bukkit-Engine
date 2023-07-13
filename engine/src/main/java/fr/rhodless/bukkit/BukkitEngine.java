package fr.rhodless.bukkit;

import com.github.retrooper.packetevents.PacketEvents;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import fr.rhodless.bukkit.effect.EngineEffectHandler;
import fr.rhodless.bukkit.listener.ChatListener;
import fr.rhodless.bukkit.listener.ProfileListener;
import fr.rhodless.bukkit.menu.EngineMenuHandler;
import fr.rhodless.bukkit.nametag.EngineNametagHandler;
import fr.rhodless.bukkit.player.EnginePlayerHandler;
import fr.rhodless.bukkit.scoreboard.EngineScoreboardHandler;
import fr.rhodless.bukkit.server.ServerHandler;
import fr.rhodless.bukkit.tablist.TabListHandler;
import fr.rhodless.bukkit.util.concurrent.CombinedExecutor;
import fr.rhodless.bukkit.util.nms.access.NMS;
import fr.rhodless.shared.API;
import fr.rhodless.shared.ClientAPI;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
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
        PacketEvents.getAPI().init();

        API.setImplementation(clientAPI = new ClientAPI(this.getServer().getLogger()));
        BukkitAPI.setImplementation(this);

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor("Bukkit-Engine"));

        this.effectHandler = new EngineEffectHandler(this);
        this.playerHandler = new EnginePlayerHandler(this);
        this.scoreboardHandler = new EngineScoreboardHandler(this);
        this.nametagHandler = new EngineNametagHandler(this);
        this.menuHandler = new EngineMenuHandler(this);

        this.serverHandler = new ServerHandler(this);
        this.tabListHandler = new TabListHandler(this);

        this.registerListeners();
    }

    private void registerListeners() {
        PluginManager pluginManager = this.getServer().getPluginManager();

        pluginManager.registerEvents(new ProfileListener(this), this);
        pluginManager.registerEvents(new ChatListener(this), this);
    }
}
