package fr.rhodless.bukkit.bossbar.internal;

import fr.rhodless.bukkit.bossbar.BarColor;
import fr.rhodless.bukkit.bossbar.BarFlag;
import fr.rhodless.bukkit.bossbar.BarStyle;
import fr.rhodless.bukkit.bossbar.BossBar;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.Set;

/*
 * This file is part of UHC.
 *
 * Copyright © 2022, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public abstract class InternalBossBar {

    protected String text;

    protected float progress;

    protected BarColor barColor;
    protected BarStyle barStyle;

    protected Set<BarFlag> barFlags;

    @Getter
    protected boolean visible;

    /*
    Internal
     */
    protected transient Player player;

    @Getter
    protected transient BossBar parentBossBar;

    public InternalBossBar(BossBar parentBossBar, Player player, String text, float progress,
                           BarColor barColor, BarStyle barStyle, Set<BarFlag> barFlags, boolean visible) {
        this.parentBossBar = parentBossBar;
        this.player = player;
        this.text = text;
        this.progress = progress;
        this.barColor = barColor;
        this.barStyle = barStyle;
        this.barFlags = barFlags;
        this.visible = visible;
    }

    /*
    Public methods
     */
    // Can be overridden by plugin
    public String getTextForPlayer(Player player) {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setProgress(float progress) {
        this.progress = progress;
    }

    public void setColor(BarColor barColor) {
        this.barColor = barColor;
    }

    public void setStyle(BarStyle barStyle) {
        this.barStyle = barStyle;
    }

    public void addFlag(BarFlag bossFlag) {
        barFlags.add(bossFlag);
    }

    public void removeFlag(BarFlag bossFlag) {
        barFlags.remove(bossFlag);
    }

    public void show() {
        visible = true;
    }

    public void hide() {
        visible = false;
    }

    public void destroy() {
        text = null;
        barColor = null;
        barStyle = null;
        barFlags = null;
        player = null;
    }

    public abstract void updateToPlayer();
}
