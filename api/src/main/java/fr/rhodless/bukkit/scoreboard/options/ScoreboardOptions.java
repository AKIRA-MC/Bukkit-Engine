package fr.rhodless.bukkit.scoreboard.options;

/*
 * This file is part of Akira.
 *
 * Copyright © 2020, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface ScoreboardOptions {
    boolean isShowTabKills();

    void setShowTabKills(boolean showTabKills);

    boolean isShowTabHealth();

    void setShowTabHealth(boolean showTabHealth);
}
