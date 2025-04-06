package fr.akiramc.bukkit.server.errata.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.server.errata.PolarBukkitHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.polar.PolarProfile;
import fr.akiramc.shared.polar.alert.WrapperPolarAlert;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.*;

@RequiredArgsConstructor
@MainCommand(names = {"ac", "anticheat"}, weight = RankWeight.MOD, helpCommand = "help", displayName = "Anti Cheat")
public class ErrataBukkitCommand {
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.#");

    private final BukkitEngine bukkitEngine;
    private final PolarBukkitHandler bukkitHandler;

    @SubCommand(names = "cps", description = "Récupérer les CPS", async = true)
    public void getCPS(Player player, @Param(name = "player") Player target) {
        BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(target);
        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
        player.sendMessage();
        player.sendMessage(" §8» §3§LDerniers CPS de " + target.getName());
        player.sendMessage();
        player.sendMessage("  §7■ §cMaximum: §b" + DECIMAL_FORMAT.format(bukkitPlayer.getMaxClicksPerSecond()));
        player.sendMessage("  §7■ §eRécents: §b" + DECIMAL_FORMAT.format(bukkitPlayer.getLatestMaxClicksPerSecond()));
        player.sendMessage("  §7■ §aActuel: §b" + DECIMAL_FORMAT.format(bukkitPlayer.getClicksPerSecond()));
        player.sendMessage();
        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
    }

    @SubCommand(names = "logs", description = "Voir les logs", async = true)
    public void getLogs(Player player, @Param(name = "player", completePlayers = true) String targetName, @Param(name = "page", baseValue = "1") int page) {
        Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
        if (!rank) {
            player.sendMessage(CC.prefix("§cTu n'as pas la permission d'utiliser cette commande.", CC.AKIRA_PREFIX));
            return;
        }

        UUID targetUUID = bukkitEngine.getClientAPI().getProfileHandler().getUniqueId(targetName);
        if (targetUUID == null) {
            player.sendMessage(CC.prefix("§cCe joueur n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        String name = bukkitEngine.getClientAPI().getProfileHandler().getUsername(targetUUID);
        PolarProfile errataProfile = bukkitEngine.getClientAPI().getPolarHandler().loadProfile(targetUUID);
        if (errataProfile == null) {
            player.sendMessage(CC.prefix("§cIl n'y a aucune donnée pour ce joueur.", CC.AKIRA_PREFIX));
            return;
        }

        Map<Long, WrapperPolarAlert> logs = errataProfile.getViolations();
        List<Long> orderedLogs = logs.keySet().stream().sorted(Comparator.reverseOrder()).toList();

        int pages = (int) Math.ceil(logs.size() / 8.0);
        if (page > pages || page < 1) {
            page = pages;
        }

        List<Long> logsForPage = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int toLookIndex = (page - 1) * 8 + i;
            if (toLookIndex >= orderedLogs.size()) {
                break;
            }

            logsForPage.add(orderedLogs.get(toLookIndex));
        }

        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
        player.sendMessage();
        player.sendMessage(" §8» §3§lLogs de " + name);
        player.sendMessage();

        for (Long l : logsForPage) {
            WrapperPolarAlert alert = logs.get(l);
            player.spigot().sendMessage(bukkitEngine.getErrataHandler().getCheckComponent("  §7■", alert.getCheck(), alert.getUser(), name));
        }
        player.sendMessage();
        player.sendMessage("  §fPage: §b" + page + "§3/§b" + pages + " §7(§b" + logs.size() + " logs§7)");
        player.sendMessage("  §fUtilise §3/§bac §7logs §b[page] §fpour naviguer.");
        player.sendMessage();
        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
    }

    @SubCommand(names = "topcps", description = "Classement des CPS (récents)", async = true)
    public void getTopCPS(Player player, @Param(name = "page", baseValue = "1") int page) {
        Map<UUID, Double> top = new HashMap<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(onlinePlayer);
            top.put(onlinePlayer.getUniqueId(), bukkitPlayer.getLatestMaxClicksPerSecond());
        }

        List<UUID> orderedTop = top.keySet().stream().sorted(Comparator.comparingDouble(top::get).reversed()).toList();

        if (orderedTop.isEmpty()) {
            player.sendMessage(CC.prefix("§cIl n'y a aucune donnée de détection.", CC.AKIRA_PREFIX));
            return;
        }

        int pages = (int) Math.ceil(orderedTop.size() / 8.0);
        if (page > pages || page < 1) {
            page = pages;
        }

        List<UUID> topForPage = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int toLookIndex = (page - 1) * 8 + i;
            if (toLookIndex >= orderedTop.size()) {
                break;
            }

            topForPage.add(orderedTop.get(toLookIndex));
        }

        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
        player.sendMessage();
        player.sendMessage(" §8» §3§lJoueurs avec le plus de CPS (récents)");
        player.sendMessage();

        for (UUID uuid : topForPage) {
            Player target = Bukkit.getPlayer(uuid);
            if (target == null) {
                continue;
            }

            BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(target);
            Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(uuid);
            String rankDisplay = profile.getDisplayPrefix() + (profile.getDisplayRank().isSpaceAfterPrefix() ? " " : "");
            player.sendMessage("  §7■ §f" + rankDisplay + target.getName() + " §7(§b" + DECIMAL_FORMAT.format(bukkitPlayer.getLatestMaxClicksPerSecond()) + " CPS§7)");
        }

        player.sendMessage();
        player.sendMessage("  §fPage: §b" + page + "§3/§b" + pages + " §7(§b" + orderedTop.size() + " joueurs§7)");
        player.sendMessage("  §fUtilise §3/§bac §7cpstop §b[page] §fpour naviguer.");
        player.sendMessage();
        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
    }

