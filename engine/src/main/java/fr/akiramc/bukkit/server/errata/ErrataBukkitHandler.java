package fr.akiramc.bukkit.server.errata;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.server.errata.listener.ErrataBukkitListener;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.errata.alert.WrapperErrataAlert;
import fr.akiramc.shared.errata.alert.wrapper.WrapperErrataCheck;
import fr.akiramc.shared.errata.alert.wrapper.WrapperErrataUser;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;

import java.text.DecimalFormat;
import java.util.List;

public class ErrataBukkitHandler {
    public static final DecimalFormat VIOLATIONS_FORMAT = new DecimalFormat("0.0");
    public static final DecimalFormat POSITION_FORMAT = new DecimalFormat("0.####");

    private final BukkitEngine bukkitEngine;

    public ErrataBukkitHandler(BukkitEngine bukkitEngine) {
        this.bukkitEngine = bukkitEngine;

        Bukkit.getScheduler().runTaskLater(bukkitEngine, () -> {
            bukkitEngine.getServer().getPluginManager().registerEvents(new ErrataBukkitListener(bukkitEngine, this), bukkitEngine);
        }, 100L);
    }

    public TextComponent getCheckComponent(WrapperErrataAlert alert, WrapperErrataCheck check, WrapperErrataUser user, String name) {
        TextComponent textComponent = new TextComponent(CC.prefix("§b" + name + "§f failed §3" + check.getFriendlyName() +
                " §7(§fx§d" + VIOLATIONS_FORMAT.format(check.getViolations()) + "§7)", CC.AC_PREFIX));

        List<String> description = List.of(
                "§8» §7Joueur: §3" + name,
                " ",
                "§8» §7Version: §b" + user.getVersionName(),
                "§8» §7Brand: §b" + user.getClientBrand(),
                "§8» §7Ping: §b" + user.getPing() + "ms §7(§faverage: §3" + user.getAveragePing() + "ms§7)",
                "§8» §7GameMode: §b" + user.getGameMode(),
                "§8» §7Position: §b" + POSITION_FORMAT.format(user.getPosition().getX()) + "§7, §b" +
                        POSITION_FORMAT.format(user.getPosition().getY()) + "§7, §b" + POSITION_FORMAT.format(user.getPosition().getZ()) +
                        "§7(§3" + user.getWorldName() + "§7)",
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
}
