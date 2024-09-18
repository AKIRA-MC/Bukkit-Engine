package fr.akiramc.bukkit.player;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.bossbar.internal.WitherBossBar;
import fr.akiramc.bukkit.player.chat.ChatData;
import fr.akiramc.bukkit.scoreboard.EnginePlayerScoreboard;
import fr.akiramc.bukkit.scoreboard.PlayerScoreboard;
import fr.akiramc.bukkit.server.football.FootballTeam;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class EngineBukkitPlayer implements BukkitPlayer {
    private final BukkitEngine bukkitEngine;

    private final UUID uniqueId;

    private EnginePlayerScoreboard playerScoreboard;
    private ChatData chatData = new ChatData();
    private Set<WitherBossBar> internalBossBars = Sets.newConcurrentHashSet();
    private boolean reportCooldown = false;

    private FootballTeam footballTeam = null;
    private int footballLeaveTimer = 0;

    private final List<Location> clientSideBlocks = new ArrayList<>();

    private long lastHit = -1;

    public EngineBukkitPlayer(BukkitEngine bukkitEngine, Player player) {
        this.bukkitEngine = bukkitEngine;
        this.uniqueId = player.getUniqueId();

        this.playerScoreboard = new EnginePlayerScoreboard(bukkitEngine, player);
    }

    public void clearInventory() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        player.setItemOnCursor(null);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));
        player.setMaxHealth(20);
        player.setHealth(20);
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setFireTicks(0);
        player.setExp(0);
        player.setLevel(0);
        player.setTotalExperience(0);
        player.setFallDistance(0F);
    }

    @Override
    public void setPlayerScoreboard(PlayerScoreboard playerScoreboard) {
        this.playerScoreboard = (EnginePlayerScoreboard) playerScoreboard;
    }

    @Override
    public Player getPlayer() {
        return Bukkit.getPlayer(uniqueId);
    }
}
