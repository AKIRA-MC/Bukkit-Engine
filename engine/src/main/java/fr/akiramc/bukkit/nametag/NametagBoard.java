package fr.akiramc.bukkit.nametag;

import com.google.common.collect.Sets;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class NametagBoard {

    private final UUID uuid;

    private final EngineNametagHandler engineNametagHandler;

    private final Set<String> bufferedTeams = Sets.newConcurrentHashSet();
    private final Map<String, List<String>> bufferedPlayers = new ConcurrentHashMap<>();

    /**
     * Nametag Board.
     *
     * @param player               that board belongs to.
     * @param engineNametagHandler of board.
     */
    public NametagBoard(Player player, EngineNametagHandler engineNametagHandler) {
        this.uuid = player.getUniqueId();
        this.engineNametagHandler = engineNametagHandler;

        this.setup(player);
    }

    /**
     * Setup Nametag Board.
     *
     * @param player that board belongs to.
     */
    private void setup(Player player) {
        Scoreboard scoreboard = this.getScoreboard();

        // Update Bukkit scoreboard.
        player.setScoreboard(scoreboard);
    }

    /**
     * Get Scoreboard Object.
     *
     * @return existing scoreboard if in hook, or create new one.
     */
    public Scoreboard getScoreboard() {
        Player player = Bukkit.getPlayer(this.uuid);
        if (this.engineNametagHandler.isHook() || player.getScoreboard() != Bukkit.getScoreboardManager().getMainScoreboard()) {
            return player.getScoreboard();
        } else {
            return Bukkit.getScoreboardManager().getNewScoreboard();
        }
    }

    /**
     * Gets or creates a team for the scoreboard.
     *
     * @param scoreboard of team.
     * @param name       of team.
     * @return new or existing team.
     */
    private Team getOrRegisterTeam(Scoreboard scoreboard, String name) {
        Team team = scoreboard.getTeam(name);

        if (team == null) {
            team = scoreboard.registerNewTeam(name);
        }

        return team;
    }

    private void updateHealthBelow(Player player, Scoreboard scoreboard) {
        HealthView healthView = this.engineNametagHandler.getAdapter().showHealthBelowName(player);
        if (healthView != null) {
            if (scoreboard.getObjective(DisplaySlot.BELOW_NAME) == null) {
                Objective objective = scoreboard.registerNewObjective("nametaghealth", "nametaghealth");
                objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
                this.updatePlayerHealthBelow(player, objective, healthView);
            } else {
                Objective objective = scoreboard.getObjective(DisplaySlot.BELOW_NAME);
                this.updatePlayerHealthBelow(player, objective, healthView);
            }
        } else {
            if (scoreboard.getObjective(DisplaySlot.BELOW_NAME) != null) {
                Objective objective = scoreboard.getObjective(DisplaySlot.BELOW_NAME);
                objective.unregister();
            }
        }
    }

    private void updatePlayerHealthBelow(Player player, Objective objective, HealthView healthView) {
        for (Player loopPlayer : Bukkit.getOnlinePlayers()) {
            float absorption = ((CraftPlayer) loopPlayer).getHandle().getAbsorptionHearts();
            double health = loopPlayer.getHealth();
            double totalHealth = absorption + health;
            int normalHealth = (int) Math.ceil(totalHealth);

            double maxHealth = loopPlayer.getMaxHealth();
            double percent = health / maxHealth + (absorption / 20.0);
            int percentValue = (int) Math.ceil(percent * 100);

            int score = objective.getScore(loopPlayer.getName()).getScore();
            if (healthView == HealthView.PERCENT) {
                if (score == percentValue) {
                    continue;
                }
                objective.getScore(loopPlayer.getName()).setScore(percentValue);
                objective.setDisplayName(ChatColor.DARK_RED + "%");
            } else {
                if (score == normalHealth) {
                    continue;
                }
                objective.getScore(loopPlayer.getName()).setScore(normalHealth);
                objective.setDisplayName(ChatColor.DARK_RED + "❤");
            }
        }
    }

    /**
     * Update Nametags slot.
     *
     * @param player     object.
     * @param scoreboard of player.
     */
    private void updateNametags(Player player, Scoreboard scoreboard) {
        List<BufferedNametag> nametags = this.engineNametagHandler.getAdapter().getPlate(player);

        if (nametags == null) {
            return;
        }

        Set<String> toReturn = new HashSet<>();
        Map<String, List<String>> strings = new HashMap<>();

        for (BufferedNametag bufferedNametag : nametags) {
            Team team = this.getOrRegisterTeam(scoreboard, bufferedNametag.getGroupName());

            toReturn.add(team.getName());
            this.getBufferedTeams().remove(team.getName());

            String prefix = translate(bufferedNametag.getPrefix() != null ? bufferedNametag.getPrefix() : ChatColor.RESET.toString());
            String suffix = translate(bufferedNametag.getSuffix() != null ? bufferedNametag.getSuffix() : ChatColor.RESET.toString());

            if (!team.getPrefix().equals(prefix)) {
                team.setPrefix(translate(prefix));
            }
            if (!team.getSuffix().equals(suffix)) {
                team.setSuffix(translate(suffix));
            }

            // Friendly Invisibility.
            if (team.canSeeFriendlyInvisibles() != bufferedNametag.isFriendlyInvisible()) {
                team.setCanSeeFriendlyInvisibles(bufferedNametag.isFriendlyInvisible());
            }

            if (bufferedNametag.isShowNametag()) {
                if (team.getNameTagVisibility() != NameTagVisibility.ALWAYS) {
                    team.setNameTagVisibility(NameTagVisibility.ALWAYS);
                }
            } else {
                if (team.getNameTagVisibility() != NameTagVisibility.NEVER) {
                    team.setNameTagVisibility(NameTagVisibility.NEVER);
                }
            }

            if (bufferedNametag.getPlayerName() != null) {
                if (!team.hasEntry(bufferedNametag.getPlayerName())) {
                    team.addEntry(bufferedNametag.getPlayerName());
                }
                List<String> inner = new ArrayList<>();
                if (strings.containsKey(team.getName())) {
                    inner = strings.get(team.getName());
                }
                inner.add(bufferedNametag.getPlayerName());
                strings.put(team.getName(), inner);
            }
        }

        // Unregister teams that are no longer in use.
        for (String newGroupName : this.getBufferedTeams()) {
            Team team = scoreboard.getTeam(newGroupName);

            if (team == null) {
                continue;
            }

            for (String entry : team.getEntries()) {
                team.removeEntry(entry);
            }
            team.unregister();
        }

        this.getBufferedTeams().clear();
        this.getBufferedTeams().addAll(toReturn);

        // Clean out members who are no longer in the team.
        for (String teamName : this.getBufferedTeams()) {
            List<String> members = strings.get(teamName);
            Team team = scoreboard.getTeam(teamName);

            if (team == null) {
                continue;
            }

            for (String entry : team.getEntries()) {
                if (members.contains(entry)) {
                    continue;
                }
                team.removeEntry(entry);
            }
        }
    }

    /**
     * Update Health and Nametag slots.
     */
    public void update(int ticks) {
        Scoreboard scoreboard = this.getScoreboard();
        Player player = Bukkit.getPlayer(getUuid());

        try {
            if (ticks % 2 == 0) {
                this.updateNametags(player, scoreboard);
            }
            this.updateHealthBelow(player, scoreboard);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Cleanup Board.
     */
    public void cleanup() {
        this.bufferedPlayers.clear();
        this.bufferedTeams.clear();
    }

    private String translate(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}