package fr.akiramc.bukkit.server;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.lunarclient.apollo.event.EventBus;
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
import fr.akiramc.bukkit.scheduler.ActionRunnable;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.server.command.*;
import fr.akiramc.bukkit.server.listener.*;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.bukkit.util.nms.access.NMS;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.mode.impl.UHCMode;
import fr.akiramc.shared.mode.protocol.ModeRemovePacket;
import fr.akiramc.shared.mode.protocol.ModeUpdatePacket;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.FriendListMenuPacket;
import fr.akiramc.shared.protocol.impl.GrantListMenuPacket;
import fr.akiramc.shared.protocol.impl.GuildMenuPacket;
import fr.akiramc.shared.protocol.impl.IgnoreListMenuPacket;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.protocol.impl.link.ProfileLinkPacket;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeStatus;
import fr.akiramc.shared.server.bukkit.impl.mode.game.GameServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCBlacklist;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerHandler {
    public static List<String> LOADING = Arrays.asList(
            "▁▂▃▄▅▆▇▉▉▇▆▅▄▃▂▁",
            "▁▁▂▃▄▅▆▇▉▉▇▆▅▄▃▂",
            "▂▁▁▂▃▄▅▆▇▉▉▇▆▅▄▃",
            "▃▂▁▁▂▃▄▅▆▇▉▉▇▆▅▄",
            "▄▃▂▁▁▂▃▄▅▆▇▉▉▇▆▅",
            "▅▄▃▂▁▁▂▃▄▅▆▇▉▉▇▆",
            "▆▅▄▃▂▁▁▂▃▄▅▆▇▉▉▇",
            "▇▆▅▄▃▂▁▁▂▃▄▅▆▇▉▉",
            "▉▇▆▅▄▃▂▁▁▂▃▄▅▆▇▉",
            "▉▉▇▆▅▄▃▂▁▁▂▃▄▅▆▇",
            "▇▉▉▇▆▅▄▃▂▁▁▂▃▄▅▆",
            "▆▇▉▉▇▆▅▄▃▂▁▁▂▃▄▅",
            "▅▆▇▉▉▇▆▅▄▃▂▁▁▂▃▄",
            "▄▅▆▇▉▉▇▆▅▄▃▂▁▁▂▃",
            "▃▄▅▆▇▉▉▇▆▅▄▃▂▁▁▂",
            "▂▃▄▅▆▇▉▉▇▆▅▄▃▂▁▁"
    );

    private final BukkitEngine bukkitEngine;
    private int ticks = 1;
    private boolean caughtLateTick;
    private long ticksExcessTime;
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
        AntiCheatListener antiCheatListener = new AntiCheatListener(bukkitEngine);
        eventManager.registerListener(antiCheatListener);
        eventManager.registerListener(new DisguiseListener(bukkitEngine));
        pluginManager.registerEvents(antiCheatListener, bukkitEngine);

        EventBus eventBus = EventBus.getBus();
        eventBus.register(antiCheatListener);

        pluginManager.registerEvents(new AccessListener(bukkitEngine.getClientAPI()), bukkitEngine);
        pluginManager.registerEvents(new DisguiseListener(bukkitEngine), bukkitEngine);
    }

    private void registerCommands() {
        CommandHandler commandHandler = bukkitEngine.getCommandHandler();

        commandHandler.registerCommands(new DebugCommands(bukkitEngine));
        commandHandler.registerCommandWithSubCommands(new PlayerCommand(bukkitEngine));
        commandHandler.registerCommands(new StopCommand(bukkitEngine));
        commandHandler.registerCommandWithSubCommands(new TwoFactorCommand(bukkitEngine));
        commandHandler.registerCommands(new UtilitiesCommand(bukkitEngine));
    }

    private void registerPackets() {
        ProtocolHandler protocolHandler = bukkitEngine.getClientAPI().getProtocolHandler();

        ClientAPI clientAPI = bukkitEngine.getClientAPI();
        protocolHandler.registerAdapter(ProfileLinkPacket.class, new ProfileLinkListener(bukkitEngine));
        protocolHandler.registerAdapter(FriendListMenuPacket.class, new FriendListMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(GrantListMenuPacket.class, new GrantListMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(IgnoreListMenuPacket.class, new IgnoreListMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(MessageSendPacket.class, new MessageSendListener(bukkitEngine));
        protocolHandler.registerAdapter(GuildMenuPacket.class, new GuildMenuListener(bukkitEngine));
        protocolHandler.registerAdapter(QueueUpdatePacket.class, new QueueProtocolListener(clientAPI.getQueueHandler()));
        protocolHandler.registerAdapter(HostAnnouncePacket.class, null);
        protocolHandler.registerAdapter(PlayerDisguisePacket.class, new BukkitDisguiseListener(bukkitEngine, clientAPI.getProfileHandler()));

        BukkitModeListener bukkitModeListener = new BukkitModeListener(clientAPI.getModeHandler());
        protocolHandler.registerAdapter(ModeUpdatePacket.class, bukkitModeListener);
        protocolHandler.registerAdapter(ModeRemovePacket.class, bukkitModeListener);
    }

    public void attemptGameConnection(UHCServerData uhcServer, Player player) {
        player.closeInventory();
        API.getExecutorService().execute(() -> {
            Profile profile = API.getProfileHandler().loadProfile(player.getUniqueId());
            ProfileStaff staff = profile.getStaff();

            UHCMode mode = uhcServer.getGameMode();
            if (staff.isStaff() || (mode.hasPermission(player.getUniqueId()) || profile.getRanks().hasPermission(RankWeight.ADMIN))) {
                API.getServerHandler().sendPlayer(player.getUniqueId(), uhcServer.getId());
                return;
            }

            if (uhcServer.getStatus() == ModeStatus.FINISHED) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Le serveur est en cours de suppression.");
                player.sendMessage("  §7■ §6Raison: §eAccès interdit");
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            if (mode.isBlacklist(player.getUniqueId())) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Tu es §cblacklist§7 de ce mode de jeu.");
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            UHCBlacklist blacklist = uhcServer.getBlacklist().get(player.getUniqueId());

            if (blacklist != null) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Tu es §cblacklist§7 de cet host.");
                player.sendMessage("  §7■ §6Raison: §e" + blacklist.getReason());
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            if (uhcServer.isPrivateServer() && !uhcServer.isWhitelisted(player.getName())) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Tu n'es pas whitelist sur le serveur.");
                player.sendMessage("  §7■ §6Raison: §eAccès interdit");
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            if (mode.isQueue()) {
                API.getQueueHandler().addPlayerHostQueue(player.getUniqueId(), uhcServer.getId());
            } else {
                API.getServerHandler().sendPlayer(player.getUniqueId(), uhcServer.getId());
            }
        });
    }

    public void attemptGameConnection(GameServerData gameServer, Player player) {
        player.closeInventory();
        API.getExecutorService().execute(() -> {
            Profile profile = API.getProfileHandler().loadProfile(player.getUniqueId());
            ProfileStaff staff = profile.getStaff();

            MiniGameMode mode = gameServer.getGameMode();
            if (staff.isStaff() || mode.hasPermission(player.getUniqueId())) {
                API.getServerHandler().sendPlayer(player.getUniqueId(), gameServer.getId());
                return;
            }

            if (gameServer.getStatus() == ModeStatus.FINISHED) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Le serveur est en cours de suppression.");
                player.sendMessage("  §7■ §6Raison: §eAccès interdit");
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            if (mode.isBlacklist(player.getUniqueId())) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Tu es §cblacklist§7 de ce mode de jeu.");
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            if (gameServer.isPrivateServer() && !gameServer.isWhitelisted(player.getName())) {
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                player.sendMessage();
                player.sendMessage(" §8» §c§lAccès au serveur restreint !");
                player.sendMessage();
                player.sendMessage("  §7■ §eInfo: §7Tu n'es pas whitelist sur le serveur.");
                player.sendMessage("  §7■ §6Raison: §eAccès interdit");
                player.sendMessage();
                player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
                return;
            }

            if (mode.isQueue()) {
                API.getQueueHandler().addPlayerHostQueue(player.getUniqueId(), gameServer.getId());
            } else {
                API.getServerHandler().sendPlayer(player.getUniqueId(), gameServer.getId());
            }
        });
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

    public boolean createHost(Player player, Mode gameMode, boolean privateServer, boolean mumble, boolean vanillaMap) {
        return createHost(player, gameMode, gameMode.getServiceName(), privateServer, mumble, vanillaMap);
    }

    public void createHub(Player player) {
        createHost(player, null, "Lobby", false, false, false);
    }

    public boolean createHost(Player player, @Nullable Mode gameMode, String templateName, boolean privateServer,
                              boolean mumble, boolean vanillaMap) {
        fr.akiramc.shared.server.ServerHandler serverHandler = API.getServerHandler();
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());

        boolean isPresent = serverHandler.getServers().stream()
                .filter(serverData -> serverData instanceof ModeServerData)
                .map(serverData -> (ModeServerData) serverData)
                .filter(serverData -> gameMode != null && serverData.getGameMode().equals(gameMode) && gameMode.getPrice().isEnable())
                .anyMatch(serverData -> serverData.getHostUniqueId() != null && serverData.getHostUniqueId().equals(player.getUniqueId()) &&
                        (serverData.getStatus() == ModeStatus.WAITING || serverData.getStatus() == ModeStatus.STARTING));
        if (isPresent && !profile.getRanks().hasPermission(RankWeight.ADMIN)) {
            player.sendMessage(CC.error("Tu possèdes déjà un serveur en attente."));
            return false;
        }

        long lastCreatedServerTime = profile.getCreatedHostTime();
        if (!profile.getRanks().hasPermission(RankWeight.RESP) && System.currentTimeMillis() - lastCreatedServerTime < 1000 * 60 * 5) {
            player.sendMessage(CC.error("Tu dois attendre 5 minutes entre chaque commande de serveur."));
            return false;
        }

        profile.setCreatedHostTime(System.currentTimeMillis());
        API.getProfileHandler().saveProfile(profile);

        player.sendMessage("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+");
        player.sendMessage(" ");
        player.sendMessage(" §8» §a§lServeur commandé...");
        player.sendMessage("  §7■ §eInfo: §7Votre serveur a bien été commandé");
        if (gameMode != null) {
            player.sendMessage("  §7■ §eJeu: §c§l" + gameMode.getName());
        }
        player.sendMessage("  §7■ §eType: §7" + (privateServer ? "§cServeur Privé" : "§aServeur Public"));
        player.sendMessage(" ");
        player.sendMessage(" §f[§a?§f] §aTu y seras téléporté dans quelques instants...");
        player.sendMessage(" ");
        player.sendMessage("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+");

        try {
            Map<String, String> options = new HashMap<>(Map.of(
                    "private-server", String.valueOf(privateServer),
                    "mumble", String.valueOf(mumble),
                    "vanilla-forests", String.valueOf(vanillaMap)
            ));

            if (gameMode != null) {
                options.put("mode-id", gameMode.getId());
            }
            serverHandler.createServer(templateName, player.getUniqueId(), options, (host, port, serverName) -> {
                new Scheduler.Builder()
                        .asTimerTask(2)
                        .addSupplierCanceller(() -> !player.isOnline(), () -> serverHandler.deleteServer(serverName))
                        .addTimerCanceller(60 * 20, () -> {
                            player.sendMessage(CC.prefix("§fTon serveur n'a pas pu être §blancé§f...", CC.AKIRA_PREFIX));

                            try {
                                serverHandler.deleteServer(serverName);
                            } catch (IllegalArgumentException e) {
                                System.out.println("Server " + serverName + " not found");
                            }
                        })
                        .addSupplierCanceller(() -> serverHandler.getServer(host, port) != null, () -> {
                            player.sendMessage(CC.prefix("§fTon serveur a bien été §blancé§f ! §aTéléportation§f vers celui-ci...", CC.AKIRA_PREFIX));
                            serverHandler.sendPlayer(player.getUniqueId(), serverName);
                        }).asTask(new ActionRunnable() {
                            private int index = 0;

                            @Override
                            public void run() {
                                index++;
                                if (index >= LOADING.size()) {
                                    index = 0;
                                }

                                Title.sendTitle(player, 0, 10, 0, " ", "§f§l" + LOADING.get(index));
                            }
                        }).run();
            });
            return true;
        } catch (Exception ignored) {
            player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la création de votre serveur. Si le problème persiste, " +
                    "veuillez contacter un administrateur.", CC.AKIRA_PREFIX));
            return false;
        }
    }
}
