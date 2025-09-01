package fr.akiramc.bukkit.player.listener;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.event.Listen;
import com.lunarclient.apollo.event.player.ApolloRegisterPlayerEvent;
import com.lunarclient.apollo.module.richpresence.RichPresenceModule;
import com.lunarclient.apollo.module.richpresence.ServerRichPresence;
import com.lunarclient.apollo.module.staffmod.StaffModModule;
import com.lunarclient.apollo.player.ApolloPlayer;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.game.GameServerData;
import fr.akiramc.shared.server.bukkit.impl.lobby.LobbyServerData;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;

@RequiredArgsConstructor
public class PlayerListener implements Listener, PacketListener {
    private final BukkitEngine bukkitEngine;

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.ANIMATION) {
            Player player = event.getPlayer();
            if (player == null) {
                return;
            }

            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
            long lastBlockPlaced = bukkitPlayer.getLastBlockPlace();
            long lastBlockBreak = bukkitPlayer.getLastBlockBreak();
            if (!bukkitPlayer.isCancelClicksPerSecond() && System.currentTimeMillis() - lastBlockPlaced > 50 && System.currentTimeMillis() - lastBlockBreak >= 200) {
                bukkitPlayer.getRecentClicks().add(System.currentTimeMillis());

                if (bukkitPlayer.getClicksPerSecond() >= bukkitPlayer.getMaxClicksPerSecond()) {
                    bukkitPlayer.setMaxClicksPerSecond(bukkitPlayer.getClicksPerSecond());
                }

                if (bukkitPlayer.getClicksPerSecond() > bukkitPlayer.getLatestMaxClicksPerSecond()) {
                    bukkitPlayer.setLatestMaxClicksPerSecond(bukkitPlayer.getClicksPerSecond());
                    bukkitPlayer.setLatestMaxClicksPerSecondTime(System.currentTimeMillis());
                }
            }
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT) {
            WrapperPlayClientPlayerBlockPlacement wrapper = new WrapperPlayClientPlayerBlockPlacement(event);
            Player player = (Player) event.getPlayer();
            if (player == null || wrapper.getBlockPosition().getY() >= 255) {
                return;
            }

            EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
            bukkitPlayer.setLastBlockPlace(System.currentTimeMillis());
        }

        if (event.getPacketType() == PacketType.Play.Client.PLAYER_DIGGING) {
            WrapperPlayClientPlayerDigging wrapper = new WrapperPlayClientPlayerDigging(event);
            Player player = (Player) event.getPlayer();
            if (player == null) {
                return;
            }

            if (wrapper.getAction() == DiggingAction.START_DIGGING) {
                EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
                bukkitPlayer.setCancelClicksPerSecond(true);
            } else if (wrapper.getAction() == DiggingAction.FINISHED_DIGGING || wrapper.getAction() == DiggingAction.CANCELLED_DIGGING) {
                EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
                bukkitPlayer.setCancelClicksPerSecond(false);

                if (wrapper.getAction() == DiggingAction.FINISHED_DIGGING) {
                    bukkitPlayer.setLastBlockBreak(System.currentTimeMillis());
                }
            }
        }
    }

    @EventHandler
    public void onBreak2(BlockBreakEvent event) {
        Player player = event.getPlayer();
        EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        bukkitPlayer.setCancelClicksPerSecond(false);

        Block upperBlock = event.getBlock().getRelative(BlockFace.UP);
        if (upperBlock.getType() == Material.FIRE) {
            upperBlock.setType(Material.AIR);
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        bukkitPlayer.setCancelClicksPerSecond(false);
    }

    @EventHandler
    public void onKick(PlayerKickEvent event) {
        if (event.getReason().equals("disconnect.spam")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        Title.clearTitle(player);
    }

    @Listen
    public void onApolloRegister(ApolloRegisterPlayerEvent event) {
        ApolloPlayer apolloPlayer = event.getPlayer();
        ServerData serverData = bukkitEngine.getClientAPI().getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
        RichPresenceModule richPresenceModule = Apollo.getModuleManager().getModule(RichPresenceModule.class);

        if (serverData == null) {
            richPresenceModule.resetServerRichPresence(apolloPlayer);
            return;
        }

        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(apolloPlayer.getUniqueId());
        if (profile.getStaff().isStaff()) {
            StaffModModule staffModModule = Apollo.getModuleManager().getModule(StaffModModule.class);
            staffModModule.enableAllStaffMods(apolloPlayer);
        }

        ServerRichPresence.ServerRichPresenceBuilder richPresence = ServerRichPresence.builder()
                .playerState("Playing");
        if (serverData instanceof LobbyServerData lobbyData) {
            String lobbyId = lobbyData.getId().split("-")[1];
            richPresence.gameVariantName("On the Lobby #" + lobbyId);
        } else if (serverData instanceof UHCServerData uhcData) {
            String status = switch (uhcData.getStatus()) {
                case WAITING -> "Waiting: ";
                case STARTING -> "Starting: ";
                case PLAYING, FINISHED -> "In game: ";
            };
            String gameMode = uhcData.getGameMode().getName();
            richPresence.gameName(gameMode);
            richPresence.gameVariantName(status + gameMode);

            boolean alive = uhcData.getPlayers().contains(apolloPlayer.getUniqueId());
            richPresence.gameState(alive ? "Playing" : "Spectating");
            richPresence.playerState(alive ? "Playing" : "Spectating");
            richPresence.teamMaxSize(uhcData.getMaxPlayers());
            richPresence.teamCurrentSize(uhcData.getPlayers().size());
        } else if (serverData instanceof GameServerData gameData) {
            String status = switch (gameData.getStatus()) {
                case WAITING -> "Waiting: ";
                case STARTING -> "Starting: ";
                case PLAYING, FINISHED -> "In game: ";
            };
            String gameMode = gameData.getGameMode().getName();
            richPresence.gameName(gameMode);
            richPresence.gameVariantName(status + gameMode);
        } else if (serverData instanceof PracticeServerData) {
            richPresence.gameVariantName("In Practice");
        }

        richPresenceModule.overrideServerRichPresence(apolloPlayer, richPresence.build());
    }
}
