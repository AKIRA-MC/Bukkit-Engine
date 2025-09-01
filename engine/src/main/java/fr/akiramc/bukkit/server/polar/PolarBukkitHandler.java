package fr.akiramc.bukkit.server.polar;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.polar.command.PolarBukkitCommand;
import fr.akiramc.bukkit.server.polar.listener.PolarBukkitListener;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.polar.alert.wrapper.WrapperPolarCheck;
import fr.akiramc.shared.polar.alert.wrapper.WrapperPolarUser;
import fr.akiramc.shared.util.TimeUtil;
import lombok.Getter;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import top.polar.api.PolarApi;
import top.polar.api.PolarApiAccessor;
import top.polar.api.user.event.CloudDetectionEvent;
import top.polar.api.user.event.DetectionAlertEvent;
import top.polar.api.user.event.MitigationEvent;
import top.polar.api.user.event.PunishmentEvent;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
public class PolarBukkitHandler {
    public static final DecimalFormat VIOLATIONS_FORMAT = new DecimalFormat("0.0");
    public static final DecimalFormat POSITION_FORMAT = new DecimalFormat("0.####");

    private final Map<UUID, Double> currentViolations = new HashMap<>();
    private final Map<UUID, Long> latestViolations = new HashMap<>();

    private final BukkitEngine bukkitEngine;

    public PolarBukkitHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        bukkitEngine.getCommandHandler().registerCommandWithSubCommands(new PolarBukkitCommand(bukkitEngine, this));

        Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
            bukkitEngine.getServer().getPluginManager().registerEvents(new PolarBukkitListener(bukkitEngine, this), bukkitEngine);

            bukkitEngine.getExecutorService().scheduleAtFixedRate(this::refreshViolations, 0, 1, TimeUnit.MINUTES);

            try {
                PolarApi api = PolarApiAccessor.access().get();

                PolarBukkitListener listener = new PolarBukkitListener(bukkitEngine, this);
                api.events().repository().registerListener(CloudDetectionEvent.class, listener::onCloudAlert);
                api.events().repository().registerListener(DetectionAlertEvent.class, listener::onAlert);
                api.events().repository().registerListener(MitigationEvent.class, listener::onMitigation);
                api.events().repository().registerListener(PunishmentEvent.class, listener::onPunishment);
            } catch (Exception ignored) {
            }
        }, 100L);

    }

    private void refreshViolations() {
        for (Map.Entry<UUID, Long> entry : latestViolations.entrySet()) {
            if (System.currentTimeMillis() - entry.getValue() > TimeUnit.HOURS.toMillis(5)) {
                currentViolations.remove(entry.getKey());
                latestViolations.remove(entry.getKey());
            }
        }
    }

    public TextComponent getCheckComponent(String prefix, WrapperPolarCheck check, WrapperPolarUser user, String name) {
        TextComponent textComponent;
        String suffix = check.isCloudCheck() ? (!check.getDetails().isEmpty() ? " §7(§3" + check.getDetails() + "§7)" : "§7")
                : " §7(§fx§d" + VIOLATIONS_FORMAT.format(check.getViolations()) + "§7)";
        if (prefix == null) {
            textComponent = new TextComponent(CC.prefix("§b" + name + "§f failed §3" + check.getFriendlyName() +
                    suffix, CC.AC_PREFIX));
        } else {
            textComponent = new TextComponent(prefix + " §b" + check.getFriendlyName() +
                    suffix + ": (" + getDateFormat(check.getCurrentTimestamp()) + ")");
        }

        List<String> description;

        if (check.isCloudCheck()) {
            description = List.of(
                    "§8» §7Joueur: §3" + name,
                    "§8» §7Date: §3" + TimeUtil.formatDate(check.getCurrentTimestamp()),
                    " ",
                    "§8» §7Version: §b" + user.getVersionName(),
                    "§8» §7Brand: §b" + user.getClientBrand(),
                    "§8» §7Ping: §b" + user.getPing() + "ms",
                    "§8» §7Game mode: §b" + user.getGameMode(),
                    "§8» §7Position: §b" + POSITION_FORMAT.format(user.getPosition().getX()) + "§7, §b" +
                            POSITION_FORMAT.format(user.getPosition().getY()) + "§7, §b" + POSITION_FORMAT.format(user.getPosition().getZ()) +
                            " §7(§3" + user.getWorldName() + "§7)",
                    "§8» §7Ticks existed: §b" + user.getTicksExisted(),
                    "§8» §7Flying: §b" + user.isFlying(),
                    " ",
                    "§8» §7Details: §d" + check.getDetails()
            );
        } else {
            description = List.of(check.getDetails().replace("&", "§"));
        }

        textComponent.setHoverEvent(CC.hover(String.join("\n", description)));
        return textComponent;
    }

    public String getDateFormat(long time) {
        long currentTime = System.currentTimeMillis();
        long diff = currentTime - time;

        if (diff < 0) {
            return "Future";
        }

        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;

        if (seconds < 60) {
            return "About " + seconds + " second" + (seconds > 1 ? "s" : "");
        } else if (minutes < 60) {
            return "About " + minutes + " minute" + (minutes > 1 ? "s" : "");
        } else if (hours < 24) {
            return "About " + hours + " hour" + (hours > 1 ? "s" : "");
        } else if (days < 7) {
            return "About " + days + " day" + (days > 1 ? "s" : "");
        } else if (weeks < 4) {
            return "About " + weeks + " week" + (weeks > 1 ? "s" : "");
        } else if (months < 12) {
            return "About " + months + " month" + (months > 1 ? "s" : "");
        } else {
            return "About " + years + " year" + (years > 1 ? "s" : "");
        }
    }
}
