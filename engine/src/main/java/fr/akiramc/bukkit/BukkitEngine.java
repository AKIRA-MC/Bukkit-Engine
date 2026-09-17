package fr.akiramc.bukkit;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.akiramc.bukkit.bossbar.EngineBossBarHandler;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.effect.EngineEffectHandler;
import fr.akiramc.bukkit.menu.EngineMenuHandler;
import fr.akiramc.bukkit.nametag.EngineNametagHandler;
import fr.akiramc.bukkit.overrider.BukkitMenuOverrider;
import fr.akiramc.bukkit.overrider.MenuOverrider;
import fr.akiramc.bukkit.overrider.PrivateOverrider;
import fr.akiramc.bukkit.overrider.ServerSelectorOverrider;
import fr.akiramc.bukkit.player.EnginePlayerHandler;
import fr.akiramc.bukkit.punishments.BukkitPunishmentHandler;
import fr.akiramc.bukkit.scheduler.EngineSchedulerHandler;
import fr.akiramc.bukkit.scoreboard.EngineScoreboardHandler;
import fr.akiramc.bukkit.server.ServerHandler;
import fr.akiramc.bukkit.server.cosmetic.CosmeticHandler;
import fr.akiramc.bukkit.server.lootbox.LootBoxHandler;
import fr.akiramc.bukkit.server.polar.PolarBukkitHandler;
import fr.akiramc.bukkit.server.football.FootballHandler;
import fr.akiramc.bukkit.staff.EngineStaffHandler;
import fr.akiramc.bukkit.server.tablist.TabListHandler;
import fr.akiramc.bukkit.tablist.TabListAddon;
import fr.akiramc.bukkit.tebex.EngineTebexHandler;
import fr.akiramc.bukkit.tebex.TebexConfig;
import fr.akiramc.bukkit.util.EntityHider;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.util.concurrent.CombinedExecutor;
import io.github.cdimascio.dotenv.Dotenv;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ScheduledExecutorService;

@Getter
public class BukkitEngine extends JavaPlugin implements BukkitAPI.Implementation {
    @Getter
    private static BukkitEngine instance;

    private ClientAPI clientAPI;

    private ListeningScheduledExecutorService executorService;
    private EngineCommandHandler commandHandler;
    private EngineEffectHandler effectHandler;
    private EngineScoreboardHandler scoreboardHandler;
    private EnginePlayerHandler playerHandler;
    private EngineNametagHandler nametagHandler;
    private EngineMenuHandler menuHandler;
    private EngineBossBarHandler bossBarHandler;
    private EngineSchedulerHandler schedulerHandler;
    private EngineTebexHandler tebexHandler;

    private PolarBukkitHandler polarHandler;
    private FootballHandler footballHandler;
    private BukkitPunishmentHandler punishmentHandler;
    private BukkitAudiences adventure;
    private ServerHandler serverHandler;
    private EngineStaffHandler staffHandler;
    private EntityHider entityHider;
    private CosmeticHandler cosmeticHandler;
    private LootBoxHandler lootBoxHandler;

    private TabListHandler tabListHandler = null;
    private MenuOverrider menuOverrider = null;
    private PrivateOverrider privateOverrider = null;
    private ServerSelectorOverrider serverSelectorOverrider = null;

    private String botToken;

    @Override
    public void onLoad() {
        getLogger().info("Initializing PacketEvents...");

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().getSettings().bStats(false).checkForUpdates(false).debug(false);
        PacketEvents.getAPI().load();

        getLogger().info("Initializing NMS...");
        NMS.init();

        API.setImplementation(clientAPI = new ClientAPI(Bukkit.getIp(), getServer().getPort(), this.getServer().getLogger()));
    }

    @Override
    public void onEnable() {
        instance = this;

        BukkitAPI.setImplementation(this);

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor(clientAPI, "Bukkit-Engine"));

        this.commandHandler = new EngineCommandHandler(this);
        this.effectHandler = new EngineEffectHandler(this);
        this.playerHandler = new EnginePlayerHandler(this);
        this.scoreboardHandler = new EngineScoreboardHandler(this);
        this.nametagHandler = new EngineNametagHandler(this);
        this.menuHandler = new EngineMenuHandler(this);
        this.bossBarHandler = new EngineBossBarHandler(this);
        this.schedulerHandler = new EngineSchedulerHandler(this);
        String tebexToken = System.getenv("TEBEX_TOKEN");
        if (tebexToken == null || tebexToken.isBlank()) {
            this.getLogger().warning("TEBEX_TOKEN not set, shop checkout disabled");
        } else {
            this.tebexHandler = new EngineTebexHandler(tebexToken, new TebexConfig());
        }

        this.polarHandler = new PolarBukkitHandler(this);
        this.menuOverrider = new BukkitMenuOverrider(this);
        this.punishmentHandler = new BukkitPunishmentHandler(this);
        this.serverHandler = new ServerHandler(this);
        this.staffHandler = new EngineStaffHandler(this);
        this.tabListHandler = new TabListHandler(this);
        this.adventure = BukkitAudiences.create(this);
        this.entityHider = new EntityHider(this);
        this.footballHandler = new FootballHandler(this);
        this.cosmeticHandler = new CosmeticHandler(this);
        this.lootBoxHandler = new LootBoxHandler(this);

        PacketEvents.getAPI().init();

        this.loadDiscordToken();
    }

    @Override
    public ScheduledExecutorService getExecutorService() {
        return executorService;
    }

    private void loadDiscordToken() {
        Dotenv dotenv = Dotenv.configure()
                .directory(this.getDataFolder().getAbsolutePath())
                .filename(".env")
                .ignoreIfMissing()
                .load();

        this.botToken = dotenv.get("TOKEN");
    }

    @Override
    public void setMenuOverrider(MenuOverrider menuOverrider) {
        this.menuOverrider = menuOverrider;
    }

    @Override
    public void setTabListOverrider(TabListAddon tabListOverrider) {
        this.tabListHandler.setTabListOverrider(tabListOverrider);
    }

    @Override
    public void setPrivateOverrider(PrivateOverrider privateOverrider) {
        this.privateOverrider = privateOverrider;
    }

    @Override
    public void setServerSelectorOverrider(ServerSelectorOverrider serverSelectorOverrider) {
        this.serverSelectorOverrider = serverSelectorOverrider;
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
    public boolean isLegacyVersion(Player player) {
        return player != null && Via.getAPI().getPlayerProtocolVersion(player).olderThan(ProtocolVersion.v1_8);
    }

    @Override
    public ItemStack getSafeHead(Heads heads, Player player) {
        if (player == null || Via.getAPI().getPlayerProtocolVersion(player).newerThanOrEqualTo(ProtocolVersion.v1_8)) {
            return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) SkullType.PLAYER.ordinal()).setTexture(heads.getBase()).toItemStack();
        }
        return heads.getFallback().clone();
    }

    @Override
    public void sendPacket(Player player, PacketWrapper<?> packet) {
        NMS.getPlayerAccess().sendPacket(player, packet);
    }
}
