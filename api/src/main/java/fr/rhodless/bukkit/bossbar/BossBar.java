package fr.rhodless.bukkit.bossbar;

import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2022, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface BossBar {

    String getText();

    BossBar setText(String text);

    float getProgress();

    BossBar setProgress(float progress);

    BarColor getBarColor();

    BossBar setColor(BarColor barColor);

    BarStyle getBarStyle();

    BossBar setStyle(BarStyle barStyle);

    Set<BarFlag> getBarFlags();

    BossBar addFlag(BarFlag bossFlag);

    BossBar removeFlag(BarFlag bossFlag);

    BossBar addPlayer(Player player);

    BossBar addPlayers(Player... players);

    BossBar removePlayer(Player player);

    BossBar removeAll();

    Set<UUID> getPlayers();

    BossBar show();

    BossBar hide();

    boolean isVisible();

    void destroy();
}
