package fr.akiramc.bukkit.player;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.bossbar.internal.WitherBossBar;
import fr.akiramc.bukkit.player.chat.ChatData;
import fr.akiramc.bukkit.scoreboard.EnginePlayerScoreboard;
import fr.akiramc.bukkit.scoreboard.PlayerScoreboard;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.Set;

@Getter
@Setter
public class EngineBukkitPlayer implements BukkitPlayer {
    private final Player player;

    private EnginePlayerScoreboard playerScoreboard;
    private ChatData chatData = new ChatData();
    private Set<WitherBossBar> internalBossBars = Sets.newConcurrentHashSet();
    private boolean reportCooldown = false;

    public EngineBukkitPlayer(Player player) {
        this.player = player;

        this.playerScoreboard = new EnginePlayerScoreboard(player);
    }

    public void clearInventory() {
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
}
