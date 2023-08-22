package fr.rhodless.bukkit.effect.entity.handler;

import fr.rhodless.bukkit.effect.entity.FakeEntity;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;

public abstract class FakeEntityWrapper {

    public abstract void onShow(FakeEntity entity, Collection<Player> viewers);

    public abstract void onHide(FakeEntity entity, Collection<Player> viewers);

    public abstract void onMove(FakeEntity entity, Collection<Player> viewers, Location from);

    public abstract void onTeleport(FakeEntity entity, Collection<Player> viewers, Location from);
}
