package fr.akiramc.bukkit.player;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Sets;
import com.google.common.collect.Table;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.bossbar.internal.WitherBossBar;
import fr.akiramc.bukkit.player.chat.ChatData;
import fr.akiramc.bukkit.scoreboard.EnginePlayerScoreboard;
import fr.akiramc.bukkit.scoreboard.PlayerScoreboard;
import fr.akiramc.bukkit.server.football.FootballTeam;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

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

    private final Set<Long> recentClicks = Sets.newConcurrentHashSet();
    private long lastBlockPlace = System.currentTimeMillis();
    private boolean cancelClicksPerSecond = false;

    private long lastBlockBreak = System.currentTimeMillis();

    private double maxClicksPerSecond = 0;

    private double latestMaxClicksPerSecond = 0;
    private long latestMaxClicksPerSecondTime = 0;

    private final Table<BukkitServerType, PunishmentType, List<Punishment>> punishments = HashBasedTable.create();

    public EngineBukkitPlayer(BukkitEngine bukkitEngine, Player player) {
        this.bukkitEngine = bukkitEngine;
        this.uniqueId = player.getUniqueId();

        this.playerScoreboard = new EnginePlayerScoreboard(bukkitEngine, player);

        bukkitEngine.getExecutorService().execute(() -> {
            for (Punishment activePunishment : API.getPunishmentHandler().getActivePunishmentsWithAlts(player.getUniqueId())) {
                PunishmentType punishmentType = activePunishment.getType();

                if (punishmentType != PunishmentType.BAN && punishmentType != PunishmentType.MUTE) {
                    continue;
                }

                BukkitServerType serverType = activePunishment.getServerType();
                List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
                if (punishmentList == null) {
                    punishmentList = new ArrayList<>();
                }

                punishmentList.add(activePunishment);
                punishments.put(serverType, punishmentType, punishmentList);
            }
        });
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
    public double getLatestMaxClicksPerSecond() {
        if (System.currentTimeMillis() - latestMaxClicksPerSecondTime > 10_000) {
            latestMaxClicksPerSecond = 0;
            latestMaxClicksPerSecondTime = System.currentTimeMillis();
        }

        return latestMaxClicksPerSecond;
    }

    @Override
    public double getClicksPerSecond() {
        recentClicks.removeIf(click -> System.currentTimeMillis() - click > 1000);
        return recentClicks.size();
    }

    @Override
    public void setPlayerScoreboard(PlayerScoreboard playerScoreboard) {
        this.playerScoreboard = (EnginePlayerScoreboard) playerScoreboard;
    }

    @Override
    public Player getPlayer() {
        return Bukkit.getPlayer(uniqueId);
    }

    public void addPunishment(Punishment punishment) {
        BukkitServerType serverType = punishment.getServerType();
        PunishmentType punishmentType = punishment.getType();

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null) {
            punishmentList = new ArrayList<>();
        }

        if (!punishmentList.contains(punishment)) {
            punishmentList.add(punishment);
            punishments.put(serverType, punishmentType, punishmentList);
        }
    }

    public void removePunishment(Punishment punishment) {
        BukkitServerType serverType = punishment.getServerType();
        PunishmentType punishmentType = punishment.getType();

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null) {
            return;
        }

        if (punishmentList.remove(punishment)) {
            punishments.put(serverType, punishmentType, punishmentList);
        }
    }

    public Punishment getPunishment(BukkitServerType serverType, PunishmentType punishmentType) {
        if (serverType == BukkitServerType.ALL) {
            List<Punishment> punishmentList = punishments.column(punishmentType).values().stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList());

            if (punishmentList.isEmpty()) {
                return null;
            }

            return sortedPunishment(punishmentList);
        }

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null || punishmentList.isEmpty()) {
            return null;
        }

        return sortedPunishment(punishmentList);
    }

    public void updatePunishment(Punishment punishment) {
        BukkitServerType serverType = punishment.getServerType();
        PunishmentType punishmentType = punishment.getType();

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null) {
            return;
        }

        for (int i = 0; i < punishmentList.size(); i++) {
            Punishment p = punishmentList.get(i);
            if (p.getId().equals(punishment.getId())) {
                punishmentList.set(i, punishment);
            }
        }

        punishmentList.removeIf(punishment1 -> !punishment1.isValid());
        punishments.put(serverType, punishmentType, punishmentList);
    }

    private Punishment sortedPunishment(List<Punishment> punishments) {
        if (punishments.isEmpty()) {
            return null;
        }

        punishments.removeIf(p -> !p.isValid());
        return punishments.stream().min((p1, p2) -> {
            boolean p1IsTargetPlayer = p1.getPlayer().equals(uniqueId);
            boolean p2IsTargetPlayer = p2.getPlayer().equals(uniqueId);

            if (p1IsTargetPlayer != p2IsTargetPlayer) {
                return p1IsTargetPlayer ? -1 : 1;
            }

            long exp1 = p1.getExpirationDate();
            long exp2 = p2.getExpirationDate();

            if (exp1 == -1 && exp2 != -1) return 1;
            if (exp1 != -1 && exp2 == -1) return -1;
            if (exp1 == -1 && exp2 == -1) return 0;

            return Long.compare(exp1, exp2);
        }).orElse(null);
    }

    public void removeAltPunishment(UUID uuid) {
        List<List<Punishment>> punishmentList = punishments.values().stream().toList();

        if (punishmentList.isEmpty()) {
            return;
        }

        for (List<Punishment> punishmentCollection : punishmentList) {
            Iterator<Punishment> iterator = punishmentCollection.iterator();

            while (iterator.hasNext()) {
                Punishment p = iterator.next();
                if (!p.getPlayer().equals(uuid)) {
                    iterator.remove();
                }
            }
        }
    }
}
