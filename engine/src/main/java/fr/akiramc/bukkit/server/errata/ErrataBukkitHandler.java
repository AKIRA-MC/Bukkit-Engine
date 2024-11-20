package fr.akiramc.bukkit.server.errata;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.errata.command.ErrataBukkitCommand;
import fr.akiramc.bukkit.server.errata.listener.ErrataBukkitListener;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.errata.alert.WrapperErrataAlert;
import fr.akiramc.shared.errata.alert.wrapper.WrapperErrataCheck;
import fr.akiramc.shared.errata.alert.wrapper.WrapperErrataUser;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.jline.utils.Log;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
public class ErrataBukkitHandler {
    public static final DecimalFormat VIOLATIONS_FORMAT = new DecimalFormat("0.0");
    public static final DecimalFormat POSITION_FORMAT = new DecimalFormat("0.####");

    private final Map<UUID, Double> currentViolations = new HashMap<>();
    private final Map<UUID, Long> latestViolations = new HashMap<>();

    private final BukkitEngine bukkitEngine;

    public ErrataBukkitHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        bukkitEngine.getCommandHandler().registerCommandWithSubCommands(new ErrataBukkitCommand(bukkitEngine, this));

        Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
            bukkitEngine.getServer().getPluginManager().registerEvents(new ErrataBukkitListener(bukkitEngine, this), bukkitEngine);
        }, 100L);

        bukkitEngine.getExecutorService().scheduleAtFixedRate(this::refreshViolations, 0, 1, TimeUnit.MINUTES);
    }

    private void refreshViolations() {
        for (Map.Entry<UUID, Long> entry : latestViolations.entrySet()) {
            if (System.currentTimeMillis() - entry.getValue() > TimeUnit.HOURS.toMillis(5)) {
                currentViolations.remove(entry.getKey());
                latestViolations.remove(entry.getKey());
            }
        }
    }

    public TextComponent getCheckComponent(String prefix, WrapperErrataAlert alert, WrapperErrataCheck check, WrapperErrataUser user, String name) {
        TextComponent textComponent;
        if (prefix == null) {
            textComponent = new TextComponent(CC.prefix("§b" + name + "§f failed §3" + check.getFriendlyName() +
                    " §7(§fx§d" + VIOLATIONS_FORMAT.format(check.getViolations()) + "§7)", CC.AC_PREFIX));
        } else {
            textComponent = new TextComponent(prefix + " §b" + check.getFriendlyName() +
                    " §7(§fx§d" + VIOLATIONS_FORMAT.format(check.getViolations()) + "§7): (" + getDateFormat(check.getCurrentTimestamp()) + ")");
        }

        List<String> description = List.of(
                "§8» §7Joueur: §3" + name,
                "§8» §7Date: §3" + TimeUtil.formatDate(check.getCurrentTimestamp()),
                " ",
                "§8» §7Version: §b" + user.getVersionName(),
                "§8» §7Brand: §b" + user.getClientBrand(),
                "§8» §7Ping: §b" + user.getPing() + "ms §7(§faverage: §3" + user.getAveragePing() + "ms§7)",
                "§8» §7Game mode: §b" + user.getGameMode(),
                "§8» §7Position: §b" + POSITION_FORMAT.format(user.getPosition().getX()) + "§7, §b" +
                        POSITION_FORMAT.format(user.getPosition().getY()) + "§7, §b" + POSITION_FORMAT.format(user.getPosition().getZ()) +
                        " §7(§3" + user.getWorldName() + "§7)",
                "§8» §7Ticks existed: §b" + user.getTicksExisted(),
                "§8» §7Flying: §b" + user.isFlying(),
                " ",
                "§8» §7Check: §c" + check.getName() + " §7(§c" + check.getIdentifier() + "§7)",
                "§8» §7Violations: §3" + VIOLATIONS_FORMAT.format(check.getViolations()) + " §7/" +
                        VIOLATIONS_FORMAT.format(check.getPunishThreshold()) + " (+" + VIOLATIONS_FORMAT.format(alert.getAddedViolations()) + ")",
                " ",
                "§8» §7Details: §d" + alert.getDetails()
        );

        textComponent.setHoverEvent(CC.hover(String.join("\n", description)));
        return textComponent;
    }

    public String getDateFormat(long time) {
        long currentTime = System.currentTimeMillis();
        long diff = currentTime - time;

        if (diff < 0) {
            return "Dans le futur";
        }

        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;

        if (seconds < 60) {
            return "Il y a " + seconds + " seconde" + (seconds > 1 ? "s" : "");
        } else if (minutes < 60) {
            return "Il y a " + minutes + " minute" + (minutes > 1 ? "s" : "");
        } else if (hours < 24) {
            return "Il y a " + hours + " heure" + (hours > 1 ? "s" : "");
        } else if (days < 7) {
            return "Il y a " + days + " jour" + (days > 1 ? "s" : "");
        } else if (weeks < 4) {
            return "Il y a " + weeks + " semaine" + (weeks > 1 ? "s" : "");
        } else if (months < 12) {
            return "Il y a " + months + " mois";
        } else {
            return "Il y a " + years + " an" + (years > 1 ? "s" : "");
        }
    }
}
