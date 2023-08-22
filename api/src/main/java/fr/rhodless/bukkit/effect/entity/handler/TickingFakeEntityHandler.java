package fr.rhodless.bukkit.effect.entity.handler;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.entity.Player;

import java.util.Collection;

public interface TickingFakeEntityHandler {
    void onTick(FakeEntity fakeEntity, Collection<Player> viewers);
}
