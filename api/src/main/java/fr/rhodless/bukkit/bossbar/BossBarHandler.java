package fr.rhodless.bukkit.bossbar;

import java.util.Set;

public interface BossBarHandler {
    BossBar createBossBar(String message, float progress, BarColor barColor, BarStyle barStyle);

    Set<BossBar> getBossBars();
}
