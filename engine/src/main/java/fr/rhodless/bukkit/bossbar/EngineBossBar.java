package fr.rhodless.bukkit.bossbar;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.bossbar.internal.InternalBossBar;
import fr.rhodless.bukkit.bossbar.internal.ViaBossBar;
import fr.rhodless.bukkit.bossbar.internal.WitherBossBar;
import lombok.Getter;
import org.bukkit.entity.Player;
import us.myles.ViaVersion.api.Via;

import java.util.*;

/*
 * This file is part of UHC.
 *
 * Copyright © 2019, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineBossBar implements BossBar {

    private String text;

    private float progress;

    private BarColor barColor;
    private BarStyle barStyle;

    private Set<BarFlag> barFlags = new HashSet<>();

    private boolean visible;

    /*
    Internal
     */
    private Map<UUID, InternalBossBar> internalBars = new HashMap<>();

    EngineBossBar(String text, float progress, BarColor barColor, BarStyle barStyle) {
        this.text = text;
        this.progress = Math.max(0.01f, Math.min(1, progress));
        this.barColor = barColor;
        this.barStyle = barStyle;
    }

    @Override
    public BossBar setText(String text) {
        this.text = text;
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.setText(text);
        }
        return this;
    }

    @Override
    public EngineBossBar setProgress(float progress) {
        this.progress = Math.max(0.0f, Math.min(1.0f, progress));
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.setProgress(this.progress);
        }
        return this;
    }

    @Override
    public EngineBossBar setColor(BarColor barColor) {
        this.barColor = barColor;
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.setColor(barColor);
        }
        return this;
    }

    @Override
    public EngineBossBar setStyle(BarStyle barStyle) {
        this.barStyle = barStyle;
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.setStyle(barStyle);
        }
        return this;
    }

    @Override
    public EngineBossBar addFlag(BarFlag barFlag) {
        barFlags.add(barFlag);
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.addFlag(barFlag);
        }
        return this;
    }

    @Override
    public EngineBossBar removeFlag(BarFlag barFlag) {
        barFlags.remove(barFlag);
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.removeFlag(barFlag);
        }
        return this;
    }

    @Override
    public EngineBossBar addPlayer(Player player) {
        UUID uuid = player.getUniqueId();

        if (internalBars.containsKey(uuid)) {
            return this;
        }

        if (isOver1_8(player)) {
            internalBars.put(uuid, new ViaBossBar(this, player, text, progress, barColor, barStyle, barFlags, visible));
        } else {
            WitherBossBar bossBar = new WitherBossBar(this, player, text, progress, visible);
            internalBars.put(uuid, bossBar);
        }

        return this;
    }

    @Override
    public EngineBossBar addPlayers(Player... players) {
        for (Player player : players) {
            addPlayer(player);
        }
        return this;
    }

    @Override
    public EngineBossBar removePlayer(Player player) {
        return removePlayer(player.getUniqueId());
    }

    public EngineBossBar removePlayer(UUID uuid) {
        InternalBossBar bossBar = internalBars.remove(uuid);
        if (bossBar != null) {
            bossBar.destroy();
        }
        return this;
    }

    public EngineBossBar removeAll() {
        for (UUID uuid : internalBars.keySet()) {
            removePlayer(uuid);
        }
        internalBars.clear();
        return this;
    }

    @Override
    public Set<UUID> getPlayers() {
        return Collections.unmodifiableSet(internalBars.keySet());
    }

    @Override
    public EngineBossBar show() {
        if (visible) {
            return this;
        }

        visible = true;
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.show();
        }
        return this;
    }

    @Override
    public EngineBossBar hide() {
        if (!visible) {
            return this;
        }

        visible = false;
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.hide();
        }
        return this;
    }

    @Override
    public void destroy() {
        for (InternalBossBar bossBar : internalBars.values()) {
            bossBar.destroy();
        }
        internalBars.clear();
        text = null;
        barColor = null;
        barStyle = null;
        barFlags = null;
        internalBars = null;
        ((EngineBossBarHandler) BukkitAPI.getBossBarHandler()).removeBossBar(this);
    }

    /*
    Private methods
     */
    private boolean isOver1_8(Player player) {
        return Via.getAPI().getPlayerVersion(player.getUniqueId()) >= 107;
    }
}
