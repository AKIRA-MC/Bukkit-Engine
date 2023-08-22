package fr.rhodless.bukkit.effect.entity;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface FakeEntityTicker {

    void onTick(FakeEntity entity, Collection<Player> viewers);
}