    @SubCommand(names = "highestcps", description = "Classement des CPS (total)", async = true)
    public void getTopHighestCPS(Player player, @Param(name = "page", baseValue = "1") int page) {
        Map<UUID, Double> top = new HashMap<>();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(onlinePlayer);
            top.put(onlinePlayer.getUniqueId(), bukkitPlayer.getMaxClicksPerSecond());
        }

        List<UUID> orderedTop = top.keySet().stream().sorted(Comparator.comparingDouble(top::get).reversed()).toList();

        if (orderedTop.isEmpty()) {
            player.sendMessage(CC.prefix("§cIl n'y a aucune donnée de détection.", CC.AKIRA_PREFIX));
            return;
        }

        int pages = (int) Math.ceil(orderedTop.size() / 8.0);
        if (page > pages || page < 1) {
            page = pages;
        }

        List<UUID> topForPage = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int toLookIndex = (page - 1) * 8 + i;
            if (toLookIndex >= orderedTop.size()) {
                break;
            }

            topForPage.add(orderedTop.get(toLookIndex));
        }

        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
        player.sendMessage();
        player.sendMessage(" §8» §3§lJoueurs avec le plus de CPS (total)");
        player.sendMessage();

        for (UUID uuid : topForPage) {
            Player target = Bukkit.getPlayer(uuid);
            if (target == null) {
                continue;
            }

            BukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(target);
            Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(uuid);
            String rankDisplay = profile.getDisplayPrefix() + (profile.getDisplayRank().isSpaceAfterPrefix() ? " " : "");
            player.sendMessage("  §7■ §f" + rankDisplay + target.getName() + " §7(§b" + DECIMAL_FORMAT.format(bukkitPlayer.getMaxClicksPerSecond()) + " CPS§7)");
        }

        player.sendMessage();
        player.sendMessage("  §fPage: §b" + page + "§3/§b" + pages + " §7(§b" + orderedTop.size() + " joueurs§7)");
        player.sendMessage("  §fUtilise §3/§bac §7cpshighesttop §b[page] §fpour naviguer.");
        player.sendMessage();
        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
    }


    @SubCommand(names = "top", description = "Les joueurs les plus suspects", async = true)
    public void getTop(Player player, @Param(name = "page", baseValue = "1") int page) {
        Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
        if (!rank) {
            player.sendMessage(CC.prefix("§cTu n'as pas la permission d'utiliser cette commande.", CC.AKIRA_PREFIX));
            return;
        }

        Map<UUID, Double> top = new HashMap<>(bukkitHandler.getCurrentViolations());
        List<UUID> orderedTop = top.keySet().stream().sorted(Comparator.comparingDouble(top::get).reversed()).toList();

        if (orderedTop.isEmpty()) {
            player.sendMessage(CC.prefix("§cIl n'y a aucune donnée de détection.", CC.AKIRA_PREFIX));
            return;
        }

        int pages = (int) Math.ceil(orderedTop.size() / 8.0);
        if (page > pages || page < 1) {
            page = pages;
        }

        List<UUID> topForPage = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int toLookIndex = (page - 1) * 8 + i;
            if (toLookIndex >= orderedTop.size()) {
                break;
            }

            topForPage.add(orderedTop.get(toLookIndex));
        }

        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
        player.sendMessage();
        player.sendMessage(" §8» §3§lTop des joueurs les plus suspects");
        player.sendMessage();

        for (UUID uuid : topForPage) {
            String name = bukkitEngine.getClientAPI().getProfileHandler().getUsername(uuid);
            player.sendMessage("  §7■ §f" + name + " §7(§b" + DECIMAL_FORMAT.format(top.get(uuid)) + " violations§7)");
        }

        player.sendMessage();
        player.sendMessage("  §fPage: §b" + page + "§3/§b" + pages + " §7(§b" + orderedTop.size() + " joueurs§7)");
        player.sendMessage("  §fUtilise §3/§bac §7top §b[page] §fpour naviguer.");
        player.sendMessage();
        player.sendMessage("§f§m+-------§b§m-------§3§m--------------§b§m-------§f§m-------+");
    }

    @SubCommand(names = "alerts", description = "Activer les alertes", async = true)
    public void toggleAlerts(Player player) {
        Profile profile1 = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        boolean rank = profile1.getRanks().getActiveGrants().stream().anyMatch(profileGrant -> profileGrant.getRankId().equals("anticheat"));
        if (!rank) {
            player.sendMessage(CC.prefix("§cTu n'as pas la permission d'utiliser cette commande.", CC.AKIRA_PREFIX));
            return;
        }

        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        profile.getStaff().setAlerts(!profile.getStaff().isAlerts());
        bukkitEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.prefix("§fTu as " + (profile.getStaff().isAlerts() ? "§aactivé" : "§cdésactivé") + "§f les alertes d'Anti-Cheat.", CC.AKIRA_PREFIX));
    }
}
