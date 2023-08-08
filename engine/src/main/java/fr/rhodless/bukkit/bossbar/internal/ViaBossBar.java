package fr.rhodless.bukkit.bossbar.internal;

import fr.rhodless.bukkit.bossbar.BarColor;
import fr.rhodless.bukkit.bossbar.BarFlag;
import fr.rhodless.bukkit.bossbar.BarStyle;
import fr.rhodless.bukkit.bossbar.BossBar;
import org.bukkit.entity.Player;
import us.myles.ViaVersion.api.Via;

import java.util.Set;

/*
 * This file is part of UHC.
 *
 * Copyright © 2022, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class ViaBossBar extends InternalBossBar {

    private us.myles.ViaVersion.api.boss.BossBar<?> viaBossBar;

    public ViaBossBar(BossBar parentBossBar, Player player, String text, float progress,
                      BarColor bossColor, BarStyle bossStyle, Set<BarFlag> bossFlags, boolean visible) {
        super(parentBossBar, player, text, progress, bossColor, bossStyle, bossFlags, visible);
        viaBossBar = Via.getAPI().createBossBar(getTextForPlayer(player), progress,
                us.myles.ViaVersion.api.boss.BossColor.valueOf(bossColor.name()),
                us.myles.ViaVersion.api.boss.BossStyle.valueOf(bossStyle.name()));
        for (BarFlag bossFlag : bossFlags) {
            viaBossBar.addFlag(us.myles.ViaVersion.api.boss.BossFlag.valueOf(bossFlag.name()));
        }
        viaBossBar.addPlayer(player.getUniqueId());
        if (visible) {
            viaBossBar.show();
        }
    }

    @Override
    public void setText(String text) {
        super.setText(text);
        viaBossBar.setTitle(getTextForPlayer(player));
    }

    @Override
    public void setProgress(float progress) {
        super.setProgress(progress);
        viaBossBar.setHealth(progress);
    }

    @Override
    public void setColor(BarColor barColor) {
        super.setColor(barColor);
        viaBossBar.setColor(us.myles.ViaVersion.api.boss.BossColor.valueOf(barColor.name()));
    }

    @Override
    public void setStyle(BarStyle barStyle) {
        super.setStyle(barStyle);
        viaBossBar.setStyle(us.myles.ViaVersion.api.boss.BossStyle.valueOf(barStyle.name()));
    }

    @Override
    public void addFlag(BarFlag barFlag) {
        super.addFlag(barFlag);
        viaBossBar.addFlag(us.myles.ViaVersion.api.boss.BossFlag.valueOf(barFlag.name()));
    }

    @Override
    public void removeFlag(BarFlag barFlag) {
        super.removeFlag(barFlag);
        viaBossBar.removeFlag(us.myles.ViaVersion.api.boss.BossFlag.valueOf(barFlag.name()));
    }

    @Override
    public void show() {
        super.show();
        viaBossBar.show();
    }

    @Override
    public void hide() {
        super.hide();
        viaBossBar.hide();
    }

    @Override
    public void destroy() {
        hide();
        viaBossBar = null;
        super.destroy();
    }

    @Override
    public void updateToPlayer() {
        // Nothing
    }
}
