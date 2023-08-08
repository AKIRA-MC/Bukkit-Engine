package fr.rhodless.bukkit.bossbar;

import java.util.Set;

/*
 * This file is part of UHC.
 *
 * Copyright © 2019, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface BossBarHandler {
    BossBar createBossBar(String message, float progress, BarColor barColor, BarStyle barStyle);

    Set<BossBar> getBossBars();
}
